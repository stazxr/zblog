import qs from 'qs'
import api from '@/utils/request'

const portalApi = '/api/portal'

export default {
  // 获取网站初始化信息
  init: params => {
    return api.httpRequest().get(`${portalApi}/init`, params)
  },
  // 获取Web端登录用户信息
  webLoginId: params => {
    return api.httpRequest().get(`${portalApi}/webLoginId`, params)
  },
  // 记录访客信息
  recordVisitor: params => {
    return api.httpRequest().post(`${portalApi}/recordVisitor`, params)
  },
  // 记录访客日志
  recordVisitorLog: params => {
    return api.httpRequest().post(`${portalApi}/recordVisitorLog`, params)
  },
  // 获取弹幕列表
  queryBarrageMessageList: params => {
    return api.httpRequest().get(`${portalApi}/queryBarrageMessageList`, params)
  },
  // 发送弹幕
  addBarrageMessage: params => {
    return api.httpRequest().post(`${portalApi}/addBarrageMessage`, params)
  },
  // 弹幕点赞
  likeBarrageMessage: params => {
    return api.httpRequest().post(`${portalApi}/likeBarrageMessage`, qs.stringify(params), {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' }
    })
  },
  // 获取友链列表
  queryFriendLinkList: params => {
    return api.httpRequest().get(`${portalApi}/queryFriendLinkList`, params)
  },
  // 友链申请
  applyFriendLink: params => {
    return api.httpRequest().post(`${portalApi}/applyFriendLink`, params)
  },
  // 记录友链点击日志
  recordFriendLinkClickLog: params => {
    return api.httpRequest().post(`${portalApi}/recordFriendLinkClickLog`, qs.stringify(params), {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' }
    })
  },
  // 获取表情包
  queryCommentImageList: params => {
    return api.httpRequest().get(`${portalApi}/queryCommentImageList`, params)
  },
  // 获取评论总数
  queryCommentTotal: params => {
    return api.httpRequest().get(`${portalApi}/queryCommentTotal`, params)
  },
  // 获取评论列表
  queryCommentList: params => {
    return api.httpRequest().get(`${portalApi}/queryCommentList`, params)
  },
  // 获取评论回复列表
  queryCommentReplyList: params => {
    return api.httpRequest().get(`${portalApi}/queryCommentReplyList`, params)
  },
  // 保存评论
  saveComment: params => {
    return api.httpRequest().post(`${portalApi}/saveComment`, params)
  },
  // 点赞评论
  likeComment: params => {
    return api.httpRequest().post(`${portalApi}/likeComment`, qs.stringify(params), {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' }
    })
  },
  // 删除评论
  deleteComment: params => {
    return api.httpRequest().post(`${portalApi}/deleteComment`, qs.stringify(params), {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' }
    })
  },
  // 查询前台文章列表
  queryArticleList: params => {
    return api.httpRequest().get(`${portalApi}/queryArticleList`, params)
  },
  // 查询精选文章列表
  queryFeaturedArticleList: params => {
    return api.httpRequest().get(`${portalApi}/queryFeaturedArticleList`, params)
  },

  // 文章导航与侧边栏
  queryArticleIndex: () => api.httpRequest().get(portalApi + '/queryArticleIndex'),
  queryArticleDetail: articleId => api.httpRequest().get(portalApi + '/queryArticleDetail', { articleId }),
  viewArticle: articleId => api.httpRequest().post(portalApi + '/viewArticle', qs.stringify({ articleId }), {
    headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' },
    silent: true
  }),
  releases: params => api.httpRequest().get(portalApi + '/releases', params),
  collection: params => api.httpRequest().get(portalApi + '/collection', params),
  reaction: params => api.httpRequest().post(portalApi + '/reaction', params),
  logout: () => api.httpRequest().post('/api/logout'),
  queryPageInfo: () => api.httpRequest().get(portalApi + '/queryPageInfo')
}
