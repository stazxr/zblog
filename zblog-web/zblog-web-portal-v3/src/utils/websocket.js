import { Client } from '@stomp/stompjs'

/**
 * WebSocket 消息管理器
 */
class WebSocketManager {
  constructor() {
    // STOMP 客户端
    this.stomp = null

    // 当前连接状态
    this.connected = false

    // 是否正在连接或等待自动重连
    this.connecting = false

    // 实际订阅
    this.subscriptions = new Map()

    // 需要保持的订阅配置
    this.pendingSubscriptions = new Map()

    // 等待连接成功的 Promise 回调
    this.connectionWaiters = new Set()
  }

  /**
   * 创建连接等待 Promise
   *
   * @returns {Promise<void>}
   */
  createConnectionWaiter() {
    return new Promise((resolve, reject) => {
      this.connectionWaiters.add({ resolve, reject })
    })
  }

  /**
   * 通知所有等待者连接成功
   *
   * @param {Object} frame STOMP 连接帧
   */
  resolveConnectionWaiters(frame) {
    this.connectionWaiters.forEach(waiter => {
      waiter.resolve(frame)
    })

    this.connectionWaiters.clear()
  }

  /**
   * 通知所有等待者连接失败
   *
   * @param {Error} error 错误信息
   */
  rejectConnectionWaiters(error) {
    this.connectionWaiters.forEach(waiter => {
      waiter.reject(error)
    })

    this.connectionWaiters.clear()
  }

  /**
   * 建立 WebSocket 连接
   *
   * @returns {Promise<void>}
   */
  connect() {
    if (this.connected) {
      return Promise.resolve()
    }

    // 已有客户端正在连接或自动重连
    // 只增加等待者，不覆盖原有事件回调
    if (this.stomp && this.stomp.active) {
      this.connecting = true
      return this.createConnectionWaiter()
    }

    // 创建连接等待 Promise
    const connectionPromise = this.createConnectionWaiter()

    this.connecting = true

    const client = new Client({
      // 使用 Spring SockJS 端点的原生 WebSocket 通道，避免注册已废弃的 unload 事件。
      brokerURL: (location.protocol === 'https:' ? 'wss://' : 'ws://') + location.host + '/ws/websocket',

      // 自动重连间隔，单位毫秒
      reconnectDelay: 5000,

      // 心跳检测
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000,

      // 关闭 STOMP 调试日志
      debug: () => {},

      // 连接成功
      onConnect: frame => {
        this.connected = true
        this.connecting = false

        console.log('WebSocket 连接成功', frame)

        // 恢复之前的订阅
        this.flushPendingSubscriptions()

        // 通知所有等待连接的调用者
        this.resolveConnectionWaiters(frame)
      },

      // WebSocket 连接关闭
      onWebSocketClose: event => {
        this.connected = false
        this.rejectConnectionWaiters(new Error('实时连接已断开'))

        // 实际订阅已经失效，保留待恢复的订阅配置
        this.subscriptions.clear()

        // STOMP 客户端仍处于 active 状态时，会自动重连
        this.connecting = Boolean(this.stomp && this.stomp.active)

        console.warn('WebSocket 连接断开', event)
      },

      // WebSocket 连接异常
      onWebSocketError: error => {
        console.error('WebSocket 连接异常', error)
      },

      // STOMP 协议异常
      onStompError: frame => {
        console.error(
          'STOMP 协议异常',
          frame.headers,
          frame.body
        )

        // STOMP ERROR 不一定代表连接生命周期已经结束，
        // 不在这里擅自销毁客户端。
      }
    })

    this.stomp = client

    try {
      client.activate()
    } catch (error) {
      this.connecting = false
      this.stomp = null
      this.rejectConnectionWaiters(error)
    }

    return connectionPromise
  }

  /**
   * 订阅消息
   *
   * @param {string} destination 订阅地址
   * @param {Function} callback 消息回调
   * @returns {Object|null} 订阅对象
   */
  subscribe(destination, callback) {
    if (!destination || typeof callback !== 'function') {
      console.warn('WebSocket 订阅参数无效：', destination)
      return null
    }

    // 保存订阅配置，供断线重连后恢复
    this.pendingSubscriptions.set(destination, callback)

    // 未连接时等待连接成功后自动订阅
    if (!this.connected || !this.stomp) {
      console.log('WebSocket 未连接，缓存订阅：', destination)

      this.connect().catch(error => {
        console.error('WebSocket 连接失败：', error)
      })

      return null
    }

    return this.doSubscribe(destination, callback)
  }

  /**
   * 执行实际订阅
   *
   * @param {string} destination 订阅地址
   * @param {Function} callback 消息回调
   * @returns {Object|null} 订阅对象
   */
  doSubscribe(destination, callback) {
    if (!this.stomp || !this.connected) {
      return null
    }

    // 已存在订阅时先取消，避免重复订阅
    this.unsubscribeActual(destination)

    console.log('开启订阅：', destination)

    const subscription = this.stomp.subscribe(destination, message => {
      try {
        // 兼容 JSON 和普通文本消息
        let data

        try {
          data = JSON.parse(message.body)
        } catch {
          data = message.body
        }

        callback(data)
      } catch (error) {
        console.error(
          'WebSocket 消息处理失败：',
          destination,
          error
        )
      }
    })

    this.subscriptions.set(destination, subscription)

    return subscription
  }

  /**
   * 取消实际订阅
   *
   * @param {string} destination 订阅地址
   */
  unsubscribeActual(destination) {
    const subscription = this.subscriptions.get(destination)

    if (subscription) {
      subscription.unsubscribe()
      this.subscriptions.delete(destination)
    }
  }

  /**
   * 取消订阅
   *
   * @param {string} destination 订阅地址
   */
  unsubscribe(destination) {
    console.log('关闭订阅：', destination)

    // 同时删除待恢复的订阅
    this.pendingSubscriptions.delete(destination)

    this.unsubscribeActual(destination)
  }

  /**
   * 恢复等待中的订阅
   */
  flushPendingSubscriptions() {
    if (!this.connected || !this.stomp) {
      return
    }

    this.pendingSubscriptions.forEach((callback, destination) => {
      this.doSubscribe(destination, callback)
    })
  }

  /**
   * 断开 WebSocket 连接
   *
   * @returns {Promise<void>}
   */
  async disconnect() {
    const client = this.stomp

    if (!client) {
      this.connected = false
      this.connecting = false
      return
    }

    // 先更新状态，避免断开过程中继续订阅
    this.connected = false
    this.connecting = false
    this.subscriptions.clear()

    // 清除当前客户端引用
    this.stomp = null

    // 结束正在等待的连接请求，避免 Promise 悬挂
    this.rejectConnectionWaiters(
      new Error('WebSocket connection was manually closed')
    )

    try {
      await client.deactivate()
      console.log('WebSocket 已断开')
    } catch (error) {
      console.error('WebSocket 断开失败：', error)
    }
  }
}

export default new WebSocketManager()
