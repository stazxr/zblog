-- 仅用于全新安装。在 zblog-database 目录通过 node db.mjs init 执行。
SET NAMES utf8mb4;
CREATE DATABASE zblog CHARACTER SET utf8mb4 COLLATE utf8mb4_bin;
CREATE DATABASE zblog_props CHARACTER SET utf8 COLLATE utf8_bin;
USE zblog_props;
CREATE TABLE `sys_props`  (
  `KEY` varchar(150) NOT NULL COMMENT 'props key',
  `VALUE` varchar(2000) DEFAULT NULL COMMENT 'props value',
  `GROUP` varchar(30) NOT NULL COMMENT 'props 所属组',
  `REMARK` varchar(300) DEFAULT NULL COMMENT '备注',
  INDEX `idx_props_key`(`KEY`) USING BTREE,
  PRIMARY KEY (`GROUP`, `KEY`)
) ENGINE = InnoDB CHARACTER SET = utf8 COLLATE = utf8_bin COMMENT = '系统配置表' ROW_FORMAT = DYNAMIC;

INSERT INTO `sys_props` VALUES ('zblog.server.remoteIp.internalProxies', '127\.0\.0\.1|::1|0:0:0:0:0:0:0:1', 'zblog.service', 'Tomcat 可信内部代理 IP 正则，默认仅信任本机回环地址。禁止留空或匹配全部地址，修改后重启生效');
INSERT INTO `sys_props` VALUES ('zblog.security.PrivateKey', 'MIIEvgIBADANBgkqhkiG9w0BAQEFAASCBKgwggSkAgEAAoIBAQDUPu7F/BhTalpYTESI/jnT+TKyN5M7HrC/jIjRLBZOT1kFz9FcBaJiWgHMmcuCPxVoE64UNNMdx4FvX7lC12ROcincMqUujH+41pPFsS77nntI4HDUviqzk3MtfOovOp/XMX40MhX7twVprXMa/ElS/8AvsooD0nELEsk2Lpr+Qwgwn5jfNF0d+EHJhv2HuPfW8VOXWI7bp2m4US24Hciwt+jv+bLstljSwP9AiY/KV49Ud84PC/Nu4gW1pyLSn/ovG4RgRmhxEJR9Z0H6V8uSosK0XlFMhinyqMsmdxdbqhVTofC6Yi5FSkvYsH1xOvOzhD9ssNaoF0OUIqjhQJlxAgMBAAECggEASANCSHKMXmELXkIiTsjTHhTDGqy4i6qSFau9EBuBRfiuH8avJiXTPsODMMRNxFdbEAD9Y2W467WxOPSliwRByEv73/ZfDTgmbbSAVucTJdRTyBo+rjAHlP5GafykCHo/mWf1hggoZUtnzr9G+rT2u+6CaqyNH1bbfAJXusZ9WB8P46kLvlr7X22NfgJteGiG7uWF4f0EodIax9XMv+KAPQaMpTHa0oP17x+7xtJOn4djXVzpQynzlEYazrp9W1IIEJPvYQpbdkNi6hOUnLJjEps42miOCWkBnUpxQc5Ik6+YXXltYEN4Xh0E7LNnolCJVJlDgm6wIciKwdnpIhZT8QKBgQD0GWshFom9KOdLztByo0EIWnypF3hwLeplfGh9I93PnAWTfosBTJBNHEv1SkL3MEX9dWXFNsjtOztJOZMC4l/Tu7VTY2ejESM+P1upm3K5WfH+/AgWsyF//Q1dMerQOSf2Jq56DEnP34qN2Cv2t6udCMb/o3RwjAwU2x1++4Zb/wKBgQDel/Q7pcYwk7+3K5MWw5xeqTZlPmcol9UYMrElHa0RQ2ggKh2wbIn442JazId3SRZHoLavLoZ1QJKHvwXBd1OXSvdMyqd1GZLg1yM8FJRMsgJ3TUwL4WH1ReuTZGmHE9yoiOUnouUbMK6HsAQVvagSf2vIbJnmW36sXp0Nk2TKjwKBgHvA70lFLevS8wDCB3g3QF9F0PHBTnRBMxbkrezT5D6/MSyH+V1dPcN6VyAy2CSOOs23WTNVBSUQ5IvJPrk1n7Ou9M0kFoTbyWxjnsssXkuOSFwn1sn7Yz6KQt4+0ndiotnu3oJN/JYBFTO4pwFcOQtSSeGNMxlkRzPDqv6X8pRtAoGBALe/kGm8ywJGtTgrzFw6Vdb+sFybSuUDkXFMR1dwS/G4RzhmC+QbdTnz2rlBpYIe3zl5vdSW/3/DMjLEyaePLX3y8Hp/wAS2e70HW5q5EkLNn6OEN4aHIyop8fHWLhbHmpu1hhVWLvJnGWwBLR4VVa0PapYksFasqMD5yYPvbICZAoGBAIeMFMBZHy1RFpzRrUxhQYoxaXbuAnxdj2NTxXS4sTYYNo7CUMQz2pIjxUV5M5126C1ggF8tvIw0GSJcWV1MJC0k4WBdTK69Q2V5WOPMIXnatl8sBMzd8dPQ6eYY8DHuVveB1SNC5k9AAx/FXlWCOXSJ8kmkY34AhC9b7BirETQL', 'zblog.service', '默认私钥');
INSERT INTO `sys_props` VALUES ('zblog.security.PublicKey', 'MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEA1D7uxfwYU2paWExEiP450/kysjeTOx6wv4yI0SwWTk9ZBc/RXAWiYloBzJnLgj8VaBOuFDTTHceBb1+5QtdkTnIp3DKlLox/uNaTxbEu+557SOBw1L4qs5NzLXzqLzqf1zF+NDIV+7cFaa1zGvxJUv/AL7KKA9JxCxLJNi6a/kMIMJ+Y3zRdHfhByYb9h7j31vFTl1iO26dpuFEtuB3IsLfo7/my7LZY0sD/QImPylePVHfODwvzbuIFtaci0p/6LxuEYEZocRCUfWdB+lfLkqLCtF5RTIYp8qjLJncXW6oVU6HwumIuRUpL2LB9cTrzs4Q/bLDWqBdDlCKo4UCZcQIDAQAB', 'zblog.service', '默认公钥');
INSERT INTO `sys_props` VALUES ('zblog.multipart.maxFileSize', '200MB', 'zblog.service', '限制单个文件上传大小');
INSERT INTO `sys_props` VALUES ('zblog.multipart.maxRequestSize', '200MB', 'zblog.service', '整个 HTTP multipart 请求大小，如多文件，一般 max-request-size >= max-file-size');
INSERT INTO `sys_props` VALUES ('zblog.multipart.fileSizeThreshold', '1MB', 'zblog.service', '上传文件时，没超过这个值，写入内存，超过则写入磁盘');
INSERT INTO `sys_props` VALUES ('zblog.multipart.location', '/tmp', 'zblog.service', '临时文件的存放目录，linux场景下某些系统 /tmp 目录很小，需要重新客户化这个参数');
INSERT INTO `sys_props` VALUES ('zblog.database.driver', 'com.mysql.cj.jdbc.Driver', 'zblog.service', '数据库驱动');
INSERT INTO `sys_props` VALUES ('zblog.database.url', 'jdbc:mysql://127.0.0.1:3306/zblog?allowPublicKeyRetrieval=true&useSSL=false&useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai&connectTimeout=5000&socketTimeout=30000', 'zblog.service', '数据库链接');
INSERT INTO `sys_props` VALUES ('zblog.database.username', 'root', 'zblog.service', '数据库用户');
INSERT INTO `sys_props` VALUES ('zblog.database.password', 'root', 'zblog.service', '数据库密码');
INSERT INTO `sys_props` VALUES ('zblog.database.pool.initialSize', '5', 'zblog.service', '数据库连接池的初始连接数，建议 InitialSize ≥ MinIdle');
INSERT INTO `sys_props` VALUES ('zblog.database.pool.minIdle', '5', 'zblog.service', '数据库连接池的最小连接数');
INSERT INTO `sys_props` VALUES ('zblog.database.pool.maxActive', '10', 'zblog.service', '数据库连接池的最大连接数');
INSERT INTO `sys_props` VALUES ('zblog.database.pool.maxWait', '10000', 'zblog.service', '连接池的最大等待时间（毫秒），当连接池已无可用连接时，线程最多等待该时间，超时后仍未获取到连接，则抛出获取连接超时异常');
INSERT INTO `sys_props` VALUES ('zblog.database.slowSqlMills', '3000', 'zblog.service', '慢SQL阙值（毫秒），根据项目情况按需调整');
INSERT INTO `sys_props` VALUES ('zblog.database.druid.page.enabled', 'true', 'zblog.service', '是否启用 Druid Web 监控页面，生产环境建议仅在确有监控需求时开启，并配合 Nginx 做访问控制');
INSERT INTO `sys_props` VALUES ('zblog.database.druid.page.loginUsername', 'admin', 'zblog.service', 'Druid 监控页面登录用户名');
INSERT INTO `sys_props` VALUES ('zblog.database.druid.page.loginPassword', 'admin', 'zblog.service', 'Druid 监控页面登录密码');
INSERT INTO `sys_props` VALUES ('zblog.redis.database', '0', 'zblog.service', '指定 Redis 使用的数据库索引，Redis 默认有 16 个数据库，索引从 0 到 15');
INSERT INTO `sys_props` VALUES ('zblog.redis.host', '127.0.0.1', 'zblog.service', 'Redis 服务器地址');
INSERT INTO `sys_props` VALUES ('zblog.redis.port', '6379', 'zblog.service', 'Redis 服务器的端口号');
INSERT INTO `sys_props` VALUES ('zblog.redis.password', 'redisPwd', 'zblog.service', 'Redis 服务器的密码');
INSERT INTO `sys_props` VALUES ('zblog.redis.connect.timeout', '3000ms', 'zblog.service', '建立 TCP 连接超时时间，单位为毫秒，用于定义客户端连接到 Redis 服务器的最大等待时间');
INSERT INTO `sys_props` VALUES ('zblog.redis.read.timeout', '5000ms', 'zblog.service', 'Redis 命令执行等待时间');
INSERT INTO `sys_props` VALUES ('zblog.redis.lettuce.pool.minIdle', '5', 'zblog.service', '连接池中保持的最小空闲连接数');
INSERT INTO `sys_props` VALUES ('zblog.redis.lettuce.pool.maxIdle', '10', 'zblog.service', '连接池中允许的最大空闲连接数');
INSERT INTO `sys_props` VALUES ('zblog.redis.lettuce.pool.maxActive', '50', 'zblog.service', '连接池中允许的最大活动连接数，如果活动连接数超过此值，将会有新的连接请求被阻塞或抛出异常');
INSERT INTO `sys_props` VALUES ('zblog.redis.lettuce.pool.maxWait', '3000ms', 'zblog.service', '从连接池中获取连接时的最大等待时间，单位为毫秒。如果超过此时间仍未获取到连接，将会抛出异常');
INSERT INTO `sys_props` VALUES ('zblog.redis.lettuce.pool.timeBetweenEvictionRuns', '60000ms', 'zblog.service', '连接池中连接的清理周期，单位为毫秒。用于定义多长时间执行一次空闲连接的检查和清理，以保持连接池的健康');
INSERT INTO `sys_props` VALUES ('zblog.bas.thread.pool.coreSize', '5', 'zblog.service', '核心线程数');
INSERT INTO `sys_props` VALUES ('zblog.bas.thread.pool.maxSize', '10', 'zblog.service', '最大线程数');
INSERT INTO `sys_props` VALUES ('zblog.bas.thread.pool.queueSize', '50', 'zblog.service', '任务队列容量');
INSERT INTO `sys_props` VALUES ('zblog.bas.thread.pool.keepAliveSeconds', '60', 'zblog.service', '非核心线程空闲存活时间（秒），超过该时间未执行任务将被回收');
INSERT INTO `sys_props` VALUES ('zblog.bas.thread.pool.threadNamePrefix', 'zblog-', 'zblog.service', '线程名称前缀');
INSERT INTO `sys_props` VALUES ('zblog.bas.thread.pool.shutdown.waitForTasksToComplete', 'true', 'zblog.service', '应用关闭时是否等待线程池中的任务执行完成，避免异步任务被直接中断');
INSERT INTO `sys_props` VALUES ('zblog.bas.thread.pool.shutdown.awaitTerminationSeconds', '30', 'zblog.service', '应用关闭时最多等待任务完成的时间（秒），超时后继续关闭');
INSERT INTO `sys_props` VALUES ('zblog.bas.thread.pool.monitor.enabled', 'true', 'zblog.service', '是否开启线程池运行状态监控日志');
INSERT INTO `sys_props` VALUES ('zblog.bas.thread.pool.monitor.interval', '10000', 'zblog.service', '线程池监控日志打印间隔，单位毫秒');
INSERT INTO `sys_props` VALUES ('zblog.bas.cache.type', 'memory', 'zblog.service', '全局缓存类型，支持 memory 或 redis');
INSERT INTO `sys_props` VALUES ('zblog.bas.i18n.cacheTtl', '300000', 'zblog.service', '国际化消息缓存刷新周期，单位毫秒');
INSERT INTO `sys_props` VALUES ('zblog.bas.context.deploy.area', '', 'zblog.service', '部署地域，JVM 参数优先，否则使用数据库配置');
INSERT INTO `sys_props` VALUES ('zblog.bas.context.deploy.center', '', 'zblog.service', '部署机房/可用区，JVM 参数优先，否则使用数据库配置');
INSERT INTO `sys_props` VALUES ('zblog.bas.context.deploy.unit', '0', 'zblog.service', '部署单元，JVM 参数优先，否则使用数据库配置，默认 0');
INSERT INTO `sys_props` VALUES ('zblog.bas.context.deploy.ip', '', 'zblog.service', '部署 IP，JVM 参数优先，否则自动获取本机 IP');
INSERT INTO `sys_props` VALUES ('zblog.bas.sequence.datacenter.id', '0', 'zblog.service', 'Snowflake 数据中心编号');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.storage.type', '1', 'zblog.service', '文件存储类型：1-本地；2-阿里云 OSS；3-七牛云 Kodo；4-腾讯云 COS');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.local.enabled', 'true', 'zblog.service', '是否启用本地文件存储');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.local.fileAccessUrl', 'http://localhost:${server.port}/file/', 'zblog.service', '本地文件访问 URL 前缀');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.local.storagePathPrefix', '/appuser/upload/common', 'zblog.service', '本地文件存储路径前缀');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.oss.enabled', 'false', 'zblog.service', '是否启用阿里云 OSS 对象存储');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.oss.fileAccessUrl', '', 'zblog.service', '阿里云 OSS 文件访问 URL 前缀');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.oss.storagePathPrefix', '', 'zblog.service', '阿里云 OSS 文件存储路径前缀');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.oss.accessKey', '', 'zblog.service', '阿里云 AccessKey ID');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.oss.secretKey', '', 'zblog.service', '阿里云 AccessKey Secret');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.oss.endpoint', '', 'zblog.service', '阿里云 OSS Endpoint');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.oss.bucketName', '', 'zblog.service', '阿里云 OSS 存储桶名称');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.kodo.enabled', 'false', 'zblog.service', '是否启用七牛云 Kodo 对象存储');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.kodo.fileAccessUrl', '', 'zblog.service', '七牛云 Kodo 文件访问 URL');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.kodo.storagePathPrefix', '', 'zblog.service', '七牛云 Kodo 文件存储路径前缀');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.kodo.accessKey', '', 'zblog.service', '七牛云 AccessKey（AK）');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.kodo.secretKey', '', 'zblog.service', '七牛云 SecretKey（SK）');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.kodo.zone', '', 'zblog.service', '七牛云存储区域');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.kodo.zoneName', '', 'zblog.service', '七牛云存储空间名称');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.cos.enabled', 'false', 'zblog.service', '是否启用腾讯云 COS 对象存储');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.cos.fileAccessUrl', '', 'zblog.service', '腾讯云 COS 文件访问 URL 前缀');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.cos.storagePathPrefix', '', 'zblog.service', '腾讯云 COS 文件存储路径前缀');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.cos.accessKey', '', 'zblog.service', '腾讯云访问密钥 ID');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.cos.secretKey', '', 'zblog.service', '腾讯云 COS SecretKey');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.cos.region', '', 'zblog.service', '腾讯云 COS 所在地域');
INSERT INTO `sys_props` VALUES ('zblog.bas.file.cos.bucketName', '', 'zblog.service', '腾讯云 COS 存储桶名称');
INSERT INTO `sys_props` VALUES ('zblog.bas.cors.allowedOriginPatterns', '*', 'zblog.service', 'CORS允许的跨域来源，多个来源使用逗号分隔');
INSERT INTO `sys_props` VALUES ('zblog.bas.security.password.limitedDay', '90', 'zblog.service', '密码有效天数');
INSERT INTO `sys_props` VALUES ('zblog.bas.security.password.historyCount', '-1', 'zblog.service', '新密码不能与最近X次密码重复，-1表示关闭校验');
INSERT INTO `sys_props` VALUES ('zblog.bas.security.enableAdditionalChecks', 'false', 'zblog.service', '是否启用额外登录认证校验');
INSERT INTO `sys_props` VALUES ('zblog.bas.security.lock.maxFailCount', '0', 'zblog.service', '允许登录失败最大次数，0表示不锁定');
INSERT INTO `sys_props` VALUES ('zblog.bas.security.lock.duration', 'PT5M', 'zblog.service', '账号锁定时长，ISO-8601 Duration格式，例如PT5M表示5分钟');
INSERT INTO `sys_props` VALUES ('zblog.bas.security.jwt.accessTokenTtl', '1800', 'zblog.service', '访问令牌有效时间（秒）');
INSERT INTO `sys_props` VALUES ('zblog.bas.security.jwt.refreshTokenTtl', '604800', 'zblog.service', '刷新令牌有效时间（秒）');
INSERT INTO `sys_props` VALUES ('zblog.bas.security.jwt.allowedRenewToken', 'true', 'zblog.service', '是否允许访问令牌续签');
INSERT INTO `sys_props` VALUES ('zblog.bas.security.jwt.checkIpChange', 'false', 'zblog.service', '是否检查访问令牌请求IP变化');
INSERT INTO `sys_props` VALUES ('zblog.bas.security.jwt.cert.alias', 'zblog', 'zblog.service', 'JWT签名证书别名');
INSERT INTO `sys_props` VALUES ('zblog.bas.security.jwt.cert.keyPassword', '123456', 'zblog.service', 'JWT签名证书密钥密码');
INSERT INTO `sys_props` VALUES ('zblog.bas.security.jwt.cert.location', 'classpath:zblog.jks', 'zblog.service', 'JWT签名证书文件路径，支持 Spring Resource 位置');
INSERT INTO `sys_props` VALUES ('zblog.bas.security.jwt.claims.issuer', 'zblog', 'zblog.service', 'JWT签发者');
INSERT INTO `sys_props` VALUES ('zblog.bas.security.jwt.claims.audience', 'zblog', 'zblog.service', 'JWT接收方');
INSERT INTO `sys_props` VALUES ('zblog.bas.security.jwt.cookie.domain', '', 'zblog.service', 'JWT Cookie域名');
INSERT INTO `sys_props` VALUES ('zblog.bas.security.jwt.cookie.secure', 'false', 'zblog.service', '是否仅允许HTTPS传输JWT Cookie');
INSERT INTO `sys_props` VALUES ('zblog.bas.security.jwt.cookie.httpOnly', 'true', 'zblog.service', '是否禁止JavaScript访问JWT Cookie');
INSERT INTO `sys_props` VALUES ('zblog.bas.security.jwt.cookie.sameSite', 'Lax', 'zblog.service', 'JWT Cookie SameSite策略：Strict、Lax、None');
INSERT INTO `sys_props` VALUES ('zblog.bas.security.jwt.cookie.path', '/api', 'zblog.service', 'Access Token Cookie生效路径');
INSERT INTO `sys_props` VALUES ('zblog.bas.security.jwt.cookie.refreshPath', '/api/auth/refresh', 'zblog.service', 'Refresh Token Cookie生效路径');
INSERT INTO `sys_props` VALUES ('zblog.bas.swagger.enable', 'true', 'zblog.service', '是否启用接口文档');
INSERT INTO `sys_props` VALUES ('zblog.bas.swagger.title', 'Z-BLOG 接口文档', 'zblog.service', '接口文档标题');
INSERT INTO `sys_props` VALUES ('zblog.bas.swagger.description', 'Z-BLOG 是一款基于 MIT 协议的前后端分离博客框架，同时也可用作为前后端分离脚手架，快速进行项目搭建，仓库链接：https://github.com/stazxr/zblog', 'zblog.service', '接口文档描述');
INSERT INTO `sys_props` VALUES ('zblog.bas.swagger.serverUrl', 'http://localhost:8081', 'zblog.service', '接口服务地址');
INSERT INTO `sys_props` VALUES ('zblog.bas.swagger.version', '5.0 & P1.0', 'zblog.service', '接口文档版本');
INSERT INTO `sys_props` VALUES ('zblog.bas.swagger.contact.name', '孙涛', 'zblog.service', '接口文档联系人姓名');
INSERT INTO `sys_props` VALUES ('zblog.bas.swagger.contact.email', 'stazxr@qq.com', 'zblog.service', '接口文档联系人邮箱');
INSERT INTO `sys_props` VALUES ('zblog.bas.swagger.contact.url', 'https://github.com/stazxr/zblog', 'zblog.service', '接口文档联系人主页');
INSERT INTO `sys_props` VALUES ('zblog.bas.aopLog.enabled', 'true', 'zblog.service', '是否启用切面日志');
INSERT INTO `sys_props` VALUES ('zblog.bas.aopLog.async', 'true', 'zblog.service', '是否开启异步日志写入');
INSERT INTO `sys_props` VALUES ('zblog.bas.aopLog.recordParam', 'true', 'zblog.service', '是否记录接口请求参数');
INSERT INTO `sys_props` VALUES ('zblog.bas.aopLog.recordResult', 'true', 'zblog.service', '是否记录接口返回值');
INSERT INTO `sys_props` VALUES ('zblog.bas.aopLog.maxParamLength', '5000', 'zblog.service', '接口请求参数最大记录长度，超过部分将被截断');
INSERT INTO `sys_props` VALUES ('zblog.bas.aopLog.maxResultLength', '5000', 'zblog.service', '接口返回值最大记录长度，超过部分将被截断');
INSERT INTO `sys_props` VALUES ('zblog.bas.websocket.allowedOriginPatterns', '*', 'zblog.service', 'WebSocket允许的跨域来源，多个来源使用逗号分隔');
INSERT INTO `sys_props` VALUES ('zblog.audit.tms.enabled', 'false', 'zblog.service', '是否启用腾讯云内容审核');
INSERT INTO `sys_props` VALUES ('zblog.audit.tms.accessKey', '', 'zblog.service', '腾讯云 SecretId（访问密钥 ID）');
INSERT INTO `sys_props` VALUES ('zblog.audit.tms.secretKey', '', 'zblog.service', '腾讯云 SecretKey（访问密钥）');
INSERT INTO `sys_props` VALUES ('zblog.audit.tms.region', '', 'zblog.service', '腾讯云 TMS 所在地域');
INSERT INTO `sys_props` VALUES ('zblog.audit.tms.bizType', '', 'zblog.service', '识别策略编号（默认）');
INSERT INTO `sys_props` VALUES ('zblog.audit.tms.endpoint', '', 'zblog.service', '腾讯云 TMS 接口地址');
INSERT INTO `sys_props` VALUES ('zblog.audit.tms.connectTimeout', '1000', 'zblog.service', 'TMS 连接超时时间（毫秒）');
INSERT INTO `sys_props` VALUES ('zblog.audit.tms.readTimeout', '3000', 'zblog.service', 'TMS 读取超时时间（毫秒）');
INSERT INTO `sys_props` VALUES ('zblog.audit.tms.degradeOnFailure', 'true', 'zblog.service', 'TMS 是否开启失败降级');
INSERT INTO `sys_props` VALUES ('zblog.audit.tms.maxTextLength', '5000', 'zblog.service', 'TMS 最大文本长度限制');

USE zblog;
SET SESSION sql_mode = 'NO_AUTO_VALUE_ON_ZERO';
CREATE TABLE IF NOT EXISTS `secret_key_check` (
  `ID` TINYINT UNSIGNED NOT NULL COMMENT '系统主密钥校验记录编号，固定为1',
  `VERIFIER` VARCHAR(255) DEFAULT NULL COMMENT '主密钥一致性校验密文',
  `CREATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`ID`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='系统主密钥校验表';

CREATE TABLE IF NOT EXISTS `zb_setting` (
  `SETTING_KEY` VARCHAR(32) NOT NULL COMMENT '配置项唯一标识',
  `BODY` JSON NOT NULL COMMENT '配置内容（JSON格式）',
  `REVISION` INT NOT NULL COMMENT '配置版本号（乐观锁）',
  `EDITOR` BIGINT NOT NULL COMMENT '最后修改用户id',
  `UPDATED` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '配置更新时间',
  PRIMARY KEY (`SETTING_KEY`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='系统配置表';

CREATE TABLE `user` (
  `ID` BIGINT UNSIGNED NOT NULL,
  VERSION INT NOT NULL DEFAULT 1 COMMENT '乐观锁',
  `USERNAME` VARCHAR(20) NOT NULL COMMENT '用户名，可用于登录',
  `PASSWORD` VARCHAR(200) DEFAULT NULL COMMENT '登录密码',
  `USER_TYPE` TINYINT NOT NULL COMMENT '用户类型: 0-系统用户;1-普通用户;2-管理员用户;3-测试用户;4-临时用户',
  `USER_STATUS` TINYINT NOT NULL COMMENT '用户状态: 0-正常;1-禁用;2-锁定',
  `NICKNAME` VARCHAR(50) NOT NULL COMMENT '昵称',
  `EMAIL` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `GENDER` TINYINT NOT NULL DEFAULT 3 COMMENT '性别: 1-男;2-女;3-隐藏',
  `SIGNATURE` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '座右铭',
  `WEBSITE` VARCHAR(255) NOT NULL DEFAULT '' COMMENT '个人网站',
  `HEAD_IMG_URL` VARCHAR(512) DEFAULT '' COMMENT '头像链接',
  `EXPIRE_TIME` DATETIME(3) DEFAULT NULL COMMENT '临时账户的用户过期时间',
  `CHANGE_PASSWORD_TIME` DATETIME(3) DEFAULT NULL COMMENT '密码修改时间',
  `PASSWORD_EXPIRE_TIME` DATETIME(3) DEFAULT NULL COMMENT '密码到期时间',
  `LOGIN_ERROR_COUNT` TINYINT DEFAULT 0 COMMENT '登录失败次数',
  `LOCKED_EXPIRE_TIME` DATETIME(3) DEFAULT NULL COMMENT '用户锁定到期时间',
  `SUCCESS_LOGIN_TIME` DATETIME(3) DEFAULT NULL COMMENT '成功登录时间',
  `DELETED` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  `CREATE_USER` BIGINT NOT NULL COMMENT '创建用户',
  `CREATE_TIME` DATETIME(3) NOT NULL COMMENT '创建时间',
  `UPDATE_USER` BIGINT DEFAULT NULL COMMENT '更新用户',
  `UPDATE_TIME` DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`ID`) USING BTREE,
  UNIQUE KEY `uk_user_username` (`USERNAME`),
  UNIQUE KEY `uk_user_nickname` (`NICKNAME`)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC COMMENT='用户表';

CREATE INDEX idx_user_username_deleted ON user(`USERNAME`, `DELETED`);

CREATE INDEX idx_user_deleted_type_status ON user(`DELETED`, `USER_TYPE`, `USER_STATUS`);

CREATE INDEX idx_user_successLogin ON user(`SUCCESS_LOGIN_TIME` DESC);

CREATE TABLE `user_pass_log` (
  `ID` BIGINT UNSIGNED NOT NULL,
  `USER_ID` BIGINT NOT NULL COMMENT '用户ID',
  `PASSWORD` VARCHAR(200) NOT NULL COMMENT '历史密码',
  `CHANGE_PASSWORD_TIME` DATETIME(3) DEFAULT NULL COMMENT '密码修改时间',
  PRIMARY KEY (`ID`) USING BTREE
) ENGINE=INNODB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='用户密码更新记录表';

CREATE INDEX idx_upl_uid_time ON user_pass_log (`USER_ID`, `CHANGE_PASSWORD_TIME` DESC);

CREATE TABLE `user_login_log` (
  `ID` BIGINT UNSIGNED NOT NULL,
  `USER_ID` BIGINT NOT NULL COMMENT '用户ID',
  `LOGIN_TIME` DATETIME(3) NOT NULL COMMENT '登录时间',
  `LOGIN_CHAN` CHAR(4) NOT NULL COMMENT '登录渠道',
  `LOGIN_TYPE` CHAR(4) NOT NULL COMMENT '登录类型',
  `LOGIN_IP` VARCHAR(15) NOT NULL COMMENT '登录IP',
  `LOGIN_ADDRESS` VARCHAR(255) DEFAULT NULL COMMENT '登录地址',
  `LOGIN_BROWSER` VARCHAR(255) COMMENT '浏览器',
  `LOGIN_BROWSER_VERSION` VARCHAR(255) COMMENT '浏览器版本',
  `LOGIN_PLATFORM` VARCHAR(255) COMMENT '平台',
  `USER_AGENT` VARCHAR(512) COMMENT '用户代理（保留字段）',
  `IS_SUCCESS` TINYINT NOT NULL COMMENT '登录是否成功',
  `REMARK` VARCHAR(255) COMMENT '备注',
  `CREATE_DATE` CHAR(10) NOT NULL COMMENT '创建日期',
  `CREATE_TIME` DATETIME(3) NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`ID`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='用户登录日志';

CREATE INDEX idx_ull_uid_success_time ON user_login_log (`USER_ID`, `IS_SUCCESS`, `LOGIN_TIME` DESC);

CREATE INDEX idx_ull_success_chan_type_time ON user_login_log (`IS_SUCCESS`, `LOGIN_CHAN`, `LOGIN_TYPE`, `LOGIN_TIME` DESC);

CREATE TABLE `role` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '角色编号',
  VERSION INT NOT NULL DEFAULT 1 COMMENT '乐观锁',
  `ROLE_NAME` VARCHAR(25) NOT NULL COMMENT '角色名称',
  `ROLE_CODE` VARCHAR(25) NOT NULL COMMENT '角色编码',
  `ROLE_DESC` VARCHAR(255) NOT NULL DEFAULT '' COMMENT '角色描述',
  `ENABLED` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  `DELETED` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  `CREATE_USER` BIGINT NOT NULL COMMENT '创建用户',
  `CREATE_TIME` DATETIME(3) NOT NULL COMMENT '创建时间',
  `UPDATE_USER` BIGINT DEFAULT NULL COMMENT '更新用户',
  `UPDATE_TIME` DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`ID`) USING BTREE,
  UNIQUE KEY `uk_role_roleCode` (`ROLE_CODE`)
) ENGINE=INNODB ROW_FORMAT=DYNAMIC COMMENT='角色表';

CREATE TABLE `user_role_relation` (
  `USER_ID` BIGINT NOT NULL COMMENT '用户编号',
  `ROLE_ID` BIGINT NOT NULL COMMENT '角色编号',
  `DELETED` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  UNIQUE KEY `uk_urr_user_role` (`USER_ID`, `ROLE_ID`)
) ENGINE=INNODB ROW_FORMAT=DYNAMIC COMMENT='用户角色关联表';

CREATE INDEX idx_urr_user_del_role ON user_role_relation (`USER_ID`, `DELETED`, `ROLE_ID`);

CREATE INDEX idx_urr_role_del_user ON user_role_relation (`ROLE_ID`, `DELETED`, `USER_ID`);

CREATE TABLE `permission` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '权限编号',
  `PID` BIGINT DEFAULT NULL COMMENT '上级权限编号',
  `PERM_NAME` VARCHAR(50) NOT NULL COMMENT '权限名称',
  `PERM_CODE` VARCHAR(100) DEFAULT NULL COMMENT '权限编码',
  `PERM_TYPE` TINYINT(1) NOT NULL COMMENT '权限类型: 1-目录;2-菜单;3-按钮',
  `PERM_LEVEL` TINYINT(1) NOT NULL COMMENT '权限访问级别: 1-公开权限;2-公共权限;4-受控权限',
  `COMPONENT_NAME` VARCHAR(100) DEFAULT NULL COMMENT '组件名称',
  `ROUTER_PATH` VARCHAR(1000) DEFAULT NULL COMMENT '路由地址',
  `ICON` VARCHAR(1000) DEFAULT NULL COMMENT '权限图标',
  `SORT` INT(11) NOT NULL DEFAULT 99999 COMMENT '排序字段',
  `CACHEABLE` TINYINT(1) DEFAULT NULL COMMENT '是否缓存',
  `HIDDEN` TINYINT(1) DEFAULT NULL COMMENT '是否隐藏',
  `ENABLED` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  `DELETED` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  `VERSION` INT(11) NOT NULL DEFAULT 1 COMMENT '乐观锁',
  `CREATE_USER` BIGINT NOT NULL COMMENT '创建用户',
  `CREATE_TIME` DATETIME(3) NOT NULL COMMENT '创建时间',
  `UPDATE_USER` BIGINT DEFAULT NULL COMMENT '更新用户',
  `UPDATE_TIME` DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`ID`) USING BTREE
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC COMMENT='权限表';

CREATE TABLE `role_permission_relation` (
  `ROLE_ID` BIGINT NOT NULL COMMENT '角色编号',
  `PERM_ID` BIGINT NOT NULL COMMENT '权限编号',
  `DELETED` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  UNIQUE KEY `ROLE_PERM_UNI_INDEX` (`ROLE_ID`, `PERM_ID`)
) ENGINE=INNODB ROW_FORMAT=DYNAMIC COMMENT='角色权限关联表';

CREATE TABLE resource_sync_lock (
  ID TINYINT NOT NULL PRIMARY KEY
) ENGINE=InnoDB COMMENT='接口资源同步锁';

CREATE TABLE `resource` (
  `RESOURCE_NAME` VARCHAR(100) DEFAULT NULL COMMENT '资源名称',
  `RESOURCE_URI` VARCHAR(200) NOT NULL COMMENT '资源请求地址',
  `RESOURCE_METHOD` VARCHAR(10) NOT NULL COMMENT '资源请求方式',
  `RESOURCE_CODE` VARCHAR(200) DEFAULT NULL COMMENT '资源权限编码',
  `RESOURCE_LEVEL` TINYINT NOT NULL COMMENT '资源访问等级（默认配置）',
  INDEX `RESOURCE_CODE_INDEX` (`RESOURCE_CODE`),
  UNIQUE INDEX `RESOURCE_URL_METHOD_UNI_KEY` (`RESOURCE_URI`, `RESOURCE_METHOD`)
) ENGINE=InnoDB COMMENT='资源表';

CREATE TABLE `dict` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '字典编号',
  `PID` BIGINT DEFAULT NULL COMMENT '上级字典编号',
  `DICT_NAME` VARCHAR(50) NOT NULL COMMENT '字典名称',
  `DICT_TYPE` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '类型: 1-组;2-项',
  `DICT_KEY` VARCHAR(50) DEFAULT NULL COMMENT '字典KEY',
  `DICT_VALUE` TEXT DEFAULT NULL COMMENT '字典VALUE',
  `DICT_SORT` INT(11) NOT NULL DEFAULT 99999 COMMENT '排序',
  `DICT_DESC` VARCHAR(100) DEFAULT NULL COMMENT '字典描述',
  `ENABLED` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否启用',
  `DELETED` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  `VERSION` INT(11) NOT NULL DEFAULT 1 COMMENT '乐观锁',
  `CREATE_USER` BIGINT NOT NULL COMMENT '创建用户',
  `CREATE_TIME` DATETIME(3) NOT NULL COMMENT '创建时间',
  `UPDATE_USER` BIGINT DEFAULT NULL COMMENT '更新用户',
  `UPDATE_TIME` DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`ID`) USING BTREE,
  INDEX DICT_PID_INDEX (`PID`),
  INDEX DICT_KEY_TYPE_ENABLED_INDEX (`DICT_KEY`, `DICT_TYPE`, `ENABLED`)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC COMMENT='字典表';

CREATE TABLE `user_wechat_account` (
  `ID` BIGINT NOT NULL COMMENT '主键ID',
  `USER_ID` BIGINT NOT NULL COMMENT '网站用户ID',
  `APP_ID` VARCHAR(64) NOT NULL COMMENT '微信公众号AppID',
  `APP_SECRET` VARCHAR(512) NOT NULL COMMENT '微信公众号AppSecret密文',
  `ACCOUNT_NAME` VARCHAR(100) DEFAULT NULL COMMENT '微信公众号名称',
  `ACCOUNT_AVATAR` VARCHAR(1000) DEFAULT NULL COMMENT '公众号头像',
  `ENABLED` TINYINT NOT NULL DEFAULT 1 COMMENT '是否启用：0否 1是',
  `VERIFY_STATUS` TINYINT NOT NULL DEFAULT 0 COMMENT '授权验证状态：0未验证 1验证成功 2验证失败',
  `VERIFY_TIME` DATETIME DEFAULT NULL COMMENT '最近验证时间',
  `CREATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `UPDATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`ID`) USING BTREE,
  UNIQUE KEY `uk_uwa_user_id` (`USER_ID`),
  UNIQUE KEY `uk_uwa_app_id` (`APP_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户微信公众号配置表';

CREATE TABLE `version` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '版本id',
  `VERSION_NAME` VARCHAR(30) NOT NULL COMMENT '版本名称',
  `UPDATE_CONTENT` TEXT NOT NULL COMMENT '版本更新说明（纯文本）',
  `PUBLISHED_TIME` DATETIME DEFAULT NULL COMMENT '发布时间，空表示草稿',
  `SORT` INT NOT NULL DEFAULT 99999 COMMENT '排序字段',
  `VERSION` INT NOT NULL DEFAULT 1 COMMENT '乐观锁',
  `CREATE_USER` BIGINT NOT NULL COMMENT '创建用户',
  `CREATE_TIME` DATETIME(3) NOT NULL COMMENT '创建时间',
  `UPDATE_USER` BIGINT DEFAULT NULL COMMENT '更新用户',
  `UPDATE_TIME` DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`ID`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='修订版本表';

CREATE UNIQUE INDEX `uk_version_name` ON `version` (`VERSION_NAME`);
CREATE INDEX `idx_version_published_time_id` ON `version` (`PUBLISHED_TIME`, `ID`);

CREATE TABLE `i18n_message` (
  `id` INT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '自增主键',
  `code` VARCHAR(255) NOT NULL COMMENT '消息代码，建议带前缀标识类别',
  `locale` VARCHAR(20) NOT NULL COMMENT '语言标识，如 zh-CN、en-US',
  `message` VARCHAR(500) NOT NULL COMMENT '国际化文本内容',
  `type` VARCHAR(100) NOT NULL COMMENT '消息类型',
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_code_locale` (`code`, `locale`)
) ENGINE=InnoDB COMMENT='国际化消息表';

CREATE TABLE IF NOT EXISTS resource_state (
 FILE_ID BIGINT UNSIGNED NOT NULL COMMENT '逻辑文件ID',
 TRASH_TIME DATETIME DEFAULT NULL COMMENT '回收时间',
 CHECKED DATETIME DEFAULT NULL COMMENT '存储检查时间',
 HEALTH VARCHAR(20) DEFAULT NULL COMMENT '读取检查结果',
 PRIMARY KEY (FILE_ID), KEY idx_trash (TRASH_TIME)
) ENGINE=InnoDB COMMENT='资源检查与回收状态表';

CREATE TABLE IF NOT EXISTS log_incident (
  INTERFACE_CODE VARCHAR(100) NOT NULL COMMENT '接口编码',
  ERROR_KEY VARCHAR(128) NOT NULL COMMENT '错误码，未提供时为空',
  LAST_ID BIGINT UNSIGNED NOT NULL COMMENT '处理时最新日志',
  STATE VARCHAR(16) NOT NULL COMMENT '处理状态',
  NOTE VARCHAR(300) NOT NULL COMMENT '备注',
  EDITOR VARCHAR(64) NOT NULL COMMENT '处理人',
  UPDATED DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '处理时间',
  PRIMARY KEY (INTERFACE_CODE,ERROR_KEY)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='异常处理状态';

CREATE TABLE IF NOT EXISTS log_change (
  ID BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '变更编号',
  TRACE_ID VARCHAR(100) COMMENT '请求流水号',
  MODULE VARCHAR(32) NOT NULL COMMENT '配置模块',
  EDITOR VARCHAR(64) NOT NULL COMMENT '操作人',
  ACTION_NAME VARCHAR(32) NOT NULL DEFAULT '配置变更' COMMENT '操作名称',
  BUSINESS_ID BIGINT UNSIGNED DEFAULT NULL COMMENT '业务对象编号',
  FIELD_NAME VARCHAR(64) NOT NULL COMMENT '变更字段',
  BEFORE_VALUE VARCHAR(128) COMMENT '原值',
  AFTER_VALUE VARCHAR(128) COMMENT '新值',
  CREATED DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '变更时间',
  PRIMARY KEY (ID), KEY idx_change_trace (TRACE_ID), KEY idx_change_module (MODULE, ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='业务变更审计';

CREATE TABLE IF NOT EXISTS log_alert_event (
    ID BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '流水号',
    EVENT_KEY CHAR(36) NOT NULL COMMENT '告警事件标识',
    TITLE VARCHAR(64) NOT NULL COMMENT '事件类型',
    DETAIL VARCHAR(512) NOT NULL COMMENT '事件摘要',
    STATION VARCHAR(32) NOT NULL COMMENT '站内通知提交状态',
    MAIL VARCHAR(32) NOT NULL COMMENT '邮件提交状态',
    CREATE_TIME DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发生时间',
    PRIMARY KEY (ID),
    UNIQUE KEY uk_alert_event (EVENT_KEY),
    KEY idx_alert_time (CREATE_TIME, ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='日志告警与恢复历史';

CREATE TABLE IF NOT EXISTS log_history (
 SOURCE_TABLE VARCHAR(24) NOT NULL COMMENT '来源表',
 SOURCE_ID BIGINT UNSIGNED NOT NULL COMMENT '原始主键',
 SOURCE_DAY DATE NOT NULL COMMENT '原始日期',
 EVENT_TIME DATETIME(3) NOT NULL COMMENT '发生时间',
 TRACE_ID VARCHAR(100) COMMENT '请求流水号',
 PAYLOAD LONGTEXT NOT NULL COMMENT '原始行 JSON',
 ARCHIVED_AT DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '归档时间',
 PRIMARY KEY(SOURCE_TABLE,SOURCE_ID,SOURCE_DAY),
 KEY idx_history_time(EVENT_TIME,SOURCE_ID), KEY idx_history_trace(TRACE_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='离线日志历史，常规列表不查询';

CREATE TABLE IF NOT EXISTS log_statistics_minute (
 BUCKET DATETIME NOT NULL, CODE VARCHAR(128) NOT NULL, TITLE VARCHAR(255), CALLS BIGINT NOT NULL,
 ERRORS BIGINT NOT NULL, OPERATIONS BIGINT NOT NULL, TOTAL_MS BIGINT NOT NULL, SLOW_COUNT BIGINT NOT NULL,
 PRIMARY KEY(BUCKET,CODE)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='采样前分钟汇总';

CREATE TABLE IF NOT EXISTS log_sql_sample (
 ID BIGINT UNSIGNED AUTO_INCREMENT PRIMARY KEY, TRACE_ID VARCHAR(100), MAPPER_ID VARCHAR(512),
 TEMPLATE TEXT, COST_MS BIGINT, SUCCESS TINYINT, EVENT_TIME DATETIME(3), KEY idx_sql_time(EVENT_TIME), KEY idx_sql_trace(TRACE_ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='慢 SQL 和执行异常';

CREATE TABLE IF NOT EXISTS log_node_sample (
    NODE_ID VARCHAR(128) NOT NULL COMMENT '节点名',
    BUCKET DATETIME NOT NULL COMMENT '采集时间',
    WRITTEN BIGINT NOT NULL COMMENT '本周期初次写入成功量',
    FAILURES BIGINT NOT NULL COMMENT '本周期初次写入失败量',
    DROPPED BIGINT NOT NULL COMMENT '本周期丢弃量',
    PRIMARY KEY (BUCKET,NODE_ID),
    KEY idx_node_bucket(NODE_ID,BUCKET)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='日志写入节点分钟趋势';

CREATE TABLE IF NOT EXISTS log_node (
 NODE_ID VARCHAR(128) PRIMARY KEY, HEARTBEAT DATETIME NOT NULL, METRICS JSON NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='日志节点健康快照';

CREATE TABLE IF NOT EXISTS log_alarm_state (
 RULE_KEY VARCHAR(200) PRIMARY KEY, LAST_SENT DATETIME NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='按规则及对象隔离告警冷却期';

CREATE TABLE IF NOT EXISTS log_archive_manifest (
 FILE_NAME VARCHAR(160) PRIMARY KEY, DIGEST_HEX CHAR(64) NOT NULL, NODE_ID VARCHAR(128) NOT NULL,
 REMOTE_STATE VARCHAR(20) NOT NULL DEFAULT 'LOCAL', CREATED_AT DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='归档文件校验与私有对象备份状态';

CREATE TABLE IF NOT EXISTS log_request_stage (
 TRACE_ID VARCHAR(100) PRIMARY KEY, RECEIVED BIGINT, AUTHENTICATED BIGINT, AUTHORIZED BIGINT, HANDLED BIGINT,
 SQL_COUNT INT, SQL_MS BIGINT, REPEATED INT, KEY idx_handled(HANDLED)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='已采集请求的阶段时间与语句统计';

CREATE TABLE `log` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '日志编号',
  `TRACE_ID` VARCHAR(100) DEFAULT NULL COMMENT 'TraceId',
  `LOG_TYPE` TINYINT(1) NOT NULL COMMENT '日志类型',
  `OPERATE_USER` VARCHAR(50) NOT NULL COMMENT '操作用户',
  `EVENT_TIME` DATETIME(3) NOT NULL COMMENT '事件发生时间（精确到毫秒）',
  `DESCRIPTION` VARCHAR(50) NOT NULL COMMENT '操作描述',
  `REQUEST_PARAM` TEXT DEFAULT NULL COMMENT '操作参数',
  `REQUEST_RESULT` TEXT DEFAULT NULL COMMENT '返回结果',
  `INTERFACE_CODE` VARCHAR(100) NOT NULL COMMENT '接口编码',
  `REQUEST_IP` VARCHAR(50) DEFAULT NULL COMMENT '请求IP',
  `REQUEST_URI` VARCHAR(200) DEFAULT NULL COMMENT '请求URI',
  `REQUEST_METHOD` VARCHAR(50) DEFAULT NULL COMMENT '请求Method',
  `ADDRESS` VARCHAR(200) DEFAULT NULL COMMENT '请求地址',
  `BROWSER` VARCHAR(255) COMMENT '浏览器',
  `BROWSER_VERSION` VARCHAR(255) COMMENT '浏览器版本',
  `PLATFORM` VARCHAR(255) COMMENT '平台',
  `USER_AGENT` VARCHAR(512) DEFAULT NULL COMMENT '用户代理',
  `COST_TIME` INT(11) DEFAULT NULL COMMENT '请求耗时',
  `EXEC_RESULT` TINYINT(1) NOT NULL COMMENT '执行结果：0-失败；1-成功',
  `EXEC_MESSAGE` TEXT DEFAULT NULL COMMENT '执行信息',
  `ERROR_CODE` VARCHAR(100) DEFAULT NULL COMMENT '错误码',
  `EXCEPTION_DETAIL` TEXT DEFAULT NULL COMMENT '异常信息',
  `CREATE_DATE` DATE NOT NULL DEFAULT (CURRENT_DATE) COMMENT '创建日期（按天统计）',
  PRIMARY KEY (`ID`, `CREATE_DATE`) USING BTREE,
  -- 核心组合索引，优化统计查询
  INDEX IDX_LOG_INTERFACE_DATE (`INTERFACE_CODE`, `CREATE_DATE`),
  INDEX IDX_LOG_INTERFACE_EVENT_TIME (`INTERFACE_CODE`, `EVENT_TIME`),
  INDEX IDX_LOG_INTERFACE_EXEC_RESULT (`INTERFACE_CODE`, `EXEC_RESULT`),
  -- 可选单列索引
  INDEX IDX_LOG_TYPE_TIME (LOG_TYPE, EVENT_TIME, ID),
  INDEX IDX_LOG_TRACE (TRACE_ID, LOG_TYPE),
  INDEX LOG_TYPE_INDEX (`LOG_TYPE`),
  INDEX LOG_OPERATE_USER_INDEX (`OPERATE_USER`)
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC COMMENT='高性能优化日志表（支持接口统计与QPS分析）'
PARTITION BY RANGE (TO_DAYS(CREATE_DATE)) (
  PARTITION p202511 VALUES LESS THAN (TO_DAYS('2025-12-01')),
  PARTITION p202512 VALUES LESS THAN (TO_DAYS('2026-01-01')),
  PARTITION p202601 VALUES LESS THAN (TO_DAYS('2026-02-01')),
  PARTITION p202602 VALUES LESS THAN (TO_DAYS('2026-03-01')),
  PARTITION p202603 VALUES LESS THAN (TO_DAYS('2026-04-01')),
  PARTITION p202604 VALUES LESS THAN (TO_DAYS('2026-05-01')),
  PARTITION p202605 VALUES LESS THAN (TO_DAYS('2026-06-01')),
  PARTITION p202606 VALUES LESS THAN (TO_DAYS('2026-07-01')),
  PARTITION p202607 VALUES LESS THAN (TO_DAYS('2026-08-01')),
  PARTITION p202608 VALUES LESS THAN (TO_DAYS('2026-09-01')),
  PARTITION p202609 VALUES LESS THAN (TO_DAYS('2026-10-01')),
  PARTITION p202610 VALUES LESS THAN (TO_DAYS('2026-11-01')),
  PARTITION p202611 VALUES LESS THAN (TO_DAYS('2026-12-01')),
  PARTITION p202612 VALUES LESS THAN (TO_DAYS('2027-01-01')),
  -- 每月一个分区
  PARTITION `default` VALUES LESS THAN MAXVALUE
);

CREATE TABLE `file_storage` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '物理文件ID',
  `FILENAME` VARCHAR(250) NOT NULL COMMENT '系统生成文件名（只有第一次上传才会生成）',
  `FILE_MD5` CHAR(32) NOT NULL COMMENT '文件MD5（唯一）',
  `FILE_SIZE` BIGINT NOT NULL COMMENT '文件大小',
  `FILE_ABSOLUTE_PATH` VARCHAR(500) NOT NULL COMMENT '存储绝对路径',
  `FILE_RELATIVE_PATH` VARCHAR(500) NOT NULL COMMENT '存储相对路径',
  `FILE_ACCESS_URL` VARCHAR(1000) NOT NULL COMMENT '访问地址',
  `FILE_TYPE` VARCHAR(50) NOT NULL COMMENT '文件类型',
  `UPLOAD_TYPE` TINYINT NOT NULL COMMENT '上传类型',
  `UPLOAD_USER` BIGINT NOT NULL COMMENT '上传用户',
  `UPLOAD_TIME` DATETIME NOT NULL COMMENT '上传时间',
  PRIMARY KEY (`ID`),
  KEY `IDX_FS_UPLOAD_TYPE` (`UPLOAD_TYPE`),
  UNIQUE KEY `UK_IDX_FS_FILE_MD5` (`FILE_MD5`, `UPLOAD_TYPE`)
) ENGINE=InnoDB COMMENT='物理文件存储表';

CREATE TABLE `file` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '逻辑文件ID',
  `STORAGE_ID` BIGINT UNSIGNED NOT NULL COMMENT '物理文件ID',
  `ORIGINAL_FILENAME` VARCHAR(250) NOT NULL COMMENT '原始文件名',
  `CREATE_USER` BIGINT NOT NULL COMMENT '创建用户',
  `CREATE_TIME` DATETIME(3) NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`ID`),
  KEY `IDX_STORAGE_ID` (`STORAGE_ID`)
) ENGINE=InnoDB COMMENT='逻辑文件表';

CREATE TABLE `file_relation` (
  `FILE_ID` BIGINT UNSIGNED NOT NULL COMMENT '逻辑文件ID',
  `BUSINESS_ID` BIGINT NOT NULL COMMENT '业务ID',
  `BUSINESS_TYPE` TINYINT NOT NULL COMMENT '业务类型',
  `BUSINESS_VERSION_ID` BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '业务版本ID，0表示当前工作副本或无版本业务',
  UNIQUE KEY uk_file_relation (`FILE_ID`, `BUSINESS_ID`, `BUSINESS_TYPE`, `BUSINESS_VERSION_ID`),
  KEY idx_file_relation_owner (`BUSINESS_ID`, `BUSINESS_TYPE`, `BUSINESS_VERSION_ID`),
  KEY idx_file_relation_version (`BUSINESS_VERSION_ID`)
) ENGINE=InnoDB COMMENT='文件业务关联表';

CREATE TABLE `page` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '页面编号',
  `PAGE_NAME` VARCHAR(50) NOT NULL COMMENT '页面名称',
  `PAGE_LABEL` VARCHAR(50) NOT NULL COMMENT '页面标识',
  `DISPLAY_MODE` VARCHAR(50) NOT NULL COMMENT '页面展示模式',
  `BANNER_HEIGHT` SMALLINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '横幅高度（像素），0为自动',
  `PAGE_SORT` INT NOT NULL DEFAULT 99999 COMMENT '页面排序',
  `VERSION` INT(11) NOT NULL DEFAULT 1 COMMENT '乐观锁',
  `CREATE_USER` BIGINT NOT NULL COMMENT '创建用户',
  `CREATE_TIME` DATETIME(3) NOT NULL COMMENT '创建时间',
  `UPDATE_USER` BIGINT DEFAULT NULL COMMENT '更新用户',
  `UPDATE_TIME` DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`ID`) USING BTREE
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC COMMENT='页面表';

CREATE UNIQUE INDEX uk_page_label ON page(`PAGE_LABEL`);

CREATE TABLE `theme` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '主题编号',
  `THEME_NAME` VARCHAR(100) NOT NULL COMMENT '主题名称',
  `THEME_TYPE` VARCHAR(50) NOT NULL COMMENT '主题类型：PC，MOBILE',
  `OWNER_TYPE` VARCHAR(50) NOT NULL COMMENT '主题归属：SYSTEM-系统主题，USER-用户主题',
  `OWNER_ID` BIGINT DEFAULT NULL COMMENT '所属用户',
  `IS_DEFAULT` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否系统默认主题',
  `IS_ACTIVE` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否当前激活主题',
  `PREVIEW_COVER` VARCHAR(500) DEFAULT NULL COMMENT '主题预览图',
  `THEME_COLOR` CHAR(7) DEFAULT NULL COMMENT '主题色 #RRGGBB',
  `MASK_OPACITY` TINYINT UNSIGNED NOT NULL DEFAULT 35 COMMENT '遮罩不透明度百分比',
  `DESCRIPTION` VARCHAR(200) DEFAULT NULL COMMENT '主题描述',
  `VERSION` INT(11) NOT NULL DEFAULT 1 COMMENT '乐观锁',
  `CREATE_USER` BIGINT NOT NULL COMMENT '创建用户',
  `CREATE_TIME` DATETIME(3) NOT NULL COMMENT '创建时间',
  `UPDATE_USER` BIGINT DEFAULT NULL COMMENT '更新用户',
  `UPDATE_TIME` DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`ID`) USING BTREE
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC COMMENT='主题表';

CREATE INDEX idx_theme_owner ON theme(`OWNER_TYPE`, `OWNER_ID`);

CREATE INDEX idx_theme_default ON theme(`THEME_TYPE`, `IS_DEFAULT`);

CREATE UNIQUE INDEX uk_theme_name_owner ON theme(`OWNER_ID`, `THEME_TYPE`, `THEME_NAME`);

CREATE TABLE `theme_page` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '主题页面编号',
  `THEME_ID` BIGINT NOT NULL COMMENT '主题编号',
  `PAGE_ID` BIGINT NOT NULL COMMENT '页面编号',
  `PAGE_COVER` VARCHAR(500) NOT NULL COMMENT '页面预览图',
  `VERSION` INT(11) NOT NULL DEFAULT 1 COMMENT '乐观锁',
  `CREATE_USER` BIGINT NOT NULL COMMENT '创建用户',
  `CREATE_TIME` DATETIME(3) NOT NULL COMMENT '创建时间',
  `UPDATE_USER` BIGINT DEFAULT NULL COMMENT '更新用户',
  `UPDATE_TIME` DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`ID`) USING BTREE
) ENGINE=InnoDB ROW_FORMAT=DYNAMIC COMMENT='主题页面配置表';

CREATE INDEX idx_theme_page ON theme_page(`THEME_ID`, `PAGE_ID`);

CREATE TABLE website_config (
  ID BIGINT NOT NULL COMMENT '主键',
  -- 网站基础
  WEBSITE_NAME VARCHAR(100) DEFAULT NULL COMMENT '网站名称',
  WEBSITE_TITLE VARCHAR(100) DEFAULT NULL COMMENT '网站标题',
  WEBSITE_INTRO VARCHAR(500) DEFAULT NULL COMMENT '网站简介',
  WEBSITE_LOGO VARCHAR(500) DEFAULT NULL COMMENT '网站LOGO',
  WEBSITE_FAVICON VARCHAR(500) DEFAULT NULL COMMENT '网站ICON',
  WEBSITE_COVER VARCHAR(500) DEFAULT NULL COMMENT '网站封面',
  WEBSITE_CREATE_TIME DATE DEFAULT NULL COMMENT '建站日期',
  WEBSITE_AUTHOR_ID VARCHAR(100) DEFAULT NULL COMMENT '站长id',
  WEBSITE_AUTHOR_NAME VARCHAR(100) DEFAULT NULL COMMENT '站长名称',
  WEBSITE_AUTHOR_AVATAR VARCHAR(500) DEFAULT NULL COMMENT '站长头像',
  -- 首页通告
  WEBSITE_NOTICE VARCHAR(1000) DEFAULT NULL COMMENT '首页通告',
  -- SEO
  WEBSITE_KEYWORDS VARCHAR(500) DEFAULT NULL COMMENT '网站关键词',
  WEBSITE_DESCRIPTION VARCHAR(1000) DEFAULT NULL COMMENT '网站描述',
  -- 页脚配置
  FOOTER_SIGNATURE VARCHAR(124) DEFAULT NULL COMMENT '页脚签名',
  FOOTER_NAVBAR_SWITCH TINYINT(1) DEFAULT 1 COMMENT '是否显示页脚导航栏',
  FOOTER_BACKGROUND VARCHAR(500) DEFAULT NULL COMMENT '页脚背景图',
  -- 页面样式
  FONT_URL VARCHAR(500) DEFAULT NULL COMMENT '网站字体地址',
  -- 友链配置
  FRIEND_LINK_APPLY_SWITCH TINYINT(1) DEFAULT 1 COMMENT '友链申请开关',
  FRIEND_LINK_CHECK_FAILED_COUNT INT DEFAULT 3 COMMENT '友链健康检测失败阙值',
  -- 评论配置
  COMMENT_GUEST_SWITCH TINYINT(1) DEFAULT 0 COMMENT '访客评论开关',
  -- 弹幕配置
  BARRAGE_MESSAGE_LOAD_SIZE INT DEFAULT 200 COMMENT '弹幕加载量',
  -- 内容管理配置
  DEFAULT_ARTICLE_COVER VARCHAR(1000) DEFAULT NULL COMMENT '默认文章封面',
  -- 安全配置
  HTTPS_SWITCH TINYINT(1) DEFAULT 0 COMMENT 'HTTPS 升级开关',
  -- 网站备案信息
  WEBSITE_ICP_NO VARCHAR(100) DEFAULT NULL COMMENT 'ICP备案号',
  WEBSITE_POLICE_NO VARCHAR(100) DEFAULT NULL COMMENT '公安备案号',
  -- 第三方服务
  STATISTICS_CODE TEXT DEFAULT NULL COMMENT '网站统计代码',
  -- 系统参数
  VERSION INT NOT NULL DEFAULT 1 COMMENT '乐观锁',
  CREATE_TIME DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  UPDATE_TIME DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (ID)
);

CREATE TABLE website_link_config (
  ID BIGINT NOT NULL,
  VERSION INT NOT NULL DEFAULT 1 COMMENT '乐观锁',
  LINK_NAME VARCHAR(50) NOT NULL COMMENT '链接名称',
  LINK_TYPE VARCHAR(30) NOT NULL COMMENT '链接类型',
  LINK_URL VARCHAR(1000) DEFAULT NULL COMMENT '链接地址',
  LINK_ICON VARCHAR(100) DEFAULT NULL COMMENT '图标',
  SORT INT DEFAULT 99999 COMMENT '排序',
  ENABLED TINYINT DEFAULT 1 COMMENT '是否启用',
  CREATE_TIME DATETIME DEFAULT CURRENT_TIMESTAMP,
  UPDATE_TIME DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (ID)
);

CREATE UNIQUE INDEX uk_website_link_config ON website_link_config(`LINK_TYPE`);

CREATE TABLE admin_config(
  ID BIGINT NOT NULL COMMENT '主键'
  -- 上传文件白名单配置
  -- INTERFACE_METRICS_FILTER_LOCAL
);

CREATE TABLE `visitor` (
  `VISITOR_ID` VARCHAR(64) NOT NULL COMMENT '访客唯一标识',
  `USER_ID` BIGINT DEFAULT NULL COMMENT '登录用户ID',
  `IP` VARCHAR(64) DEFAULT NULL COMMENT '访问IP',
  `COUNTRY` VARCHAR(128) DEFAULT NULL COMMENT 'IP归属地-国家',
  `PROVINCE` VARCHAR(128) DEFAULT NULL COMMENT 'IP归属地-省份',
  `CITY` VARCHAR(128) DEFAULT NULL COMMENT 'IP归属地-城市',
  `DISTRICT` VARCHAR(128) DEFAULT NULL COMMENT 'IP归属地-区县',
  `ISP` VARCHAR(128) DEFAULT NULL COMMENT 'IP归属地-运营商',
  `USER_AGENT` VARCHAR(512) DEFAULT NULL COMMENT '用户代理',
  `BROWSER` VARCHAR(128) DEFAULT NULL COMMENT '浏览器名称',
  `BROWSER_VERSION` VARCHAR(128) DEFAULT NULL COMMENT '浏览器版本',
  `OS` VARCHAR(128) DEFAULT NULL COMMENT '操作系统',
  `DEVICE_TYPE` VARCHAR(128) DEFAULT NULL COMMENT '设备类型',
  `FIRST_VISIT_TIME` DATETIME NOT NULL COMMENT '首次访问时间',
  `LAST_VISIT_DATE` DATE NOT NULL COMMENT '最后访问日期',
  `CREATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `UPDATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`VISITOR_ID`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='访客表';

CREATE TABLE `visitor_profile` (
  `VISITOR_ID` VARCHAR(64) NOT NULL COMMENT '访客唯一标识',
  `NICKNAME` VARCHAR(50) NOT NULL COMMENT '访客昵称',
  `AVATAR` VARCHAR(512) NOT NULL COMMENT '访客头像',
  PRIMARY KEY (`VISITOR_ID`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='访客展示信息表';

CREATE TABLE `visitor_log` (
  `ID` BIGINT UNSIGNED NOT NULL,
  `VISITOR_ID` VARCHAR(64) NOT NULL COMMENT '访客唯一标识',
  `USER_ID` BIGINT DEFAULT NULL COMMENT '登录用户ID',
  `PATH` VARCHAR(512) NOT NULL COMMENT '访问路径',
  `TITLE` VARCHAR(256) DEFAULT NULL COMMENT '页面标题',
  `REFERER` VARCHAR(512) DEFAULT NULL COMMENT '来源',
  `TYPE` VARCHAR(32) DEFAULT NULL COMMENT '访问类型',
  `IP` VARCHAR(64) DEFAULT NULL COMMENT '访问IP',
  `COUNTRY` VARCHAR(128) DEFAULT NULL COMMENT 'IP归属地-国家',
  `PROVINCE` VARCHAR(128) DEFAULT NULL COMMENT 'IP归属地-省份',
  `CITY` VARCHAR(128) DEFAULT NULL COMMENT 'IP归属地-城市',
  `DISTRICT` VARCHAR(128) DEFAULT NULL COMMENT 'IP归属地-区县',
  `ISP` VARCHAR(128) DEFAULT NULL COMMENT 'IP归属地-运营商',
  `USER_AGENT` VARCHAR(512) DEFAULT NULL COMMENT '用户代理',
  `BROWSER` VARCHAR(128) DEFAULT NULL COMMENT '浏览器名称',
  `BROWSER_VERSION` VARCHAR(128) DEFAULT NULL COMMENT '浏览器版本',
  `OS` VARCHAR(128) DEFAULT NULL COMMENT '操作系统',
  `DEVICE_TYPE` VARCHAR(128) DEFAULT NULL COMMENT '设备类型',
  `VISIT_TIME` DATETIME NOT NULL COMMENT '访问时间',
  `CREATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`ID`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='访客日志表';

CREATE INDEX idx_visitor_log_path ON visitor_log(`PATH`);

CREATE INDEX idx_visitor_log_type ON visitor_log(`TYPE`);

CREATE INDEX idx_visitor_log_visitor ON visitor_log(`VISITOR_ID`);

CREATE INDEX idx_visitor_log_visit_time ON visitor_log(`VISIT_TIME`);

CREATE TABLE `audit_record` (
  `ID` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  `UID` VARCHAR(64) DEFAULT NULL COMMENT '用户ID',
  `OID` VARCHAR(64) DEFAULT NULL COMMENT '业务对象ID',
  `SCENE` VARCHAR(32) NOT NULL COMMENT '审核场景 COMMENT/MESSAGE/...',
  `ORIGINAL_CONTENT` TEXT COMMENT '原始内容',
  `FINAL_CONTENT` TEXT COMMENT '最终内容',
  `DECISION` VARCHAR(16) NOT NULL COMMENT '审核结果',
  `HIT_WORDS` JSON COMMENT '命中关键词',
  `REASON` VARCHAR(1024) COMMENT '审核原因',
  `TRACES` JSON COMMENT '处理器执行轨迹',
  `COST_MS` BIGINT DEFAULT 0 COMMENT '总耗时(ms)',
  `CREATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`ID`),
  KEY `idx_audit_record_uid` (`UID`),
  KEY `idx_audit_record_oid` (`OID`),
  KEY `idx_audit_record_scene` (`SCENE`),
  KEY `idx_audit_record_decision` (`DECISION`),
  KEY `idx_audit_record_create_time` (`CREATE_TIME`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='内容审核记录表';

CREATE TABLE `sensitive_word` (
  `ID` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
  VERSION INT NOT NULL DEFAULT 1 COMMENT '乐观锁',
  `WORD` VARCHAR(255) NOT NULL COMMENT '敏感词',
  `TYPE` VARCHAR(50) DEFAULT 'DEFAULT' COMMENT '词类型',
  `LEVEL` TINYINT DEFAULT 1 COMMENT '风险等级：1-低 2-中 3-高',
  `STATUS` TINYINT DEFAULT 1 COMMENT '状态：1启用 0禁用',
  `REMARK` VARCHAR(200) DEFAULT NULL COMMENT '备注',
  `CREATE_USER` BIGINT NOT NULL COMMENT '创建用户',
  `CREATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `UPDATE_USER` BIGINT DEFAULT NULL COMMENT '更新用户',
  `UPDATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`ID`),
  UNIQUE KEY `uk_sensitive_word` (`WORD`),
  KEY `idx_sensitive_word_status` (`STATUS`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='敏感词库表';

CREATE TABLE `barrage_message` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '主键ID',
  `CONTENT` VARCHAR(200) NOT NULL COMMENT '弹幕内容',
  `USER_ID` BIGINT NULL COMMENT '用户ID',
  `VISITOR_ID` VARCHAR(64) NULL COMMENT '游客ID',
  `NICKNAME` VARCHAR(64) NULL COMMENT '昵称（游客/登录用户）',
  `AVATAR` VARCHAR(255) NULL COMMENT '头像',
  `IP` VARCHAR(64) NOT NULL COMMENT '用户IP',
  `IP_REGION` VARCHAR(128) NULL COMMENT '用户来源',
  `USER_AGENT` VARCHAR(512) NULL COMMENT '浏览器信息',
  `AUDIT_STATUS` TINYINT NOT NULL DEFAULT 0 COMMENT '审核状态：0待审 1通过 2拒绝',
  `AUDIT_REASON` VARCHAR(1000) NULL COMMENT '审核拒绝原因',
  `AUDIT_USER_ID` BIGINT NULL COMMENT '审核用户ID',
  `AUDIT_TIME` DATETIME NULL COMMENT '审核时间',
  `DEVICE_ID` VARCHAR(128) NULL COMMENT '设备标识（可选）',
  `COLOR` VARCHAR(16) NULL COMMENT '字体颜色',
  `CREATE_TIME` DATETIME NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`ID`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='弹幕';

CREATE TABLE `barrage_message_like` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '主键ID',
  `BARRAGE_MESSAGE_ID` BIGINT NOT NULL COMMENT '弹幕ID',
  `USER_ID` BIGINT NULL COMMENT '用户ID',
  `VISITOR_ID` VARCHAR(64) DEFAULT NULL COMMENT '游客唯一标识',
  `IP` VARCHAR(50) NULL COMMENT '访问IP',
  `USER_AGENT` VARCHAR(512) DEFAULT NULL COMMENT 'UA',
  `CREATE_TIME` DATETIME NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`ID`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='弹幕点赞记录';

CREATE UNIQUE INDEX uk_barrage_message_like_user ON barrage_message_like(`BARRAGE_MESSAGE_ID`, `USER_ID`);

CREATE UNIQUE INDEX uk_barrage_message_like_visitor ON barrage_message_like(`BARRAGE_MESSAGE_ID`, `VISITOR_ID`);

CREATE TABLE `comment` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '主键',
  `PARENT_ID` BIGINT NOT NULL DEFAULT 0 COMMENT '所属一级评论ID（0=一级评论）',
  `TYPE` TINYINT NOT NULL COMMENT '评论类型',
  `OBJECT_ID` VARCHAR(100) NOT NULL COMMENT '评论对象ID',
  `REPLY_COMMENT_ID` BIGINT DEFAULT NULL COMMENT '回复评论ID',
  `USER_ID` BIGINT DEFAULT NULL COMMENT '用户ID',
  `REPLY_USER_ID` BIGINT DEFAULT NULL COMMENT '回复用户ID',
  `VISITOR_ID` VARCHAR(64) DEFAULT NULL COMMENT '访客ID',
  `REPLY_VISITOR_ID` VARCHAR(64) DEFAULT NULL COMMENT '回复访客ID',
  `CONTENT` TEXT NOT NULL COMMENT '评论内容',
  `ORIGIN_CONTENT` TEXT NOT NULL COMMENT '评论原始内容',
  `LIKE_COUNT` INT NOT NULL DEFAULT 0 COMMENT '点赞数',
  `REPLY_COUNT` INT NOT NULL DEFAULT 0 COMMENT '回复数',
  `IP_ADDRESS` VARCHAR(45) DEFAULT NULL COMMENT '评论用户IP',
  `IP_SOURCE` VARCHAR(200) DEFAULT NULL COMMENT '评论用户来源',
  `USER_AGENT` VARCHAR(512) DEFAULT NULL COMMENT '用户代理',
  `STATUS` TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0待审核 1正常 2拒绝 3删除 4待复核）',
  `AUDIT_USER` BIGINT DEFAULT NULL COMMENT '审核用户',
  `AUDIT_TIME` DATETIME DEFAULT NULL COMMENT '审核时间',
  `AUDIT_REASON` VARCHAR(500) DEFAULT NULL COMMENT '审核原因',
  `CREATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `UPDATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`ID`),
  KEY `idx_comment_select1` (`TYPE`, `OBJECT_ID`, `PARENT_ID`, `STATUS`, `CREATE_TIME` DESC),
  KEY `idx_comment_select2` (`PARENT_ID`, `STATUS`, `CREATE_TIME` DESC),
  KEY `idx_comment_user_id` (`USER_ID`),
  KEY `idx_comment_visitor_id` (`VISITOR_ID`),
  KEY `idx_comment_reply_user_id` (`REPLY_USER_ID`),
  KEY `idx_comment_reply_visitor_id` (`REPLY_VISITOR_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

CREATE TABLE `comment_like` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '主键',
  `USER_ID` BIGINT DEFAULT NULL COMMENT '用户ID',
  `VISITOR_ID` VARCHAR(64) DEFAULT NULL COMMENT '访客ID',
  `COMMENT_ID` BIGINT NOT NULL COMMENT '评论ID',
  `IP_ADDRESS` VARCHAR(45) DEFAULT NULL COMMENT '点赞IP',
  `IP_SOURCE` VARCHAR(100) DEFAULT NULL COMMENT '点赞IP来源',
  `CREATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  PRIMARY KEY (`ID`),
  UNIQUE KEY `uk_comment_like_user_comment` (`USER_ID`, `COMMENT_ID`),
  UNIQUE KEY `uk_comment_like_visitor_comment` (`VISITOR_ID`, `COMMENT_ID`),
  KEY `idx_comment_like_comment_id` (`COMMENT_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论点赞表';

CREATE TABLE `comment_emoji` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '主键',
  `NAME` VARCHAR(50) NOT NULL COMMENT '表情名称',
  `CODE` VARCHAR(50) NOT NULL COMMENT '表情编码 [名称]',
  `URL` VARCHAR(1000) NOT NULL COMMENT '表情图片路径',
  `SORT` INT NOT NULL DEFAULT 99999 COMMENT '排序',
  PRIMARY KEY (`ID`),
  UNIQUE KEY `uk_comment_emoji_name` (`NAME`),
  UNIQUE KEY `uk_comment_emoji_code` (`CODE`),
  KEY `idx_comment_emoji_sort` (`SORT`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表情表';

CREATE TABLE `friend_link` (
  `ID` BIGINT UNSIGNED NOT NULL,
  `NAME` VARCHAR(100) NOT NULL COMMENT '网站名称',
  `URL` VARCHAR(500) NOT NULL COMMENT '网站地址',
  `LOGO` VARCHAR(500) DEFAULT NULL COMMENT '网站Logo',
  `DESCRIPTION` VARCHAR(255) DEFAULT NULL COMMENT '网站描述',
  `LINK_TYPE` TINYINT NOT NULL COMMENT '友链类型',
  `EMAIL` VARCHAR(100) DEFAULT NULL COMMENT '申请人邮箱',
  `CONTACT` VARCHAR(100) DEFAULT NULL COMMENT '联系方式',
  `STATUS` TINYINT(1) DEFAULT 0 COMMENT '审批状态：0待审核 1通过 2拒绝',
  `IS_VISIBLE` TINYINT(1) DEFAULT 1 COMMENT '是否展示',
  `ALLOW_FOLLOW` TINYINT(1) DEFAULT 0 COMMENT '是否允许传递SEO权重',
  `CHECK_ENABLED` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否开启健康检测',
  `SORT` INT DEFAULT 0 COMMENT '排序值（越大越靠前）',
  `VERSION` INT(11) NOT NULL DEFAULT 1 COMMENT '乐观锁',
  `CREATE_USER` BIGINT NOT NULL COMMENT '创建用户',
  `CREATE_TIME` DATETIME(3) NOT NULL COMMENT '创建时间',
  `UPDATE_USER` BIGINT DEFAULT NULL COMMENT '更新用户',
  `UPDATE_TIME` DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`ID`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='友链表';

CREATE UNIQUE INDEX uk_friend_link_url ON friend_link (`URL`);

CREATE INDEX idx_friend_link_query ON friend_link (`STATUS`, `IS_VISIBLE`);

CREATE INDEX idx_friend_link_order ON friend_link (`SORT` DESC, `CREATE_TIME` DESC);

CREATE TABLE `friend_link_stat` (
  `LINK_ID` BIGINT NOT NULL COMMENT '友链ID',
  `CLICK_COUNT` BIGINT DEFAULT 0 COMMENT '总点击数',
  `DAY_CLICK` INT DEFAULT 0 COMMENT '今日点击',
  `WEEK_CLICK` INT DEFAULT 0 COMMENT '本周点击',
  `MONTH_CLICK` INT DEFAULT 0 COMMENT '本月点击',
  `LAST_CLICK_TIME` DATETIME DEFAULT NULL,
  PRIMARY KEY (`LINK_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='友链统计表';

CREATE TABLE `friend_link_click_log` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '主键ID',
  `LINK_ID` BIGINT NOT NULL COMMENT '友链ID',
  `VISITOR_ID` VARCHAR(64) DEFAULT NULL COMMENT '访客ID',
  `IP` VARCHAR(50) COMMENT '访问IP',
  `CREATE_TIME` DATETIME NOT NULL COMMENT '访问时间',
  PRIMARY KEY (`ID`),
  KEY `idx_friend_link_click_log` (`LINK_ID`, `CREATE_TIME`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='友链访问记录表';

CREATE TABLE `friend_link_health` (
  `LINK_ID` BIGINT NOT NULL COMMENT '友链ID',
  `STATUS` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '检测状态 1正常 0异常',
  `FAIL_COUNT` INT DEFAULT 0 COMMENT '连续失败次数',
  `LAST_CHECK_TIME` DATETIME COMMENT '最后检测时间',
  `LAST_SUCCESS_TIME` DATETIME COMMENT '最后成功时间',
  `LAST_FAIL_TIME` DATETIME COMMENT '最后失败时间',
  `RESPONSE_TIME` INT COMMENT '响应耗时ms',
  `HTTP_STATUS` INT COMMENT 'HTTP状态码',
  `ERROR_MSG` VARCHAR(1000) COMMENT '错误信息',
  PRIMARY KEY (`LINK_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='友链健康检测';

CREATE TABLE `friend_link_check_log` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '主键ID',
  `LINK_ID` BIGINT UNSIGNED NOT NULL COMMENT '友链ID',
  `SUCCESS` TINYINT(1) NOT NULL COMMENT '是否成功',
  `HTTP_STATUS` INT DEFAULT NULL COMMENT 'HTTP状态码',
  `RESPONSE_TIME` INT DEFAULT NULL COMMENT '响应耗时ms',
  `ERROR_MSG` VARCHAR(1000) DEFAULT NULL COMMENT '错误信息',
  `CREATE_TIME` DATETIME NOT NULL COMMENT '检测时间',
  PRIMARY KEY (`ID`),
  KEY `idx_friend_link_check_log` (`LINK_ID`, `CREATE_TIME`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='友链健康检测日志';

CREATE TABLE `category` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '分类ID',
  `PID` BIGINT UNSIGNED DEFAULT 0 COMMENT '父分类ID，一级为0',
  `NAME` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `SLUG` VARCHAR(100) NOT NULL COMMENT '路径标识',
  `IMAGE_URL` VARCHAR(500) COMMENT '分类封面图',
  `DESCRIPTION` VARCHAR(1000) COMMENT '分类描述',
  `SEO_TITLE` VARCHAR(255) COMMENT 'SEO标题',
  `SEO_KEYWORDS` VARCHAR(255) COMMENT 'SEO关键词',
  `SEO_DESCRIPTION` VARCHAR(500) COMMENT 'SEO描述',
  `SEO_SEARCH` TINYINT(1) DEFAULT 0 COMMENT 'SEO收录状态：是否允许搜索引擎收录',
  `VISIBLE` TINYINT(1) DEFAULT 1 COMMENT '是否展示',
  `ENABLED` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
  `SORT` INT(11) NOT NULL DEFAULT 99999 COMMENT '排序字段',
  `VERSION` INT(11) NOT NULL DEFAULT 1 COMMENT '乐观锁',
  `CREATE_USER` BIGINT NOT NULL COMMENT '创建用户',
  `CREATE_TIME` DATETIME(3) NOT NULL COMMENT '创建时间',
  `UPDATE_USER` BIGINT DEFAULT NULL COMMENT '更新用户',
  `UPDATE_TIME` DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`ID`) USING BTREE,
  UNIQUE KEY `uk_category_slug` (`SLUG`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='文章分类表';

CREATE TABLE `tag` (
  `ID` BIGINT UNSIGNED NOT NULL,
  `NAME` VARCHAR(50) NOT NULL COMMENT '标签名称',
  `SLUG` VARCHAR(100) NOT NULL COMMENT '路径标识',
  `SEO_TITLE` VARCHAR(255) COMMENT 'SEO标题',
  `SEO_KEYWORDS` VARCHAR(255) COMMENT 'SEO关键词',
  `SEO_DESCRIPTION` VARCHAR(500) COMMENT 'SEO描述',
  `SEO_SEARCH` TINYINT(1) DEFAULT 0 COMMENT 'SEO收录状态：是否允许搜索引擎收录',
  `ENABLED` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
  `VERSION` INT(11) NOT NULL DEFAULT 1 COMMENT '乐观锁',
  `CREATE_USER` BIGINT NOT NULL COMMENT '创建用户',
  `CREATE_TIME` DATETIME(3) NOT NULL COMMENT '创建时间',
  `UPDATE_USER` BIGINT DEFAULT NULL COMMENT '更新用户',
  `UPDATE_TIME` DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`ID`) USING BTREE,
  UNIQUE KEY `uk_tag_slug` (`SLUG`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='文章标签表';

CREATE TABLE `column` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '专栏id',
  `NAME` VARCHAR(60) NOT NULL COMMENT '专栏名称',
  `SLUG` VARCHAR(100) NOT NULL COMMENT '路径标识',
  `DESCRIPTION` VARCHAR(1000) NOT NULL DEFAULT '' COMMENT '专栏描述',
  `ENABLED` TINYINT(1) DEFAULT 1 COMMENT '是否启用',
  `SORT` INT(11) NOT NULL DEFAULT 99999 COMMENT '排序字段',
  `VERSION` INT(11) NOT NULL DEFAULT 1 COMMENT '乐观锁',
  `CREATE_USER` BIGINT NOT NULL COMMENT '创建用户',
  `CREATE_TIME` DATETIME(3) NOT NULL COMMENT '创建时间',
  `UPDATE_USER` BIGINT DEFAULT NULL COMMENT '更新用户',
  `UPDATE_TIME` DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`ID`) USING BTREE,
  UNIQUE KEY `uk_column_name` (`NAME`),
  UNIQUE KEY `uk_column_slug` (`SLUG`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='专栏表';

CREATE TABLE `article_column_relation` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '文章专栏关联id',
  `COLUMN_ID` BIGINT(64) NOT NULL COMMENT '专栏id',
  `ARTICLE_ID` BIGINT UNSIGNED NOT NULL COMMENT '文章id',
  `ARTICLE_TITLE` VARCHAR(150) NOT NULL COMMENT '文章标题',
  `SORT` INT(11) NOT NULL DEFAULT 99999 COMMENT '排序字段',
  PRIMARY KEY (`ID`) USING BTREE,
  KEY `idx_article_column_column_id` (`COLUMN_ID`),
  KEY `idx_article_column_article_id` (`ARTICLE_ID`),
  UNIQUE KEY `uk_article_column` (`COLUMN_ID`, `ARTICLE_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='文章专栏关联表';

CREATE TABLE IF NOT EXISTS `essay` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '随笔id',
  `CONTENT` TEXT NOT NULL COMMENT '随笔正文',
  `MOOD` VARCHAR(50) NOT NULL DEFAULT '' COMMENT '心情',
  `LOCATION` VARCHAR(100) NOT NULL DEFAULT '' COMMENT '位置',
  `VISIBILITY` TINYINT NOT NULL DEFAULT 0 COMMENT '可见性 0草稿 1公开 2私密',
  `PINNED` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否置顶',
  `COMMENTABLE` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '是否允许评论',
  `LIKE_COUNT` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '点赞数',
  `COMMENT_COUNT` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '评论数',
  `DELETED` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  `VERSION` INT(11) NOT NULL DEFAULT 1 COMMENT '乐观锁',
  `CREATE_USER` BIGINT NOT NULL COMMENT '创建用户',
  `CREATE_TIME` DATETIME(3) NOT NULL COMMENT '创建时间',
  `UPDATE_USER` BIGINT DEFAULT NULL COMMENT '更新用户',
  `UPDATE_TIME` DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  `MODIFIED` BIGINT NOT NULL COMMENT '最后修改时间戳（毫秒）',
  PRIMARY KEY (`ID`) USING BTREE,
  KEY `idx_essay_user` (`CREATE_USER`, `MODIFIED`),
  KEY `idx_essay_visibility` (`VISIBILITY`, `PINNED`, `MODIFIED`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='随笔表';

CREATE TABLE IF NOT EXISTS `essay_image` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '随笔配图id',
  `ESSAY_ID` BIGINT UNSIGNED NOT NULL COMMENT '随笔id',
  `IMAGE_ID` BIGINT UNSIGNED NOT NULL COMMENT '图片id',
  `NAME` VARCHAR(255) NOT NULL COMMENT '图片名称',
  `SORT` INT(11) NOT NULL DEFAULT 99999 COMMENT '排序字段',
  PRIMARY KEY (`ID`) USING BTREE,
  UNIQUE KEY `uk_essay_image` (`ESSAY_ID`, `IMAGE_ID`),
  KEY `idx_essay_image_id` (`IMAGE_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='随笔配图表';

CREATE TABLE IF NOT EXISTS `album` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '相册id',
  `NAME` VARCHAR(60) NOT NULL COMMENT '相册名称',
  `DESCRIPTION` VARCHAR(300) NOT NULL DEFAULT '' COMMENT '相册简介',
  `VISIBILITY` TINYINT NOT NULL DEFAULT 2 COMMENT '可见性 1公开 2私密',
  `COVER_ID` BIGINT UNSIGNED DEFAULT NULL COMMENT '封面照片id',
  `VERSION` INT(11) NOT NULL DEFAULT 1 COMMENT '乐观锁',
  `CREATE_USER` BIGINT NOT NULL COMMENT '创建用户',
  `CREATE_TIME` DATETIME(3) NOT NULL COMMENT '创建时间',
  `UPDATE_USER` BIGINT DEFAULT NULL COMMENT '更新用户',
  `UPDATE_TIME` DATETIME(3) DEFAULT NULL COMMENT '更新时间',
  `MODIFIED` BIGINT NOT NULL COMMENT '最后修改时间戳（毫秒）',
  PRIMARY KEY (`ID`) USING BTREE,
  UNIQUE KEY `uk_album_name` (`CREATE_USER`, `NAME`),
  KEY `idx_album_visibility` (`VISIBILITY`, `MODIFIED`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='相册表';

CREATE TABLE IF NOT EXISTS `album_photo` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '相册照片id',
  `ALBUM_ID` BIGINT UNSIGNED NOT NULL COMMENT '相册id',
  `IMAGE_ID` BIGINT UNSIGNED NOT NULL COMMENT '图片id',
  `NAME` VARCHAR(255) NOT NULL COMMENT '图片名称',
  `SORT` INT(11) NOT NULL DEFAULT 99999 COMMENT '排序字段',
  `DELETED` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否在回收站',
  `CREATE_USER` BIGINT NOT NULL COMMENT '创建用户',
  `CREATE_TIME` DATETIME(3) NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`ID`) USING BTREE,
  KEY `idx_album_photo` (`ALBUM_ID`, `DELETED`, `SORT`),
  KEY `idx_album_image` (`IMAGE_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='相册照片表';

CREATE TABLE `article_tag_relation` (
  `ARTICLE_ID` BIGINT NOT NULL COMMENT '文章编号',
  `TAG_ID` BIGINT NOT NULL COMMENT '标签编号',
  `DELETED` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除'
) ENGINE=INNODB ROW_FORMAT=DYNAMIC COMMENT='文章标签关联表';

CREATE INDEX idx_atr_article_del_tag ON article_tag_relation (`ARTICLE_ID`, `DELETED`, `TAG_ID`);

CREATE INDEX idx_atr_tag_del_article ON article_tag_relation (`TAG_ID`, `DELETED`, `ARTICLE_ID`);

CREATE TABLE `article` (
  `ID` BIGINT UNSIGNED NOT NULL,
  LOCK_VERSION INT NOT NULL DEFAULT 1 COMMENT '乐观锁',
  `TITLE` VARCHAR(150) NOT NULL COMMENT '文章标题',
  `SLUG` VARCHAR(150) DEFAULT NULL COMMENT '路径标识',
  `SUMMARY` VARCHAR(250) DEFAULT NULL COMMENT '文章摘要',
  `CONTENT_MD` MEDIUMTEXT NOT NULL COMMENT '文章内容（Markdown）',
  `CONTENT_HTML` MEDIUMTEXT DEFAULT NULL COMMENT '文章内容（HTML）',
  `CATEGORY_ID` BIGINT DEFAULT NULL COMMENT '分类ID',
  `AUTHOR_ID` BIGINT NOT NULL COMMENT '作者ID',
  `SEO_TITLE` VARCHAR(255) DEFAULT NULL COMMENT 'SEO标题',
  `SEO_KEYWORDS` VARCHAR(255) DEFAULT NULL COMMENT 'SEO关键词',
  `SEO_DESCRIPTION` VARCHAR(500) DEFAULT NULL COMMENT 'SEO描述',
  `ARTICLE_TYPE` TINYINT(2) NOT NULL COMMENT '文章类型: 1-原创；2-转载；3-翻译',
  `SOURCE_NAME` VARCHAR(100) DEFAULT NULL COMMENT '文章来源名称',
  `SOURCE_AUTHOR` VARCHAR(100) DEFAULT NULL COMMENT '原作者',
  `SOURCE_URL` VARCHAR(1000) DEFAULT NULL COMMENT '原文地址',
  `ARTICLE_STATUS` TINYINT(2) NOT NULL COMMENT '文章状态',
  `DELETE_FLAG` TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记：0-正常；1-回收站；2-彻底删除',
  `COMMENT_FLAG` TINYINT(1) DEFAULT 0 COMMENT '是否允许评论',
  `ARTICLE_PERM` TINYINT(2) NOT NULL COMMENT '文章权限',
  `COVER_IMAGE_TYPE` TINYINT NOT NULL DEFAULT 0 COMMENT '封面类型',
  `WORDS_COUNT` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '总字数',
  `VIEW_COUNT` BIGINT DEFAULT 0 COMMENT '总浏览数',
  `LIKE_COUNT` BIGINT DEFAULT 0 COMMENT '总点赞数',
  `COMMENT_COUNT` BIGINT DEFAULT 0 COMMENT '总评论数',
  `FAVORITE_COUNT` BIGINT DEFAULT 0 COMMENT '总收藏数',
  `CREATOR_ID` BIGINT DEFAULT NULL COMMENT '创建人',
  `CREATE_TIME` DATETIME NOT NULL COMMENT '文章创建时间',
  `UPDATER_ID` BIGINT DEFAULT NULL COMMENT '最后修改人',
  `UPDATE_TIME` DATETIME DEFAULT NULL COMMENT '文章更新时间',
  `DELETE_TIME` DATETIME DEFAULT NULL COMMENT '文章下线时间',
  `VERSION` INT DEFAULT 0 COMMENT '迭代版本',
  `EXTRA_INFO` JSON DEFAULT NULL COMMENT '扩展字段',
  PRIMARY KEY (`ID`) USING BTREE,
  UNIQUE KEY `uk_article_slug` (`SLUG`),
  KEY `idx_article_category_id` (`CATEGORY_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='文章表';

ALTER TABLE article ADD FULLTEXT INDEX idx_fulltext_article_title_content (`TITLE`, `CONTENT_MD`);

CREATE TABLE IF NOT EXISTS `article_reaction` (
  ARTICLE_ID BIGINT UNSIGNED NOT NULL,
  USER_ID BIGINT NOT NULL,
  KIND VARCHAR(12) NOT NULL COMMENT 'like 点赞，save 收藏',
  CREATED DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (ARTICLE_ID, USER_ID, KIND),
  KEY idx_reader_reaction (USER_ID, KIND, CREATED)
) ENGINE=InnoDB COMMENT='文章点赞和收藏';

CREATE TABLE `article_image_relation` (
  `ARTICLE_ID` BIGINT NOT NULL COMMENT '文章编号',
  `ARTICLE_IMAGE` VARCHAR(1000) NOT NULL COMMENT '文章封面地址',
  UNIQUE KEY `uk_article_image_relation` (`ARTICLE_ID`, `ARTICLE_IMAGE`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='文章封面关联表';

CREATE TABLE `article_content_draft_record` (
  `ID` BIGINT UNSIGNED NOT NULL,
  `ARTICLE_ID` BIGINT NOT NULL COMMENT '文章编号',
  `TITLE` VARCHAR(150) DEFAULT NULL COMMENT '文章标题',
  `SLUG` VARCHAR(150) DEFAULT NULL COMMENT '路径标识',
  `SUMMARY` VARCHAR(250) DEFAULT NULL COMMENT '文章摘要',
  `CONTENT` MEDIUMTEXT NOT NULL COMMENT '文章内容（Markdown）',
  `WORD_COUNT` INT NOT NULL COMMENT '文章字数',
  `SAVE_TIME` VARCHAR(50) NOT NULL COMMENT '自动保存时间',
  PRIMARY KEY (`ID`) USING BTREE,
  KEY `idx_acdr_article_id` (`ARTICLE_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='文章内容草稿记录表';

CREATE TABLE `article_auto_publish_timing` (
  `ID` BIGINT UNSIGNED NOT NULL COMMENT '主键ID',
  `ARTICLE_ID` BIGINT UNSIGNED NOT NULL COMMENT '文章ID',
  `VERSION` INT NOT NULL COMMENT '文章当前已发布版本号',
  `PUBLISH_TIME` DATETIME NOT NULL COMMENT '计划发布时间',
  `STATUS` TINYINT NOT NULL DEFAULT 0 COMMENT '任务状态：-1待审核 0待发布 1执行中 2已发布 3失败 4已取消',
  `RETRY_COUNT` INT UNSIGNED NOT NULL DEFAULT 0 COMMENT '已重试次数',
  `ERROR_MSG` VARCHAR(1000) DEFAULT NULL COMMENT '备注',
  `CREATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `UPDATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `EXECUTE_TIME` DATETIME DEFAULT NULL COMMENT '最后执行时间',
  `FINISH_TIME` DATETIME DEFAULT NULL COMMENT '任务完成时间',
  PRIMARY KEY (`ID`),
  KEY `IDX_STATUS_PUBLISH_TIME` (`STATUS`, `PUBLISH_TIME`),
  KEY `IDX_ARTICLE_ID_STATUS` (`ARTICLE_ID`, `STATUS`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='文章定时发布任务记录表';

CREATE TABLE `article_version` (
  `ID` BIGINT UNSIGNED NOT NULL,
  `ARTICLE_ID` BIGINT NOT NULL COMMENT '文章编号',
  `VERSION` INT NOT NULL COMMENT '正式发布版本号',
  `TITLE` VARCHAR(150) NOT NULL COMMENT '文章标题',
  `SLUG` VARCHAR(150) DEFAULT NULL COMMENT '路径标识',
  `SUMMARY` VARCHAR(250) DEFAULT NULL COMMENT '文章摘要',
  `CONTENT_MD` MEDIUMTEXT NOT NULL COMMENT '文章内容（Markdown）',
  `CONTENT_HTML` MEDIUMTEXT DEFAULT NULL COMMENT '文章内容（HTML）',
  `CATEGORY_ID` BIGINT DEFAULT NULL COMMENT '分类ID',
  `ARTICLE_TYPE` TINYINT NOT NULL COMMENT '文章类型：1原创，2转载，3翻译',
  `SOURCE_NAME` VARCHAR(100) DEFAULT NULL COMMENT '文章来源名称',
  `SOURCE_AUTHOR` VARCHAR(100) DEFAULT NULL COMMENT '原作者',
  `SOURCE_URL` VARCHAR(1000) DEFAULT NULL COMMENT '原文地址',
  `ARTICLE_PERM` TINYINT NOT NULL COMMENT '文章访问权限',
  `COMMENT_FLAG` TINYINT NOT NULL DEFAULT 1 COMMENT '是否允许评论',
  `COVER_IMAGE_TYPE` TINYINT NOT NULL DEFAULT 0 COMMENT '封面类型',
  `SEO_TITLE` VARCHAR(255) DEFAULT NULL COMMENT 'SEO标题',
  `SEO_KEYWORDS` VARCHAR(255) DEFAULT NULL COMMENT 'SEO关键词',
  `SEO_DESCRIPTION` VARCHAR(500) DEFAULT NULL COMMENT 'SEO描述',
  `WORDS_COUNT` INT NOT NULL DEFAULT 0 COMMENT '文章字数',
  `EXTRA_INFO` JSON DEFAULT NULL COMMENT '扩展字段',
  `PUBLISH_USER_ID` BIGINT NOT NULL COMMENT '正式发布操作人',
  `PUBLISH_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '版本发布时间',
  PRIMARY KEY (`ID`) USING BTREE,
  UNIQUE KEY `uk_article_version` (`ARTICLE_ID`, `VERSION`),
  KEY `idx_article_version_publish_time` (`PUBLISH_TIME`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='文章正式发布版本表';

CREATE TABLE `article_version_tag_relation` (
  `ARTICLE_VERSION_ID` BIGINT NOT NULL COMMENT '文章版本记录编号',
  `ARTICLE_ID` BIGINT NOT NULL COMMENT '文章编号',
  `TAG_ID` BIGINT NOT NULL COMMENT '标签编号',
  UNIQUE KEY `uk_avtr` (`ARTICLE_VERSION_ID`, `TAG_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='文章正式版本标签关联表';

CREATE TABLE `article_version_image_relation` (
  `ARTICLE_VERSION_ID` BIGINT NOT NULL COMMENT '文章版本记录编号',
  `ARTICLE_ID` BIGINT NOT NULL COMMENT '文章编号',
  `ARTICLE_IMAGE` VARCHAR(1000) NOT NULL COMMENT '封面图片地址'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='文章正式版本封面关联表';

CREATE TABLE `article_operation_log` (
  `ID` BIGINT UNSIGNED NOT NULL,
  `ARTICLE_ID` BIGINT NOT NULL COMMENT '文章编号',
  `OPERATION_TYPE` TINYINT NOT NULL COMMENT '操作类型',
  `OPERATOR_ID` BIGINT DEFAULT NULL COMMENT '操作人id',
  `BEFORE_TYPE` TINYINT DEFAULT NULL COMMENT '操作前文章类型',
  `AFTER_TYPE` TINYINT DEFAULT NULL COMMENT '操作后文章类型',
  `BEFORE_PERM` TINYINT DEFAULT NULL COMMENT '操作前文章权限',
  `AFTER_PERM` TINYINT DEFAULT NULL COMMENT '操作后文章权限',
  `BEFORE_STATUS` TINYINT DEFAULT NULL COMMENT '操作前文章状态',
  `AFTER_STATUS` TINYINT DEFAULT NULL COMMENT '操作后文章状态',
  `VERSION` INT DEFAULT NULL COMMENT '关联的正式版本号',
  `REMARK` VARCHAR(500) DEFAULT NULL COMMENT '操作说明',
  `CREATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
  PRIMARY KEY (`ID`) USING BTREE,
  KEY `IDX_ARTICLE_TIME` (`ARTICLE_ID`, `CREATE_TIME`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='文章操作日志表';

CREATE TABLE `article_wechat_sync_config` (
  `ID` BIGINT NOT NULL COMMENT '主键id',
  `ARTICLE_ID` BIGINT NOT NULL COMMENT '博客文章id',
  `ARTICLE_VERSION` INT NOT NULL DEFAULT 0 COMMENT '博客文章版本',
  `MEDIA_ID` VARCHAR(128) DEFAULT NULL COMMENT '微信公众号草稿id',
  `THUMB_MEDIA_ID` VARCHAR(128) DEFAULT NULL COMMENT '微信公众号封面素材id',
  `THUMB_MEDIA_URL` VARCHAR(1000) DEFAULT NULL COMMENT '微信公众号封面素材url',
  `WECHAT_TITLE` VARCHAR(32) NOT NULL COMMENT '微信公众号文章标题',
  `WECHAT_AUTHOR` VARCHAR(16) NOT NULL COMMENT '微信公众号文章作者',
  `WECHAT_DIGEST` VARCHAR(120) DEFAULT NULL COMMENT '微信公众号文章摘要',
  `SYNC_STATUS` TINYINT NOT NULL DEFAULT 0 COMMENT '同步状态：0未同步 1成功 2失败',
  `ERROR_MSG` VARCHAR(1000) DEFAULT NULL COMMENT '同步失败原因',
  `CREATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `UPDATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`ID`),
  KEY `idx_awsc_media_id` (`MEDIA_ID`),
  UNIQUE KEY `uk_article_wechat_sync_config` (`ARTICLE_ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章微信公众号同步配置';

CREATE TABLE IF NOT EXISTS zb_article_sample (
    sample_day  DATE   NOT NULL,
    article_id  BIGINT NOT NULL,
    views_n     BIGINT NOT NULL,
    likes_n     BIGINT NOT NULL,
    comments_n  BIGINT NOT NULL,
    favorites_n BIGINT NOT NULL,
    PRIMARY KEY (sample_day, article_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4;

CREATE TABLE IF NOT EXISTS mail_delivery (
  `ID` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '发送记录ID',
  `RECIPIENT` VARCHAR(160) NOT NULL COMMENT '脱敏收件地址',
  `CATEGORY` VARCHAR(30) NOT NULL COMMENT '邮件类型',
  `RESULT` VARCHAR(30) NOT NULL COMMENT '发送状态',
  `DETAIL` VARCHAR(120) NOT NULL COMMENT '发送结果说明',
  `PAYLOAD` MEDIUMTEXT COMMENT '失败邮件加密内容，最长保留24小时',
  `PARENT_ID` BIGINT UNSIGNED DEFAULT NULL COMMENT '上次失败记录ID',
  `CREATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
  PRIMARY KEY (`ID`) USING BTREE,
  KEY idx_mail_delivery_time (`CREATE_TIME`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='邮件发送与重试记录表';

CREATE TABLE IF NOT EXISTS `ops_notice` (
  `ID` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '消息id',
  `RECIPIENT_ID` BIGINT DEFAULT NULL COMMENT '指定收件用户编号，空表示广播',
  `KIND` VARCHAR(20) NOT NULL COMMENT '消息分类（备份、服务检查、访问防护、公告）',
  `LINK_URL` VARCHAR(500) DEFAULT NULL COMMENT '站内路径或 HTTPS 链接',
  `REQUIRE_ACK` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否需要手动确认',
  `DELIVERY_STATUS` VARCHAR(12) NOT NULL DEFAULT 'PENDING' COMMENT '投递状态',
  `DELIVERY_TIME` DATETIME DEFAULT NULL COMMENT '最近一次投递时间',
  `TITLE` VARCHAR(100) NOT NULL COMMENT '消息标题',
  `CONTENT` VARCHAR(500) NOT NULL COMMENT '消息正文',
  `CREATE_USER` BIGINT NOT NULL COMMENT '创建用户，0为系统',
  `CREATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`ID`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='后台消息通知表';

CREATE TABLE IF NOT EXISTS `ops_notice_read` (
  `USER_ID` BIGINT UNSIGNED NOT NULL COMMENT '接收用户id',
  `NOTICE_ID` BIGINT UNSIGNED NOT NULL COMMENT '消息id',
  `READ_TIME` DATETIME DEFAULT NULL COMMENT '首次阅读时间，空表示未读',
  `ACK_TIME` DATETIME DEFAULT NULL COMMENT '用户确认时间',
  KEY idx_notice_receipt (NOTICE_ID, READ_TIME, ACK_TIME),
  KEY idx_inbox_unread (USER_ID, READ_TIME, NOTICE_ID),
  PRIMARY KEY (`USER_ID`, `NOTICE_ID`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='后台消息收件及回执表';

CREATE TABLE IF NOT EXISTS `ops_block` (
  `IP` VARCHAR(45) NOT NULL COMMENT '标准化后的访客IP',
  `REASON` VARCHAR(160) NOT NULL COMMENT '封禁原因',
  `EXPIRES` DATETIME DEFAULT NULL COMMENT '解封时间，为空表示永久',
  `CREATE_USER` BIGINT NOT NULL COMMENT '操作用户',
  `CREATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '添加时间',
  PRIMARY KEY (`IP`) USING BTREE,
  KEY `idx_ops_expiry` (`EXPIRES`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='访客IP黑名单表';

CREATE TABLE IF NOT EXISTS `ops_backup` (
  `ID` CHAR(32) NOT NULL COMMENT '备份任务id',
  `STATUS` VARCHAR(16) NOT NULL COMMENT '任务状态（RUNNING、SUCCESS、FAILED）',
  `FILENAME` VARCHAR(100) NOT NULL COMMENT '备份文件名',
  `SIZE_BYTES` BIGINT NOT NULL DEFAULT 0 COMMENT '压缩后字节数',
  `SHA256` CHAR(64) NOT NULL DEFAULT '' COMMENT '压缩文件SHA256校验值',
  `DETAIL` VARCHAR(180) NOT NULL DEFAULT '' COMMENT '任务结果',
  `CREATE_USER` BIGINT NOT NULL COMMENT '操作用户，0为定时任务',
  `CREATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '开始时间',
  `END_TIME` DATETIME DEFAULT NULL COMMENT '结束时间',
  PRIMARY KEY (`ID`) USING BTREE,
  KEY `idx_ops_backup_time` (`CREATE_TIME`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='数据库逻辑备份任务表';

CREATE TABLE IF NOT EXISTS ops_run (
 ID BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '执行记录ID',
 KIND VARCHAR(24) NOT NULL COMMENT '任务或资源操作',
 TARGET BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '任务或文件ID',
 RESULT VARCHAR(20) NOT NULL COMMENT '执行结果',
 DETAIL VARCHAR(255) NOT NULL COMMENT '执行摘要',
 OPERATOR_ID BIGINT NOT NULL DEFAULT 0 COMMENT '操作用户，0为系统',
 CREATED DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '执行时间',
 PRIMARY KEY (ID), KEY idx_run_target (KIND,TARGET,ID)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务执行与资源操作记录表';

CREATE TABLE IF NOT EXISTS `ai_turn` (
  `ID` BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '对话轮次id',
  `USER_ID` BIGINT UNSIGNED NOT NULL COMMENT '登录用户id',
  `SESSION_ID` CHAR(32) NOT NULL COMMENT '会话id，同一会话的多轮对话共用',
  `QUESTION` VARCHAR(120) NOT NULL COMMENT '用户提问内容',
  `ANSWER` TEXT NOT NULL COMMENT '小隅回答内容',
  `KNOWLEDGE` TINYINT(1) NOT NULL COMMENT '是否为博客知识库问答（0：否，1：是）',
  `SOURCES` TEXT NOT NULL COMMENT '回答引用的来源列表（JSON数组）',
  `CREATE_TIME` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '对话创建时间',
  PRIMARY KEY (`ID`) USING BTREE,
  KEY `idx_ai_owner` (`USER_ID`, `SESSION_ID`, `ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='小隅对话轮次表';

CREATE TABLE IF NOT EXISTS `ai_memory` (
  `USER_ID` BIGINT UNSIGNED NOT NULL COMMENT '登录用户id',
  `PREFERENCE` VARCHAR(400) NOT NULL COMMENT '用户主动设置的称呼和回答偏好',
  `UPDATE_TIME` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '记忆更新时间',
  PRIMARY KEY (`USER_ID`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='小隅用户长期记忆表';

CREATE TABLE IF NOT EXISTS `ai_usage_daily` (
  `STAT_DAY` DATE NOT NULL COMMENT '统计日期（按数据库日期）',
  `REQUESTS` BIGINT NOT NULL COMMENT '模型请求总次数（含未完成请求）',
  `SUCCESSES` BIGINT NOT NULL COMMENT '模型成功回答次数',
  `GUESTS` BIGINT NOT NULL COMMENT '游客发起的模型请求次数',
  `METERED` BIGINT NOT NULL COMMENT '模型已返回Token用量的请求次数',
  `INPUT_TOKENS` BIGINT NOT NULL COMMENT '已计量的输入Token总数',
  `OUTPUT_TOKENS` BIGINT NOT NULL COMMENT '已计量的输出Token总数',
  PRIMARY KEY (`STAT_DAY`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='小隅模型调用日统计表';

INSERT INTO user (ID, USERNAME, `PASSWORD`, USER_TYPE, USER_STATUS, NICKNAME, CREATE_USER, CREATE_TIME) VALUES
    (1, 'system', '{bcrypt}$2a$12$b1fCCaKCtXPD1VgcbPB4YeUUIg/MsalhRPXvr08.dV8qJ9WNlILpe', 0, 0, '系统用户', 1, '2025-01-01 00:00:00');
INSERT INTO user (ID, USERNAME, `PASSWORD`, USER_TYPE, USER_STATUS, NICKNAME, CREATE_USER, CREATE_TIME) VALUES
    (2, 'admin', '{bcrypt}$2a$12$b1fCCaKCtXPD1VgcbPB4YeUUIg/MsalhRPXvr08.dV8qJ9WNlILpe', 2, 0, '超级用户', 1, '2025-01-01 00:00:00');
INSERT INTO user (ID, USERNAME, `PASSWORD`, USER_TYPE, USER_STATUS, NICKNAME, CREATE_USER, CREATE_TIME) VALUES
    (3, 'test', '{bcrypt}$2a$12$b1fCCaKCtXPD1VgcbPB4YeUUIg/MsalhRPXvr08.dV8qJ9WNlILpe', 3, 0, '测试用户', 1, '2025-01-01 00:00:00');

INSERT INTO role (ID, ROLE_NAME, ROLE_CODE, ROLE_DESC, ENABLED, DELETED, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES
    (3561010960472735744, '管理员', 'ROLE_ADMIN', '系统管理员', 1, 0, 1, '2021-06-10 00:02:58', null, null);
INSERT INTO role (ID, ROLE_NAME, ROLE_CODE, ROLE_DESC, ENABLED, DELETED, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES
    (3561010960472735745, '普通用户', 'ROLE_USER', '普通用户，无权限操作系统核心功能', 1, 0, 1, '2021-06-10 00:02:58', null, null);
INSERT INTO role (ID, ROLE_NAME, ROLE_CODE, ROLE_DESC, ENABLED, DELETED, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES
    (3561010960472735746, '测试用户', 'ROLE_TEST', '测试用户专用角色', 1, 0, 1, '2021-06-10 00:02:58', null, null);

INSERT INTO `zblog`.`user_role_relation` (`USER_ID`, `ROLE_ID`, `DELETED`) VALUES (3, 3561010960472735746, 0);

-- 内容管理
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681645961223, null, '内容管理', null, 1, 4, null, 'content', 'lucide-NotebookPen', 10, null, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681645961239, 4064546681645961223, '我的文章', 'ARTIQ001', 2, 4, 'MyArticle', '/content/my-article', 'lucide-FileText', 10, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4152492274346889245, 4064546681645961239, '查询我的文章详情', 'ARTIQ003', 3, 4, null, null, null, 5401, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001102, 4064546681645961239, '查看公众号同步配置', 'ARTIQ009', 3, 4, null, null, null, 5411, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001103, 4064546681645961239, '保存公众号同步配置', 'ARTIA005', 3, 4, null, null, null, 5412, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4152492274351083520, 4064546681645961239, '保存文章', 'ARTIU001', 3, 4, null, null, null, 5501, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4152492274351083521, 4064546681645961239, '发布文章', 'ARTIU002', 3, 4, null, null, null, 5502, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4152492274351083522, 4064546681645961239, '定时发布文章', 'ARTIU003', 3, 4, null, null, null, 5503, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4152492274351083523, 4064546681645961239, '删除文章（移动到回收站）', 'ARTID001', 3, 4, null, null, null, 5504, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4152492274351083524, 4064546681645961239, '删除文章（彻底删除）', 'ARTID002', 3, 4, null, null, null, 5505, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4152492274351083525, 4064546681645961239, '删除文章（清空回收站）', 'ARTID003', 3, 4, null, null, null, 5506, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4152492274351083526, 4064546681645961239, '恢复文章', 'ARTIU004', 3, 4, null, null, null, 5507, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4174764152100753408, 4064546681645961239, '分页查询文章操作日志列表', 'ARTIQ007', 3, 4, null, null, null, 5508, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4174764152100753409, 4064546681645961239, '分页查询文章发布版本列表', 'ARTIQ008', 3, 4, null, null, null, 5509, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4174764152100753410, 4064546681645961239, '微信公众号推送文章', 'ARTIA003', 3, 4, null, null, null, 55010, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4174764152100753411, 4064546681645961239, '文章内容上传', 'ARTIA004', 3, 4, null, null, null, 55011, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4152492274346889246, 4064546681645961223, '文章编辑', 'ARTIA001', 2, 4, 'AddOrEditArticle', '/content/add-or-edit-article', 'lucide-FilePenLine', 20, 1, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000000009, 4064546681645961223, '随笔管理', 'ESSYQ001', 2, 4, 'Essay', '/content/essay', 'lucide-Feather', 30, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000000010, 4900012000000000009, '新增随笔', 'ESSYA001', 3, 4, null, null, null, 5601, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000000998, 4900012000000000009, '随笔与相册图片上传', 'JRNLA001', 3, 4, null, null, null, 5602, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000000011, 4900012000000000009, '修改随笔', 'ESSYU001', 3, 4, null, null, null, 5603, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000000012, 4900012000000000009, '删除随笔', 'ESSYD001', 3, 4, null, null, null, 5604, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000000013, 4064546681645961223, '相册管理', 'ALBUQ001', 2, 4, 'Album', '/content/album', 'lucide-Images', 40, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000000014, 4900012000000000013, '新增相册', 'ALBUA001', 3, 4, null, null, null, 5701, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000000015, 4900012000000000013, '修改相册', 'ALBUU001', 3, 4, null, null, null, 5702, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000000016, 4900012000000000013, '删除相册', 'ALBUD001', 3, 4, null, null, null, 5703, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000000017, 4900012000000000013, '管理照片', 'ALBUU002', 3, 4, null, null, null, 5704, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000000018, 4900012000000000013, '删除照片', 'ALBUD002', 3, 4, null, null, null, 5705, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681645961234, 4064546681645961223, '专栏管理', 'COLUQ001', 2, 4, 'Column', '/content/column', 'lucide-Library', 50, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681645961235, 4064546681645961234, '查询专栏详情', 'COLUQ002', 3, 4, null, null, null, 5301, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681645961236, 4064546681645961234, '新增专栏', 'COLUA001', 3, 4, null, null, null, 5302, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681645961237, 4064546681645961234, '修改专栏', 'COLUU001', 3, 4, null, null, null, 5303, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681645961238, 4064546681645961234, '删除专栏', 'COLUD001', 3, 4, null, null, null, 5304, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681645961224, 4064546681645961223, '分类管理', 'CATEQ001', 2, 4, 'Category', '/content/category', 'lucide-FolderTree', 60, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681645961225, 4064546681645961224, '查询分类详情', 'CATEQ003', 3, 4, null, null, null, 5101, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681645961226, 4064546681645961224, '新增分类', 'CATEA001', 3, 4, null, null, null, 5102, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681645961227, 4064546681645961224, '修改分类', 'CATEU001', 3, 4, null, null, null, 5103, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681645961228, 4064546681645961224, '删除分类', 'CATED001', 3, 4, null, null, null, 5104, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681645961229, 4064546681645961223, '标签管理', 'TAGSQ001', 2, 4, 'Tag', '/content/tag', 'lucide-Tags', 70, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681645961230, 4064546681645961229, '查询标签详情', 'TAGSQ002', 3, 4, null, null, null, 5201, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681645961231, 4064546681645961229, '新增标签', 'TAGSA001', 3, 4, null, null, null, 5202, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681645961232, 4064546681645961229, '修改标签', 'TAGSU001', 3, 4, null, null, null, 5203, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681645961233, 4064546681645961229, '删除标签', 'TAGSD001', 3, 4, null, null, null, 5204, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001101, 4064546681645961229, '查询可选标签列表', 'TAGSQ003', 3, 4, null, null, null, 5205, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001401, 4064546681645961223, '文件资源', 'RESMQ001', 2, 4, 'Opsassets', '/maintain/assets', 'lucide-FolderOpen', 80, 0, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001404, 4900012000000001401, '文件检查', 'RESMU001', 3, 4, null, null, null, 4, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001405, 4900012000000001401, '回收资源', 'RESMD001', 3, 4, null, null, null, 5, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001406, 4900012000000001401, '恢复资源', 'RESMU002', 3, 4, null, null, null, 6, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001407, 4900012000000001401, '彻底删除资源', 'RESMD002', 3, 4, null, null, null, 7, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001409, 4900012000000001401, '我的素材', 'RESMQ002', 3, 4, null, null, null, 9, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001410, 4900012000000001401, '清理记录', 'RESMQ003', 3, 4, null, null, null, 10, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001411, 4900012000000001401, '资源引用', 'RESMQ004', 3, 4, null, null, null, 11, null, 1, 1, 0, 1, 1, NOW(), null, null);

-- 审核与互动
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175189487662, null, '审核与互动', null, 1, 4, null, 'audit', 'lucide-MessagesSquare', 20, null, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4174764152104947713, 4105514175189487662, '文章审核', 'ARTIQ011', 2, 4, 'Article', '/audit/article', 'lucide-FileCheck', 10, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4174764152100753413, 4174764152104947713, '审核文章', 'ARTIU005', 3, 4, null, null, null, 6001, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4152492274334306318, 4105514175189487662, '评论管理', 'COMNQ001', 2, 4, 'Comment', '/audit/comment', 'lucide-MessageSquare', 20, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4152492274338500608, 4152492274334306318, '查询评论详情', 'COMNQ002', 3, 4, null, null, null, 6101, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4152492274338500609, 4152492274334306318, '审核评论', 'COMNU001', 3, 4, null, null, null, 6102, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4152492274338500610, 4152492274334306318, '删除评论', 'COMND001', 3, 4, null, null, null, 6103, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4131191417257070605, 4105514175189487662, '留言管理', 'BMESQ001', 2, 4, 'BarrageMessage', '/audit/barrage-message', 'lucide-MessageCircle', 30, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4131191417257070607, 4131191417257070605, '审核留言', 'BMESU001', 3, 4, null, null, null, 6202, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4131191417257070608, 4131191417257070605, '删除留言', 'BMESD001', 3, 4, null, null, null, 6203, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4131191417257070606, 4131191417257070605, '查询留言详情', 'BMESQ002', 3, 4, null, null, null, 7201, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175189487663, 4105514175189487662, '审核记录', 'AUDTQ001', 2, 4, 'AutoAudit', '/audit/auto-audit', 'lucide-ClipboardCheck', 40, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175189487664, 4105514175189487663, '查询审核记录详情', 'AUDTQ002', 3, 4, null, null, null, 6301, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175189487665, 4105514175189487662, '敏感词库', 'SEWDQ001', 2, 4, 'SensitiveWord', '/audit/sensitive-word', 'lucide-ListFilter', 50, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175189487666, 4105514175189487665, '新增敏感词', 'SEWDA001', 3, 4, null, null, null, 6401, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175189487667, 4105514175189487665, '修改敏感词', 'SEWDU001', 3, 4, null, null, null, 6402, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175189487668, 4105514175189487665, '删除敏感词', 'SEWDD001', 3, 4, null, null, null, 6403, null, null, 1, 0, 1, 1, NOW(), null, null);

-- 站点管理
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175181099008, null, '站点管理', null, 1, 4, null, 'website', 'lucide-Globe', 30, null, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000000004, 4105514175181099008, '推荐管理', 'RECOQ001', 2, 4, 'RecommendationManagement', '/website/recommendation', 'lucide-Star', 10, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000000005, 4900012000000000004, '保存推荐', 'RECOU001', 3, 4, null, null, null, 4601, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000000999, 4900012000000000004, '推荐选文', 'RECOQ002', 3, 4, null, null, null, 4602, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4200000000000030110, 4105514175181099008, '外观管理', null, 1, 4, null, 'website-appearance', 'lucide-Paintbrush', 20, null, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175185293316, 4200000000000030110, '页面管理', 'PAGEQ001', 2, 4, 'Page', '/website/page', 'lucide-Files', 20, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175185293317, 4105514175185293316, '查询页面详情', 'PAGEQ002', 3, 4, null, null, null, 4301, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175185293318, 4105514175185293316, '新增页面', 'PAGEA001', 3, 4, null, null, null, 4302, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175185293319, 4105514175185293316, '修改页面', 'PAGEU001', 3, 4, null, null, null, 4303, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175185293320, 4105514175185293316, '删除页面', 'PAGED001', 3, 4, null, null, null, 4304, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175185293321, 4200000000000030110, '主题管理', 'THEMQ001', 2, 4, 'Theme', '/website/theme', 'lucide-Palette', 30, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175185293322, 4105514175185293321, '查询主题详情', 'THEMQ002', 3, 4, null, null, null, 4401, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175185293325, 4105514175185293321, '新增主题', 'THEMA001', 3, 4, null, null, null, 4402, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175185293326, 4105514175185293321, '修改主题', 'THEMU001', 3, 4, null, null, null, 4403, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4131191417257070592, 4105514175185293321, '设置用户主题状态', 'THEMU002', 3, 4, null, null, null, 4404, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4131191417257070593, 4105514175185293321, '设置系统主题状态', 'THEMU003', 3, 4, null, null, null, 4405, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4131191417257070594, 4105514175185293321, '升级用户主题为系统主题', 'THEMU004', 3, 4, null, null, null, 4406, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4131191417257070600, 4105514175185293321, '删除主题', 'THEMD001', 3, 4, null, null, null, 4407, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4131191417257070595, 4105514175181099008, '主题页面配置', 'THEMQ003', 2, 4, 'ThemePageConfig', '/website/theme/config/:themeId', 'lucide-Paintbrush', 40, 1, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4131191417257070596, 4131191417257070595, '查询主题页面详情', 'THEMQ004', 3, 4, null, null, null, 4501, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4131191417257070597, 4131191417257070595, '新增主题页面', 'THEMA002', 3, 4, null, null, null, 4502, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4131191417257070598, 4131191417257070595, '修改主题页面', 'THEMU005', 3, 4, null, null, null, 4503, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4131191417257070599, 4131191417257070595, '删除主题页面', 'THEMD002', 3, 4, null, null, null, 4504, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4152492274330112000, 4105514175181099008, '网站链接', 'WEBLQ001', 2, 4, 'WebsiteLink', '/website/website-setting/website-link', 'lucide-Link', 50, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4152492274330112001, 4152492274330112000, '查询网站链接详情', 'WEBLQ002', 3, 4, null, null, null, 43001, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4152492274330112002, 4152492274330112000, '新增网站链接', 'WEBLA001', 3, 4, null, null, null, 43002, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4152492274330112003, 4152492274330112000, '修改网站链接', 'WEBLU001', 3, 4, null, null, null, 43003, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4152492274330112004, 4152492274330112000, '删除网站链接', 'WEBLD001', 3, 4, null, null, null, 43004, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175181099009, 4105514175181099008, '友链管理', 'LINKQ001', 2, 4, 'FriendLink', '/website/friend-link', 'lucide-Handshake', 60, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175181099010, 4105514175181099009, '查询友链详情', 'LINKQ002', 3, 4, null, null, null, 4201, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175181099011, 4105514175181099009, '新增友链', 'LINKA001', 3, 4, null, null, null, 4202, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175181099012, 4105514175181099009, '修改友链', 'LINKU001', 3, 4, null, null, null, 4203, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4152492274334306317, 4105514175181099009, '审核友链', 'LINKU002', 3, 4, null, null, null, 4204, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175181099013, 4105514175181099009, '删除友链', 'LINKD001', 3, 4, null, null, null, 4205, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001402, 4105514175181099008, 'SEO 管理', 'SEOMQ001', 2, 4, 'Opsseo', '/website/seo', 'lucide-SearchCheck', 70, 0, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001408, 4900012000000001402, '保存文章 SEO', 'SEOMU001', 3, 4, null, null, null, 8, null, 1, 1, 0, 1, 1, NOW(), null, null);

-- 网站配置
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175193681932, 4105514175181099008, '网站配置', null, 1, 4, null, 'website-setting', 'lucide-PanelsTopLeft', 80, null, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175193681926, 4105514175193681932, '前台配置', 'WEBCQ001', 2, 4, 'WebsiteConfig', '/website/website-setting/website-config', 'lucide-PanelTop', 10, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175193681927, 4105514175193681926, '保存前台配置', 'WEBCU001', 3, 4, null, null, null, 40001, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175193681928, 4105514175193681932, '后台配置', 'WEBCQ002', 2, 4, 'AdminConfig', '/website/website-setting/admin-config', 'lucide-PanelLeft', 20, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175193681929, 4105514175193681928, '保存后台配置', 'WEBCU002', 3, 4, null, null, null, 41001, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175193681930, 4105514175193681932, '系统配置', 'WEBCQ003', 2, 4, 'SystemConfig', '/website/website-setting/system-config', 'lucide-Settings2', 30, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001500, 4105514175193681930, '查看邮件配置', 'MAILQ001', 3, 4, null, null, null, 10, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001501, 4105514175193681930, '保存邮件配置', 'MAILU001', 3, 4, null, null, null, 11, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001502, 4105514175193681930, '测试邮件连接', 'MAILT001', 3, 4, null, null, null, 12, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001503, 4105514175193681930, '发送测试邮件', 'MAILT002', 3, 4, null, null, null, 13, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001504, 4105514175193681930, '查看邮件记录', 'MAILQ002', 3, 4, null, null, null, 14, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001505, 4105514175193681930, '重试失败邮件', 'MAILU002', 3, 4, null, null, null, 15, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175193681931, 4105514175193681930, '保存系统配置', 'WEBCU003', 3, 4, null, null, null, 42001, null, null, 1, 0, 1, 1, NOW(), null, null);

-- 运营分析
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175189487649, null, '运营分析', null, 1, 4, null, 'analytics', 'lucide-ChartNoAxesCombined', 50, null, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175189487652, 4105514175189487649, '访客列表', 'VISIQ001', 2, 4, 'Visitor', '/analytics/visitor-analytics/visitor', 'lucide-UsersRound', 10, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175189487653, 4105514175189487652, '查询访客详情', 'VISIQ002', 3, 4, null, null, null, 8101, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175189487655, 4105514175189487649, '访客日志', 'VISLQ001', 2, 4, 'VisitorLog', '/analytics/visitor-analytics/visitor-log', 'lucide-Footprints', 20, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175189487656, 4105514175189487655, '查询访客日志详情', 'VISLQ002', 3, 4, null, null, null, 8111, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175189487658, 4105514175189487649, '热门文章', 'HARTQ001', 2, 4, 'HotArticle', '/analytics/content-analytics/hot-article', 'lucide-TrendingUp', 30, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175189487659, 4105514175189487649, '热门分类', 'HCATQ001', 2, 4, 'HotCategory', '/analytics/content-analytics/hot-category', 'lucide-Flame', 40, 1, 0, 1, 0, 1, 1, NOW(), null, null);

-- 访问分析
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175189487650, 4105514175189487649, '访问分析', null, 1, 4, null, 'visitor-analytics', 'lucide-ChartSpline', 81, null, 1, 1, 0, 1, 1, NOW(), null, null);

-- 内容分析
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175189487651, 4105514175189487649, '内容分析', null, 1, 4, null, 'content-analytics', 'lucide-ChartPie', 82, null, 1, 1, 0, 1, 1, NOW(), null, null);

-- 智能助手
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175193692100, null, '智能助手', null, 1, 4, null, 'ai', 'icon-xiaoyu', 60, null, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175193692101, 4105514175193692100, '助手概览', 'XIAOQ010', 2, 4, 'AiOverview', '/ai/overview', 'lucide-Bot', 10, 0, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175193692102, 4105514175193692100, '角色配置', 'XIAOQ011', 2, 4, 'AiPersona', '/ai/persona', 'lucide-Smile', 20, 0, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175193692112, 4105514175193692102, '保存角色配置', 'XIAOU011', 3, 4, null, null, null, 1, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175193692103, 4105514175193692100, '模型管理', 'XIAOQ003', 2, 4, 'AiModel', '/ai/model', 'lucide-Cpu', 30, 0, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175193692113, 4105514175193692103, '保存模型管理', 'XIAOU003', 3, 4, null, null, null, 1, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175193692121, 4105514175193692103, '查看模型参数', 'XIAOQ015', 3, 4, null, null, null, 2, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175193692122, 4105514175193692103, '保存模型参数', 'XIAOU015', 3, 4, null, null, null, 3, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175193692104, 4105514175193692100, '知识库管理', 'XIAOQ012', 2, 4, 'AiKnowledge', '/ai/knowledge', 'lucide-BookMarked', 40, 0, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175193692114, 4105514175193692104, '保存知识库管理', 'XIAOU012', 3, 4, null, null, null, 1, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175193692105, 4105514175193692100, '对话管理', 'XIAOQ013', 2, 4, 'AiSessions', '/ai/sessions', 'lucide-MessagesSquare', 50, 0, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175193692115, 4105514175193692105, '删除会话', 'XIAOD002', 3, 4, null, null, null, 1, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175193692106, 4105514175193692100, '用量统计', 'XIAOQ009', 2, 4, 'AiUsage', '/ai/usage', 'lucide-ChartColumn', 60, 0, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175193692107, 4105514175193692100, '安全策略', 'XIAOQ014', 2, 4, 'AiSafety', '/ai/safety', 'lucide-Shield', 70, 0, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175193692117, 4105514175193692107, '保存安全策略', 'XIAOU014', 3, 4, null, null, null, 1, null, null, 1, 0, 1, 1, NOW(), null, null);

-- 系统管理
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681591435264, null, '系统管理', null, 1, 4, null, 'system', 'lucide-Settings', 70, null, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681591435265, 4064546681591435264, '用户管理', 'USERQ001', 2, 4, 'User', '/system/user', 'lucide-Users', 10, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681591435266, 4064546681591435265, '查询用户详情', 'USERQ003', 3, 4, null, null, null, 1101, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681591435267, 4064546681591435265, '新增用户', 'USERA001', 3, 4, null, null, null, 1102, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681595629568, 4064546681591435265, '编辑用户', 'USERU001', 3, 4, null, null, null, 1103, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766912, 4064546681591435265, '删除用户', 'USERD001', 3, 4, null, null, null, 1104, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766913, 4064546681591435264, '角色管理', 'ROLEQ001', 2, 4, 'Role', '/system/role', 'lucide-ContactRound', 20, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766914, 4064546681641766913, '查询角色详情', 'ROLEQ003', 3, 4, null, null, null, 1201, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766915, 4064546681641766913, '新增角色', 'ROLEA001', 3, 4, null, null, null, 1202, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766916, 4064546681641766913, '编辑角色', 'ROLEU001', 3, 4, null, null, null, 1203, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766917, 4064546681641766913, '删除角色', 'ROLED001', 3, 4, null, null, null, 1204, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766918, 4064546681641766913, '角色授权', 'ROLEU002', 3, 4, null, null, null, 1205, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766919, 4064546681641766913, '批量新增角色用户', 'ROLEA002', 3, 4, null, null, null, 1206, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766920, 4064546681641766913, '批量删除角色用户', 'ROLED002', 3, 4, null, null, null, 1207, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766921, 4064546681591435264, '权限管理', 'PERMQ001', 2, 4, 'Perm', '/system/perm', 'lucide-ShieldCheck', 30, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766922, 4064546681641766921, '查询权限详情', 'PERMQ003', 3, 4, null, null, null, 1301, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766923, 4064546681641766921, '新增权限', 'PERMA001', 3, 4, null, null, null, 1302, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766924, 4064546681641766921, '编辑权限', 'PERMU001', 3, 4, null, null, null, 1303, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766925, 4064546681641766921, '删除权限', 'PERMD001', 3, 4, null, null, null, 1304, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766928, 4064546681591435264, '字典管理', 'DICTQ001', 2, 4, 'Dict', '/system/dict', 'lucide-BookOpen', 40, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001100, 4064546681641766928, '查询字典子列表', 'DICTQ002', 3, 4, null, null, null, 1410, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766929, 4064546681641766928, '查询字典详情', 'DICTQ003', 3, 4, null, null, null, 1501, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766930, 4064546681641766928, '新增字典', 'DICTA001', 3, 4, null, null, null, 1502, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766931, 4064546681641766928, '编辑字典', 'DICTU001', 3, 4, null, null, null, 1503, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766932, 4064546681641766928, '删除字典', 'DICTD001', 3, 4, null, null, null, 1504, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001200, 4064546681591435264, '消息通知', 'NTFCQ001', 2, 4, 'OpsInbox', '/system/inbox', 'lucide-Bell', 50, 0, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001210, 4900012000000001200, '标记消息已读', 'NTFCU001', 3, 4, null, null, null, 1, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001211, 4900012000000001200, '发布后台公告', 'NTFCA001', 3, 4, null, null, null, 2, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001280, 4900012000000001200, '消息投递记录', 'NTFCQ002', 3, 4, NULL, NULL, NULL, 3, NULL, 1, 1, 0, 1, 1, NOW(), NULL, NULL);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001281, 4900012000000001200, '消息收件明细', 'NTFCQ003', 3, 4, NULL, NULL, NULL, 4, NULL, 1, 1, 0, 1, 1, NOW(), NULL, NULL);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001282, 4900012000000001200, '重试投递', 'NTFCU002', 3, 4, NULL, NULL, NULL, 5, NULL, 1, 1, 0, 1, 1, NOW(), NULL, NULL);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766957, 4064546681591435264, '在线会话', 'SESSQ001', 2, 4, 'Session', '/maintain/session', 'lucide-MonitorSmartphone', 60, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4105514175185293315, 4064546681641766957, '踢出用户', 'SESSD001', 3, 4, null, null, null, 3401, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001203, 4064546681591435264, '访问防护', 'GUARQ001', 2, 4, 'OpsAccess', '/maintain/access', 'lucide-ShieldAlert', 70, 0, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001214, 4900012000000001203, '保存防刷策略', 'GUARU001', 3, 4, null, null, null, 5, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001215, 4900012000000001203, '添加黑名单', 'GUARA001', 3, 4, null, null, null, 6, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001216, 4900012000000001203, '解除黑名单', 'GUARD001', 3, 4, null, null, null, 7, null, 1, 1, 0, 1, 1, NOW(), null, null);

-- 系统监控
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766933, null, '系统监控', null, 1, 4, null, 'monitor', 'lucide-Activity', 80, null, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001201, 4064546681641766933, '服务检查', 'OPSHQ001', 2, 4, 'OpsHealth', '/monitor/health', 'lucide-HeartPulse', 10, 0, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766943, 4064546681641766933, '主机监控', 'HOSTQ001', 2, 4, 'HostMonitoring', '/monitor/host', 'lucide-Monitor', 20, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766942, 4064546681641766933, '应用监控', null, 2, 4, 'ApplicationMonitoring', '/monitor/application', 'lucide-AppWindow', 30, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766926, 4064546681641766933, '接口监控', 'INTEQ001', 2, 4, 'Interface', '/monitor/interface', 'lucide-RadioTower', 40, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766927, 4064546681641766926, '导出接口列表', 'INTEE001', 3, 4, null, null, null, 2401, null, null, 1, 0, 1, 1, NOW(), null, null);

-- 日志中心
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001499, null, '日志中心', null, 1, 4, null, 'logs', 'lucide-ScrollText', 85, null, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091000, 4900012000000001499, '日志概览', 'LOGCQ001', 2, 4, 'LogOverview', '/logs/overview', 'lucide-LayoutDashboard', 1, 1, 0, 1, 0, 1, 1, NOW(), null, null);

-- 日志查询
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091091, 4900012000000001499, '日志查询', null, 1, 4, null, 'log-records', 'lucide-Search', 10, null, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766954, 4900012000000091091, '登录日志', 'LOGLQ001', 2, 4, 'LoginLog', '/monitor/login-log', 'lucide-LogIn', 10, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766955, 4064546681641766954, '导出登录日志', 'LOGLE001', 3, 4, null, null, null, 2301, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766938, 4900012000000091091, '操作日志', 'LOGOQ001', 2, 4, 'OperationLog', '/monitor/operation-log', 'lucide-MousePointerClick', 20, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766939, 4064546681641766938, '导出操作日志', 'LOGOE001', 3, 4, null, null, null, 2201, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766940, 4064546681641766938, '删除操作日志', 'LOGOD001', 3, 4, null, null, null, 2202, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766941, 4064546681641766938, '查询操作日志详情', 'LOGOQ002', 3, 4, null, null, null, 2203, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766934, 4900012000000091091, '接口日志', 'LOGIQ001', 2, 4, 'InterfaceLog', '/monitor/interface-log', 'lucide-ArrowLeftRight', 30, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766935, 4064546681641766934, '导出接口日志', 'LOGIE001', 3, 4, null, null, null, 2101, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766936, 4064546681641766934, '删除接口日志', 'LOGID001', 3, 4, null, null, null, 2102, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766937, 4064546681641766934, '查询接口日志详情', 'LOGIQ002', 3, 4, null, null, null, 2103, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091006, 4900012000000091091, '操作审计', 'LOGCQ005', 2, 4, 'LogAudit', '/logs/audit', 'lucide-ShieldCheck', 55, 1, 0, 1, 0, 1, 1, NOW(), null, null);

-- 异常与性能
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091092, 4900012000000001499, '异常与性能', null, 1, 4, null, 'log-diagnostics', 'lucide-Activity', 20, null, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091001, 4900012000000091092, '异常日志', 'LOGCQ002', 2, 4, 'LogErrors', '/logs/errors', 'lucide-Bug', 40, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091007, 4900012000000091001, '处理异常', 'LOGCU002', 3, 4, null, null, null, 55, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091008, 4900012000000091001, '查询异常聚合', 'LOGCQ006', 3, 4, null, null, null, 55, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091002, 4900012000000091092, '慢接口日志', 'LOGCQ003', 2, 4, 'LogSlow', '/logs/slow', 'lucide-Timer', 50, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091020, 4900012000000091092, '请求链路', 'LOGCQ012', 2, 4, 'LogTrace', '/logs/trace', 'lucide-Workflow', 57, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091021, 4900012000000091092, '慢 SQL', 'LOGCQ013', 2, 4, 'LogSql', '/logs/sql', 'lucide-Database', 58, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091010, 4900012000000001499, '告警管理', 'LOGCQ007', 2, 4, 'LogAlerts', '/logs/alerts', 'lucide-BellRing', 59, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091011, 4900012000000091010, '保存告警策略', 'LOGCU003', 3, 4, null, null, null, 61, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091012, 4900012000000091010, '查询告警历史', 'LOGCQ008', 3, 4, null, null, null, 62, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091003, 4900012000000001499, '日志管理', 'LOGCQ004', 2, 4, 'LogSettings', '/logs/settings', 'lucide-SlidersHorizontal', 60, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091004, 4900012000000091003, '保存日志策略', 'LOGCU001', 3, 4, null, null, null, 1, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091005, 4900012000000091003, '清理到期日志', 'LOGCD001', 3, 4, null, null, null, 2, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091013, 4900012000000091003, '查询日志补偿', 'LOGCQ009', 3, 4, null, null, null, 63, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091014, 4900012000000091003, '重试失败日志', 'LOGCU004', 3, 4, null, null, null, 64, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091015, 4900012000000091003, '查询日志归档', 'LOGCQ010', 3, 4, null, null, null, 65, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091022, 4900012000000091003, '日志节点监控', 'LOGCQ014', 3, 4, null, null, null, 65, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091023, 4900012000000091003, '查询归档历史', 'LOGCQ015', 3, 4, null, null, null, 65, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091024, 4900012000000091003, '校验归档文件', 'LOGCQ016', 3, 4, null, null, null, 65, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091025, 4900012000000091003, '恢复日志至历史表', 'LOGCU005', 3, 4, null, null, null, 65, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091026, 4900012000000091003, '隔离失败日志', 'LOGCD003', 3, 4, null, null, null, 65, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091016, 4900012000000091003, '下载日志归档', 'LOGCQ011', 3, 4, null, null, null, 66, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000091017, 4900012000000091003, '删除日志归档', 'LOGCD002', 3, 4, null, null, null, 67, 1, 0, 1, 0, 1, 1, NOW(), null, null);

-- 系统运维
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766944, null, '系统运维', null, 1, 4, null, 'maintain', 'lucide-ServerCog', 100, null, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001400, 4064546681641766944, '任务管理', 'TASKQ001', 2, 4, 'Opsjobs', '/maintain/jobs', 'lucide-ListChecks', 10, 0, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001403, 4900012000000001400, '重试任务', 'TASKU001', 3, 4, null, null, null, 3, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001202, 4064546681641766944, '数据库备份', 'BKUPQ001', 2, 4, 'OpsBackup', '/maintain/backup', 'lucide-DatabaseBackup', 20, 0, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001212, 4900012000000001202, '执行数据库备份', 'BKUPA001', 3, 4, null, null, null, 3, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4900012000000001213, 4900012000000001202, '校验备份文件', 'BKUPQ002', 3, 4, null, null, null, 4, null, 1, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766950, 4064546681641766944, '存储管理', 'FILEQ001', 2, 4, 'Storage', '/maintain/storage', 'lucide-HardDrive', 30, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766951, 4064546681641766950, '测试文件上传', 'FILEA002', 3, 4, null, null, null, 3201, null, null, 0, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766952, 4064546681641766950, '测试文件删除', 'FILED002', 3, 4, null, null, null, 3202, null, null, 0, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681645961220, 4064546681641766944, '全局缓存', 'CACHQ001', 2, 4, 'Cache', '/maintain/cache', 'lucide-Layers', 40, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681645961221, 4064546681645961220, '查看缓存详情', 'CACHQ002', 3, 4, null, null, null, 3301, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681645961222, 4064546681645961220, '删除缓存', 'CACHD001', 3, 4, null, null, null, 3302, null, null, 1, 0, 1, 1, NOW(), null, null);
-- 修订版本管理
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766945, 4064546681641766944, '版本维护', 'VERSQ001', 2, 4, 'Version', '/maintain/version', 'lucide-GitBranch', 50, 1, 0, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766946, 4064546681641766945, '查询版本详情', 'VERSQ002', 3, 4, null, null, null, 3101, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766947, 4064546681641766945, '新增版本', 'VERSA001', 3, 4, null, null, null, 3102, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766948, 4064546681641766945, '修改版本', 'VERSU001', 3, 4, null, null, null, 3103, null, null, 1, 0, 1, 1, NOW(), null, null);
INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766949, 4064546681641766945, '删除版本', 'VERSD001', 3, 4, null, null, null, 3104, null, null, 1, 0, 1, 1, NOW(), null, null);

INSERT INTO permission (ID, PID, PERM_NAME, PERM_CODE, PERM_TYPE, PERM_LEVEL, COMPONENT_NAME, ROUTER_PATH, ICON, SORT, CACHEABLE, HIDDEN, ENABLED, DELETED, VERSION, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4064546681641766953, 4064546681641766944, '接口文档', null, 2, 4, 'Swagger', '/maintain/swagger', 'lucide-Braces', 60, 1, 0, 1, 0, 1, 1, NOW(), null, null);

INSERT INTO resource_sync_lock (ID) VALUES (1);

INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (1, NULL, '系统参数', 1, NULL, NULL, 1, NULL, 1, 0, 1, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4045372812972523520, 1, '网站名称', 2, 'WEBSITE_NAME', '磨刀霍霍', 1, NULL, 1, 0, 1, 2, '2025-11-01 02:27:18', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4048619314918457344, 1, '接口指标统计局域网过滤开关', 2, 'INTERFACE_METRICS_FILTER_LOCAL', '0', 2, '接口指标统计是否过滤局域网，0代表不过滤，1代表过滤', 1, 0, 1, 2, '2025-11-10 01:27:44', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4067846986961780736, NULL, '文件上传白名单配置', 1, NULL, NULL, 2, NULL, 1, 0, 1, 2, '2026-01-02 02:51:38', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4067847098647707648, 4067846986961780736, 'jpg/jpeg', 2, 'FILE_UPLOAD_WHITE_LIST', 'image/jpeg', 99999, NULL, 1, 0, 1, 2, '2026-01-02 02:52:05', 2, '2026-01-13 00:30:10');
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4067847275978686464, 4067846986961780736, 'webp', 2, 'FILE_UPLOAD_WHITE_LIST', 'image/webp', 99999, NULL, 1, 0, 1, 2, '2026-01-02 02:52:47', 2, '2026-01-13 00:30:15');
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4067849090791112704, 4067846986961780736, 'png', 2, 'FILE_UPLOAD_WHITE_LIST', 'image/png', 99999, NULL, 1, 0, 1, 2, '2026-01-02 03:00:00', 2, '2026-01-13 00:30:21');
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4067851425026146304, 4067846986961780736, 'gif', 2, 'FILE_UPLOAD_WHITE_LIST', 'image/gif', 99999, NULL, 1, 0, 1, 2, '2026-01-02 03:09:16', 2, '2026-01-13 00:30:27');
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175185293312, NULL, '文件业务类型配置', 1, NULL, NULL, 4, NULL, 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175185293313, 4105514175185293312, '用户头像', 2, 'FILE_BUSINESS_TYPE_CONFIG', '0', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175185293314, 4105514175185293312, '分类封面图', 2, 'FILE_BUSINESS_TYPE_CONFIG', '11', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175185293323, 4105514175185293312, '主题封面图', 2, 'FILE_BUSINESS_TYPE_CONFIG', '12', 3, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175185293324, 4105514175185293312, '页面预览图', 2, 'FILE_BUSINESS_TYPE_CONFIG', '13', 4, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274338500618, 4105514175185293312, '评论插图', 2, 'FILE_BUSINESS_TYPE_CONFIG', '14', 5, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274342694934, 4105514175185293312, '文章封面图', 2, 'FILE_BUSINESS_TYPE_CONFIG', '15', 6, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4199000012345678000, 4105514175185293312, '文章正文', 2, 'FILE_BUSINESS_TYPE_CONFIG', '16', 7, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4199000012345678001, 4105514175185293312, '随笔图片', 2, 'FILE_BUSINESS_TYPE_CONFIG', '17', 8, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4199000012345678002, 4105514175185293312, '相册照片', 2, 'FILE_BUSINESS_TYPE_CONFIG', '18', 9, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4199000012345678003, 4105514175185293312, '文章自动保存', 2, 'FILE_BUSINESS_TYPE_CONFIG', '19', 10, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4045371267556048896, NULL, '是否启用配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-11-01 02:21:09', 2, '2025-11-04 01:13:03');
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4045371493033443328, 4045371267556048896, '启用', 2, 'COMMON_ENABLED_CONFIG', 'true', 1, NULL, 1, 0, 1, 2, '2025-11-01 02:22:03', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4045371573421473792, 4045371267556048896, '禁用', 2, 'COMMON_ENABLED_CONFIG', 'false', 2, NULL, 1, 0, 1, 2, '2025-11-01 02:22:22', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4046437630827560960, NULL, '请求方式配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-11-04 00:58:30', 2, '2025-11-04 01:13:11');
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4046437925066375168, 4046437630827560960, 'GET', 2, 'REQUEST_METHOD_CONFIG', 'GET', 1, NULL, 1, 0, 1, 2, '2025-11-04 00:59:40', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4046438079823609856, 4046437630827560960, 'POST', 2, 'REQUEST_METHOD_CONFIG', 'POST', 2, NULL, 1, 0, 1, 2, '2025-11-04 01:00:17', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4046438134177595392, 4046437630827560960, 'PUT', 2, 'REQUEST_METHOD_CONFIG', 'PUT', 3, NULL, 1, 0, 1, 2, '2025-11-04 01:00:30', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4046438194646876160, 4046437630827560960, 'DELETE', 2, 'REQUEST_METHOD_CONFIG', 'DELETE', 4, NULL, 1, 0, 1, 2, '2025-11-04 01:00:44', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4046441391092400128, NULL, '接口级别配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-11-04 01:13:26', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4046441524848754688, 4046441391092400128, '公共访问', 2, 'INTERFACE_LEVEL_CONFIG', '1', 1, NULL, 1, 0, 1, 2, '2025-11-04 01:13:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4046441587020922880, 4046441391092400128, '登录访问', 2, 'INTERFACE_LEVEL_CONFIG', '2', 2, NULL, 1, 0, 1, 2, '2025-11-04 01:14:13', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4046441681745084416, 4046441391092400128, '授权访问', 2, 'INTERFACE_LEVEL_CONFIG', '4', 3, NULL, 1, 0, 1, 2, '2025-11-04 01:14:36', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4046441761592049664, 4046441391092400128, '禁止访问', 2, 'INTERFACE_LEVEL_CONFIG', '8', 4, NULL, 1, 0, 1, 2, '2025-11-04 01:14:55', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4046441431336747008, NULL, '接口状态配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-11-04 01:13:36', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4046442173594337280, 4046441431336747008, '禁用', 2, 'INTERFACE_STATUS_CONFIG', '0', 1, NULL, 1, 0, 1, 2, '2025-11-04 01:16:33', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4046442233367363584, 4046441431336747008, '启用', 2, 'INTERFACE_STATUS_CONFIG', '1', 2, NULL, 1, 0, 1, 2, '2025-11-04 01:16:47', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4046442386560122880, 4046441431336747008, '默认', 2, 'INTERFACE_STATUS_CONFIG', '2', 3, NULL, 1, 0, 1, 2, '2025-11-04 01:17:24', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4047171248428417024, NULL, '请求结果配置', 1, NULL, NULL, 9999, '接口日志，操作日志管理使用', 1, 0, 1, 2, '2025-11-06 01:33:38', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4047171349418868736, 4047171248428417024, '成功', 2, 'LOG_EXEC_RESULT_CONFIG', 'true', 1, NULL, 1, 0, 1, 2, '2025-11-06 01:34:02', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4047171446324068352, 4047171248428417024, '失败', 2, 'LOG_EXEC_RESULT_CONFIG', 'false', 2, NULL, 1, 0, 1, 2, '2025-11-06 01:34:25', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4048938807523803136, NULL, '是否只显示菜单配置', 1, NULL, NULL, 9999, '权限管理', 1, 0, 1, 2, '2025-11-10 22:37:17', 2, '2025-11-10 22:37:27');
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4048986610849546240, 4048938807523803136, '是', 2, 'IS_ONLY_SHOW_MENU_CONFIG', 'true', 1, NULL, 1, 0, 1, 2, '2025-11-11 01:47:14', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4048986720065028096, 4048938807523803136, '否', 2, 'IS_ONLY_SHOW_MENU_CONFIG', 'false', 2, NULL, 1, 0, 1, 2, '2025-11-11 01:47:40', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4064554565263949824, NULL, '用户类型配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-12-24 00:48:44', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4064554887222919168, 4064554565263949824, '系统用户', 2, 'USER_TYPE_CONFIG', '0', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:50:00', 2, '2026-01-20 00:31:54');
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4064554958014382080, 4064554565263949824, '普通用户', 2, 'USER_TYPE_CONFIG', '1', 3, NULL, 1, 0, 1, 2, '2025-12-24 00:50:17', 2, '2026-01-20 00:32:03');
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4064555052583354368, 4064554565263949824, '管理员', 2, 'USER_TYPE_CONFIG', '2', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:50:40', 2, '2026-01-20 00:31:45');
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4064555132581314560, 4064554565263949824, '测试用户', 2, 'USER_TYPE_CONFIG', '3', 4, NULL, 1, 0, 1, 2, '2025-12-24 00:50:59', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4064555220900773888, 4064554565263949824, '临时用户', 2, 'USER_TYPE_CONFIG', '4', 5, NULL, 1, 0, 1, 2, '2025-12-24 00:51:20', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4064554626899247104, NULL, '用户状态配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4064555347526811648, 4064554626899247104, '正常', 2, 'USER_STATUS_CONFIG', '0', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4064555436970344448, 4064554626899247104, '禁用', 2, 'USER_STATUS_CONFIG', '1', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4064555519602327552, 4064554626899247104, '锁定', 2, 'USER_STATUS_CONFIG', '2', 3, NULL, 1, 0, 1, 2, '2025-12-24 00:52:31', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4074335925654519808, NULL, '登录渠道配置', 1, NULL, NULL, 9999, '用户列表查询', 1, 0, 1, 2, '2026-01-20 00:36:22', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4074336193746042880, 4074335925654519808, '移动端', 2, 'LOGIN_CHAN_CONFIG', '01', 1, NULL, 1, 0, 1, 2, '2026-01-20 00:37:26', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4074336292958109696, 4074335925654519808, 'PC端', 2, 'LOGIN_CHAN_CONFIG', '02', 2, NULL, 1, 0, 1, 2, '2026-01-20 00:37:49', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4074336003987341312, NULL, '登录方式配置', 1, NULL, NULL, 9999, '用户列表查询', 1, 0, 1, 2, '2026-01-20 00:36:40', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4074336458561814528, 4074336003987341312, '访客', 2, 'LOGIN_TYPE_CONFIG', '00', 1, NULL, 1, 0, 1, 2, '2026-01-20 00:38:29', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4074336570872692736, 4074336003987341312, '密码', 2, 'LOGIN_TYPE_CONFIG', '01', 2, NULL, 1, 0, 1, 2, '2026-01-20 00:38:56', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4074336628666007552, 4074336003987341312, 'QQ互信', 2, 'LOGIN_TYPE_CONFIG', '02', 3, NULL, 0, 0, 1, 2, '2026-01-20 00:39:09', 2, '2026-01-20 00:41:48');
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4074336707443425280, 4074336003987341312, '未知', 2, 'LOGIN_TYPE_CONFIG', '99', 4, NULL, 1, 0, 1, 2, '2026-01-20 00:39:28', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4064546681650155544, NULL, 'SEO收录配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4064546681650155545, 4064546681650155544, '关闭', 2, 'COMMON_SEO_SEARCH_CONFIG', '0', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4064546681650155546, 4064546681650155544, '开启', 2, 'COMMON_SEO_SEARCH_CONFIG', '1', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4064546681650155547, NULL, '前台显示配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4064546681650155548, 4064546681650155547, '隐藏', 2, 'COMMON_VISIBLE_CONFIG', '0', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4064546681650155549, 4064546681650155547, '显示', 2, 'COMMON_VISIBLE_CONFIG', '1', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274334306314, NULL, '友链SEO配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274334306315, 4152492274334306314, '禁用', 2, 'FRIEND_LINK_SEO_CONFIG', '0', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274334306316, 4152492274334306314, '启用', 2, 'FRIEND_LINK_SEO_CONFIG', '1', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274330112004, NULL, '友链健康检测配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274334306304, 4152492274330112004, '关闭', 2, 'FRIEND_LINK_CHECK_ENABLED_CONFIG', '0', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274334306305, 4152492274330112004, '开启', 2, 'FRIEND_LINK_CHECK_ENABLED_CONFIG', '1', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274334306306, NULL, '友链类型配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274334306307, 4152492274334306306, '开源伙伴', 2, 'FRIEND_LINK_TYPE_CONFIG', '1', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274334306308, 4152492274334306306, '特别推荐', 2, 'FRIEND_LINK_TYPE_CONFIG', '2', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274334306309, 4152492274334306306, '同行友站', 2, 'FRIEND_LINK_TYPE_CONFIG', '3', 3, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274334306310, NULL, '友链审核状态配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274334306311, 4152492274334306310, '审核中', 2, 'FRIEND_LINK_STATUS_CONFIG', '0', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274334306312, 4152492274334306310, '审核通过', 2, 'FRIEND_LINK_STATUS_CONFIG', '1', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274334306313, 4152492274334306310, '审核拒绝', 2, 'FRIEND_LINK_STATUS_CONFIG', '2', 3, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175185293327, NULL, '主题类型配置', 1, NULL, NULL, 9999, '主题管理', 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175185293328, 4105514175185293327, '电脑端', 2, 'THEME_TYPE_CONFIG', 'PC', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175185293329, 4105514175185293327, '移动端', 2, 'THEME_TYPE_CONFIG', 'MOBILE', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175185293330, NULL, '主题归属配置', 1, NULL, NULL, 9999, '主题管理', 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175185293331, 4105514175185293330, '系统主题', 2, 'THEME_OWNER_TYPE_CONFIG', 'SYSTEM', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175185293332, 4105514175185293330, '用户主题', 2, 'THEME_OWNER_TYPE_CONFIG', 'USER', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175189487616, NULL, '系统主题状态配置', 1, NULL, NULL, 9999, '主题管理', 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175189487617, 4105514175189487616, '默认主题', 2, 'THEME_SYSTEM_STATUS_CONFIG', 'true', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175189487618, 4105514175189487616, '普通主题', 2, 'THEME_SYSTEM_STATUS_CONFIG', 'false', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175189487619, NULL, '用户主题状态配置', 1, NULL, NULL, 9999, '主题管理', 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175189487620, 4105514175189487619, '已激活', 2, 'THEME_USER_STATUS_CONFIG', 'true', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175189487621, 4105514175189487619, '未激活', 2, 'THEME_USER_STATUS_CONFIG', 'false', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4131191417257070601, NULL, '页面展示模式配置', 1, NULL, NULL, 9999, '页面管理', 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4131191417257070602, 4131191417257070601, '顶部横幅', 2, 'PAGE_DISPLAY_MODE_CONFIG', 'BANNER', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4131191417257070603, 4131191417257070601, '全屏背景', 2, 'PAGE_DISPLAY_MODE_CONFIG', 'FULL', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4131191417257070698, 4131191417257070601, '精简横幅', 2, 'PAGE_DISPLAY_MODE_CONFIG', 'MINI', 3, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4131191417257070699, 4131191417257070601, '不展示', 2, 'PAGE_DISPLAY_MODE_CONFIG', 'NONE', 4, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4131191417257070609, NULL, '弹幕审核状态配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4131191417257070610, 4131191417257070609, '待审核', 2, 'BARRAGE_MESSAGE_AUDIT_STATUS_CONFIG', '0', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4131191417257070611, 4131191417257070609, '审核通过', 2, 'BARRAGE_MESSAGE_AUDIT_STATUS_CONFIG', '1', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4131191417257070612, 4131191417257070609, '审核拒绝', 2, 'BARRAGE_MESSAGE_AUDIT_STATUS_CONFIG', '2', 3, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4131191417257070613, 4131191417257070609, '待复核', 2, 'BARRAGE_MESSAGE_AUDIT_STATUS_CONFIG', '3', 4, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175189487645, NULL, '审核结果配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175189487646, 4105514175189487645, '审核通过', 2, 'AUDIT_STATUS_1_CONFIG', '1', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175189487647, 4105514175189487645, '审核拒绝', 2, 'AUDIT_STATUS_1_CONFIG', '2', 3, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175189487669, NULL, '自动审核场景配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175193681921, 4105514175189487669, '默认', 2, 'AUTO_AUDIT_SCENE_CONFIG', 'DEFAULT', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175193681922, 4105514175189487669, '留言', 2, 'AUTO_AUDIT_SCENE_CONFIG', 'BARRAGE', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274338500611, 4105514175189487669, '评论', 2, 'AUTO_AUDIT_SCENE_CONFIG', 'COMMENT', 3, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175189487670, NULL, '自动审核决策结果配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175189487672, 4105514175189487670, '通过', 2, 'AUTO_AUDIT_DECISION_CONFIG', 'PASS', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175189487673, 4105514175189487670, '更新', 2, 'AUTO_AUDIT_DECISION_CONFIG', 'MODIFY', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175189487674, 4105514175189487670, '拒绝', 2, 'AUTO_AUDIT_DECISION_CONFIG', 'REJECT', 3, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175193681920, 4105514175189487670, '复核', 2, 'AUTO_AUDIT_DECISION_CONFIG', 'MANUAL', 4, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175193681923, NULL, '敏感词状态配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175193681924, 4105514175193681923, '启用', 2, 'SENSITIVE_WORD_STATUS_CONFIG', '1', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4105514175193681925, 4105514175193681923, '禁用', 2, 'SENSITIVE_WORD_STATUS_CONFIG', '0', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274338500612, NULL, '评论状态配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274338500613, 4152492274338500612, '待审核', 2, 'COMMENT_STATUS_CONFIG', '0', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274338500614, 4152492274338500612, '审核通过', 2, 'COMMENT_STATUS_CONFIG', '1', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274338500615, 4152492274338500612, '审核拒绝', 2, 'COMMENT_STATUS_CONFIG', '2', 3, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274338500616, 4152492274338500612, '已删除', 2, 'COMMENT_STATUS_CONFIG', '3', 4, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274338500617, 4152492274338500612, '待复核', 2, 'COMMENT_STATUS_CONFIG', '4', 5, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274338500619, NULL, '评论类型配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274338500620, 4152492274338500619, '文章', 2, 'COMMENT_TYPE_CONFIG', '1', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274338500621, 4152492274338500619, '留言', 2, 'COMMENT_TYPE_CONFIG', '2', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274338500622, NULL, '评论级别配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274338500623, 4152492274338500622, '一级评论', 2, 'COMMENT_LEVEL_CONFIG', '1', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274338500624, 4152492274338500622, '回复评论', 2, 'COMMENT_LEVEL_CONFIG', '2', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274342694935, NULL, '文章分类配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274342694936, 4152492274342694935, '原创', 2, 'ARTICLE_TYPE_CONFIG', '1', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274342694937, 4152492274342694935, '转载', 2, 'ARTICLE_TYPE_CONFIG', '2', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889216, 4152492274342694935, '翻译', 2, 'ARTICLE_TYPE_CONFIG', '3', 3, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889217, NULL, '文章权限配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889218, 4152492274346889217, '公开', 2, 'ARTICLE_PERM_CONFIG', '1', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889219, 4152492274346889217, '登录可见', 2, 'ARTICLE_PERM_CONFIG', '2', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889220, 4152492274346889217, '仅作者可见', 2, 'ARTICLE_PERM_CONFIG', '3', 3, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889221, 4152492274346889217, '公众号验证', 2, 'ARTICLE_PERM_CONFIG', '4', 4, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889222, 4152492274346889217, '密码验证', 2, 'ARTICLE_PERM_CONFIG', '5', 5, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889223, 4152492274346889217, '付费阅读', 2, 'ARTICLE_PERM_CONFIG', '6', 6, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889224, 4152492274346889217, '指定用户可见', 2, 'ARTICLE_PERM_CONFIG', '7', 7, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889225, NULL, '文章封面类型配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889226, 4152492274346889225, '默认封面', 2, 'ARTICLE_COVER_IMAGE_CONFIG', '1', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889227, 4152492274346889225, '单封面', 2, 'ARTICLE_COVER_IMAGE_CONFIG', '2', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889228, 4152492274346889225, '多封面', 2, 'ARTICLE_COVER_IMAGE_CONFIG', '3', 3, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889229, 4152492274346889225, '标题生成', 2, 'ARTICLE_COVER_IMAGE_CONFIG', '4', 4, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889230, 4152492274346889225, '无封面', 2, 'ARTICLE_COVER_IMAGE_CONFIG', '5', 5, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889231, NULL, '文章状态配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889232, 4152492274346889231, '草稿', 2, 'ARTICLE_STATUS_CONFIG', '1', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889233, 4152492274346889231, '待审核', 2, 'ARTICLE_STATUS_CONFIG', '2', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889234, 4152492274346889231, '待发布', 2, 'ARTICLE_STATUS_CONFIG', '3', 3, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889235, 4152492274346889231, '审核未通过', 2, 'ARTICLE_STATUS_CONFIG', '4', 4, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889236, 4152492274346889231, '已发布', 2, 'ARTICLE_STATUS_CONFIG', '5', 5, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889237, 4152492274346889231, '已下线', 2, 'ARTICLE_STATUS_CONFIG', '91', 91, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889238, NULL, '文章删除状态配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889239, 4152492274346889238, '正常', 2, 'ARTICLE_DELETE_FLAG_CONFIG', '0', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889240, 4152492274346889238, '回收站', 2, 'ARTICLE_DELETE_FLAG_CONFIG', '1', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889241, 4152492274346889238, '已删除', 2, 'ARTICLE_DELETE_FLAG_CONFIG', '2', 3, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889242, NULL, '文章评论状态配置', 1, NULL, NULL, 9999, NULL, 1, 0, 1, 2, '2025-12-24 00:48:58', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889243, 4152492274346889242, '开启', 2, 'ARTICLE_COMMENT_FLAG_CONFIG', 'true', 2, NULL, 1, 0, 1, 2, '2025-12-24 00:51:50', NULL, NULL);
INSERT INTO `zblog`.`dict` (`ID`, `PID`, `DICT_NAME`, `DICT_TYPE`, `DICT_KEY`, `DICT_VALUE`, `DICT_SORT`, `DICT_DESC`, `ENABLED`, `DELETED`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4152492274346889244, 4152492274346889242, '关闭', 2, 'ARTICLE_COMMENT_FLAG_CONFIG', 'false', 1, NULL, 1, 0, 1, 2, '2025-12-24 00:52:11', NULL, NULL);

-- 历史修订记录，保留原始版本名称、排序及发布时间
INSERT INTO `version` (
    `ID`, `VERSION_NAME`, `UPDATE_CONTENT`, `PUBLISHED_TIME`, `SORT`, `VERSION`, `CREATE_USER`, `CREATE_TIME`
) VALUES
    (1, '1.0.0',
     '首个单体版本上线\n- 实现博客基础功能',
     '2021-03-21 04:54:39', 1, 1, 1, '2021-03-21 04:54:39'),
    (2, '1.1.0',
     '版本管理与个人中心\n- 新增版本刷新管理模块\n- 新增个人中心\n- 支持切换至阿里云存储',
     '2021-03-24 01:47:09', 2, 1, 1, '2021-03-24 01:47:09'),
    (3, '1.1.1',
     '页面展示与草稿修复\n- 优化页脚展示\n- 修复草稿保存问题\n- 修复评论数显示异常',
     '2021-03-25 01:03:13', 3, 1, 1, '2021-03-25 01:03:13'),
    (4, '1.1.2',
     '博客页面与主题管理\n- 优化博客前台页面\n- 后台新增主题管理，支持自定义页面展示内容',
     '2021-03-25 01:58:09', 4, 1, 1, '2021-03-25 01:58:09'),
    (5, '1.1.3',
     '编辑器功能增强\n- 优化 CKEditor 编辑器\n- 支持选择字体和字号\n- 支持导出 PDF\n- 支持自动保存',
     '2021-04-04 06:17:37', 5, 1, 1, '2021-04-04 06:17:37'),
    (6, '1.1.3.update1',
     '界面细节调整\n- 调整字典列表列宽\n- 调整博客前台字体大小',
     '2021-05-10 23:49:54', 6, 1, 1, '2021-05-10 23:49:54'),
    (7, '1.1.3.update2',
     '网站协议与 HTTPS\n- 更新网站协议\n- 增加 SSL 认证，网站切换至 HTTPS',
     '2021-05-11 02:21:37', 7, 1, 1, '2021-05-11 02:21:37'),
    (8, '1.1.3.update3',
     '主题管理调整\n- 下线主题管理功能\n- 删除 base 主题',
     '2021-05-11 02:21:52', 8, 1, 1, '2021-05-11 02:21:52'),
    (9, '2.0.0',
     '首个正式版本\n- 全面更新 1.x 版本的前端模板\n- 新增日志监控\n- 引入全局异常处理机制\n- 集成 SLF4J\n- 优化后端代码及排版，修复已知问题',
     '2021-05-25 02:43:21', 9, 1, 1, '2021-05-25 02:43:21'),
    (10, '3.0.0',
     '后端与部署架构升级\n- 优化后端功能\n- 使用 layuiadmin1.7_std 改进管理端页面\n- 将 CKEditor 4 升级至 CKEditor 5\n- 分离部署应用服务器与数据库服务器\n- 集成 Redis 缓存\n- 移除在线用户统计功能\n- 改用阿里云 SSL 证书',
     '2021-08-07 20:05:36', 10, 1, 1, '2021-08-07 20:05:36'),
    (11, '3.1.0',
     '文章缩略图与页面展示\n- 支持自动生成文章缩略图\n- 优化 Web 页面展示\n- 修复热门文章数量配置丢失问题',
     '2021-08-11 05:35:33', 11, 1, 1, '2021-08-11 05:35:33'),
    (12, '3.1.1',
     '工具集成与消息推送\n- 集成二维码生成工具和飞鸽快信 API\n- 新增 OMS 消息自动推送\n- 修复字典列表查询失败问题',
     '2021-08-19 18:13:15', 12, 1, 1, '2021-08-19 18:13:15'),
    (13, '3.1.2',
     '文章图片展示调整\n- 调整文章图片的展示方式\n- 关闭自动生成机制',
     '2021-06-10 00:02:58', 13, 1, 1, '2021-06-10 00:02:58'),
    (14, '3.2.0',
     '首页、监控与主题管理\n- 优化首页排版，提取公共模板\n- 新增服务器监控\n- 移除 OMS 相关代码\n- 优化字典管理\n- 新增网站主题管理，支持动态切换前端主题\n- 修复字典子表编辑和删除按钮失效问题',
     '2022-06-20 16:03:51', 14, 1, 1, '2022-06-20 16:03:51'),
    (15, '4.0.0',
     '前后端分离与项目开源\n- 完成前后端分离改造\n- 开源项目代码\n- 完成数据迁移',
     '2023-02-21 01:42:28', 15, 1, 1, '2023-02-21 01:42:28'),
    (16, '4.1.0',
     '弹幕墙与相册页面优化\n- 优化弹幕展示，屏蔽敏感词\n- 调整相册和说说页面排版\n- 修复已知问题',
     '2023-04-22 02:12:14', 16, 1, 1, '2023-04-22 02:12:14'),
    (17, '4.2.0',
     '项目结构与公共模块重构\n- 重构项目目录结构\n- 提取序号生成、消息推送、文件上传等公共模块，提升代码复用性和可维护性',
     '2023-07-12 20:21:15', 17, 1, 1, '2023-07-12 20:21:15');

INSERT INTO `i18n_message` (`code`, `locale`, `message`, `type`) VALUES
-- 公共错误码 >-->
('ADD_FAILED', 'zh-CN', '新增失败', 'common'),
('ADD_FAILED', 'en-US', 'Failed to add', 'common'),
('EDIT_FAILED', 'zh-CN', '修改失败', 'common'),
('EDIT_FAILED', 'en-US', 'Failed to update', 'common'),
('DELETE_FAILED', 'zh-CN', '删除失败', 'common'),
('DELETE_FAILED', 'en-US', 'Failed to delete', 'common'),
('EMAIL_SEND_ERROR', 'zh-CN', '邮件发送失败', 'common'),
('EMAIL_SEND_ERROR', 'en-US', 'Send email failed', 'common'),
('TECH_PARAM_MISS', 'zh-CN', '技术参数缺失', 'common'),
('TECH_PARAM_MISS', 'en-US', 'Required technical parameter missing', 'common'),
('TECH_PARAM_INVALID1', 'zh-CN', '参数异常[PE001]，请刷新页面后重试', 'common'),
('TECH_PARAM_INVALID1', 'en-US', 'Invalid parameter [PE001]. Please refresh the page and try again', 'common'),
('TECH_PARAM_INVALID2', 'zh-CN', '参数异常[PE002]，请刷新页面后重试', 'common'),
('TECH_PARAM_INVALID2', 'en-US', 'Invalid parameter [PE002]. Please refresh the page and try again', 'common'),
('TECH_PARAM_INVALID3', 'zh-CN', '参数异常[PE003]，请重新登录后再试', 'common'),
('TECH_PARAM_INVALID3', 'en-US', 'Invalid parameter [PE003]. Please log in again and try', 'common'),
('DATA_ENCRYPT_FAILED', 'zh-CN', '数据加密失败', 'common'),
('DATA_ENCRYPT_FAILED', 'en-US', 'Data encryption failed', 'common'),
('DATA_DECRYPT_FAILED', 'zh-CN', '数据解密失败', 'common'),
('DATA_DECRYPT_FAILED', 'en-US', 'Data decryption failed', 'common'),
('DATA_NOT_FOUND', 'zh-CN', '数据不存在，请刷新页面后重试', 'common'),
('DATA_NOT_FOUND', 'en-US', 'Data not found. Please refresh the page and try again', 'common'),
('NO_DATA_READ_PERMISSION', 'zh-CN', '您无权查看该数据', 'common'),
('NO_DATA_READ_PERMISSION', 'en-US', 'You do not have permission to view this data', 'common'),
('NO_DATA_EDIT_PERMISSION', 'zh-CN', '您无权编辑该数据', 'common'),
('NO_DATA_EDIT_PERMISSION', 'en-US', 'You do not have permission to edit this data', 'common'),
('NO_DATA_DELETE_PERMISSION', 'zh-CN', '您无权删除该数据', 'common'),
('NO_DATA_DELETE_PERMISSION', 'en-US', 'You do not have permission to delete this data', 'common'),
('PAGE_SIZE_EXCEEDED', 'zh-CN', '每页最多允许 {0} 条记录', 'common'),
('PAGE_SIZE_EXCEEDED', 'en-US', 'Page size cannot exceed {0}.', 'common'),
('CONFIG_VERSION_INVALID', 'zh-CN', '配置版本号不能小于 0', 'common'),
('CONFIG_VERSION_INVALID', 'en-US', 'Configuration version must be non-negative.', 'common'),
('PAGE_PARAM_MISSING', 'zh-CN', '请同时提供页码和每页条数', 'common'),
('PAGE_PARAM_MISSING', 'en-US', 'Page number and page size are required.', 'common'),
('PAGE_PARAM_INVALID', 'zh-CN', '页码和每页条数均须大于 0', 'common'),
('PAGE_PARAM_INVALID', 'en-US', 'Page number and page size must both be positive.', 'common'),
('LOCK_VERSION_FORBIDDEN', 'zh-CN', '新增时请勿传入版本号', 'common'),
('LOCK_VERSION_FORBIDDEN', 'en-US', 'Omit the version when creating a record.', 'common'),
('LOCK_VERSION_REQUIRED', 'zh-CN', '更新时必须提供版本号', 'common'),
('LOCK_VERSION_REQUIRED', 'en-US', 'A version is required when updating a record.', 'common'),
('LOCK_VERSION_INVALID', 'zh-CN', '版本号必须大于 0', 'common'),
('LOCK_VERSION_INVALID', 'en-US', 'The version must be positive.', 'common'),
('DATA_VERSION_CONFLICT', 'zh-CN', '数据已被其他人修改，请刷新后重新编辑', 'common'),
('DATA_VERSION_CONFLICT', 'en-US', 'This record has changed. Refresh and edit it again.', 'common'),
('SEQUENCE_SERVER_ERROR', 'zh-CN', '序号服务异常[A000]，请稍后再试', 'common'),
('SEQUENCE_SERVER_ERROR', 'en-US', 'Sequence server error [A000]', 'common'),
('PARAM_SORT_REQUIRED', 'zh-CN', '请输入排序值', 'common'),
('PARAM_SORT_REQUIRED', 'en-US', 'Please enter a sort value', 'common'),
('PARAM_SORT_MAX99999', 'zh-CN', '排序值不能超过 99999，请重新输入', 'common'),
('PARAM_SORT_MAX99999', 'en-US', 'Sort value cannot exceed 99999. please enter again', 'common'),
('PARAM_SORT_MIN0', 'zh-CN', '排序值不能小于 0，请重新输入', 'common'),
('PARAM_SORT_MIN0', 'en-US', 'Sort value cannot be less than 0. please enter again', 'common'),
('PARAM_SORT_MIN1', 'zh-CN', '排序值不能小于 1，请重新输入', 'common'),
('PARAM_SORT_MIN1', 'en-US', 'Sort value cannot be less than 1. please enter again', 'common'),
-- 校验相关 >-->
-- 用户相关
('USER_NOT_EXISTS', 'zh-CN', '用户不存在', 'common'),
('USER_NOT_EXISTS', 'en-US', 'User does not exist', 'common'),
('USER_USERNAME_REQUIRED', 'zh-CN', '用户名不能为空', 'common'),
('USER_USERNAME_REQUIRED', 'en-US', 'Username cannot be blank', 'common'),
('USER_USERNAME_EXISTS', 'zh-CN', '用户名已存在', 'common'),
('USER_USERNAME_EXISTS', 'en-US', 'Username already exist', 'common'),
('USER_USERNAME_PATTERN_INVALID', 'zh-CN', '用户名格式错误', 'common'),
('USER_USERNAME_PATTERN_INVALID', 'en-US', 'Username pattern is invalid', 'common'),
('USER_USERNAME_IMMUTABLE', 'zh-CN', '用户名禁止修改', 'common'),
('USER_USERNAME_IMMUTABLE', 'en-US', 'Username cannot be modified', 'common'),
('USER_EMAIL_REQUIRED', 'zh-CN', '邮箱不能为空', 'common'),
('USER_EMAIL_REQUIRED', 'en-US', 'Email cannot be blank', 'common'),
('USER_EMAIL_ALREADY_EXISTS', 'zh-CN', '邮箱已注册', 'common'),
('USER_EMAIL_ALREADY_EXISTS', 'en-US', 'Email already registered', 'common'),
('USER_EMAIL_PATTERN_INVALID', 'zh-CN', '邮箱格式错误', 'common'),
('USER_EMAIL_PATTERN_INVALID', 'en-US', 'Email pattern is invalid', 'common'),
('USER_USERTYPE_REQUIRED', 'zh-CN', '用户类型不能为空', 'common'),
('USER_USERTYPE_REQUIRED', 'en-US', 'UserType cannot be blank', 'common'),
('USER_USERSTATUS_REQUIRED', 'zh-CN', '用户状态不能为空', 'common'),
('USER_USERSTATUS_REQUIRED', 'en-US', 'UserStatus cannot be blank', 'common'),
('USER_NICKNAME_ALREADY_EXISTS', 'zh-CN', '用户昵称已存在', 'common'),
('USER_NICKNAME_ALREADY_EXISTS', 'en-US', 'Nickname already exist', 'common'),
('USER_EXPIRETIME_REQUIRED_WITH_TEMP', 'zh-CN', '临时用户账号有效期不能为空', 'common'),
('USER_EXPIRETIME_REQUIRED_WITH_TEMP', 'en-US', 'Temp user expireTime cannot be blank', 'common'),
('USER_NO_DATA_OPE_PERMISSION', 'zh-CN', '没有数据操作权限', 'common'),
('USER_NO_DATA_OPE_PERMISSION', 'en-US', 'You do not have permission to operate this user', 'common'),
('USER_NO_PERMISSION_TO_DELETE_SELF', 'zh-CN', '无法删除自己', 'common'),
('USER_NO_PERMISSION_TO_DELETE_SELF', 'en-US', 'Deleting your own account is not allowed', 'common'),
-- 用户中心相关
('USERCENTER_OLD_PASSWORD_REQUIRED', 'zh-CN', '原密码不能为空', 'common'),
('USERCENTER_OLD_PASSWORD_REQUIRED', 'en-US', 'Current password is required', 'common'),
('USERCENTER_NEW_PASSWORD_REQUIRED', 'zh-CN', '新密码不能为空', 'common'),
('USERCENTER_NEW_PASSWORD_REQUIRED', 'en-US', 'New password is required', 'common'),
('USERCENTER_CONFIRM_PASSWORD_REQUIRED', 'zh-CN', '确认密码不能为空', 'common'),
('USERCENTER_CONFIRM_PASSWORD_REQUIRED', 'en-US', 'Confirm password is required', 'common'),
('USERCENTER_NEW_PASSWORD_MISMATCH', 'zh-CN', '两次输入的新密码不一致', 'common'),
('USERCENTER_NEW_PASSWORD_MISMATCH', 'en-US', 'The new passwords do not match', 'common'),
('USERCENTER_PASSWORD_WITH_USER_MISS', 'zh-CN', '用户信息异常，请刷新页面后重试', 'common'),
('USERCENTER_PASSWORD_WITH_USER_MISS', 'en-US', 'User information is invalid. Please log in again and try', 'common'),
('USERCENTER_OLD_PASSWORD_MISMATCH', 'zh-CN', '原密码错误', 'common'),
('USERCENTER_OLD_PASSWORD_MISMATCH', 'en-US', 'Current password is incorrect', 'common'),
('USERCENTER_NEW_PASSWORD_SAMEWITHOLD', 'zh-CN', '新密码与原密码不能相同', 'common'),
('USERCENTER_NEW_PASSWORD_SAMEWITHOLD', 'en-US', 'New password cannot be the same as the current password', 'common'),
('USERCENTER_NEW_PASSWORD_CONTAIN_USER', 'zh-CN', '密码不能包含用户名', 'common'),
('USERCENTER_NEW_PASSWORD_CONTAIN_USER', 'en-US', 'Password cannot contain the username', 'common'),
('USERCENTER_NEW_PASSWORD_LOW_COMPLEXITY', 'zh-CN', '密码长度必须大于等于6位且小于等于20位，需要包含大写字母，小写字母，数字，特殊字符中的至少两种', 'common'),
('USERCENTER_NEW_PASSWORD_LOW_COMPLEXITY', 'en-US', 'Password must be 6-20 characters long and include at least two of the following: uppercase letters, lowercase letters, numbers, special characters', 'common'),
('USERCENTER_NEW_PASSWORD_SAMEWITHHIS', 'zh-CN', '新密码不能与最近{0}次密码重复', 'common'),
('USERCENTER_NEW_PASSWORD_SAMEWITHHIS', 'en-US', 'New password cannot be the same as the last {0} passwords', 'common'),
('USERCENTER_IMAGE_REQUIRED', 'zh-CN', '头像上传失败，请稍后再试', 'common'),
('USERCENTER_IMAGE_REQUIRED', 'en-US', 'Avatar upload failed, please refresh the page and try again', 'common'),
('USERCENTER_IMAGE_FILE_MISS', 'zh-CN', '头像上传失败，请稍后再试', 'common'),
('USERCENTER_IMAGE_FILE_MISS', 'en-US', 'Avatar upload failed, please refresh the page and try again', 'common'),
('USERCENTER_EMAIL_REQUIRED', 'zh-CN', '邮箱不能为空', 'common'),
('USERCENTER_EMAIL_REQUIRED', 'en-US', 'Email cannot be blank', 'common'),
('USERCENTER_EMAIL_CODE_REQUIRED', 'zh-CN', '邮箱验证码不能为空', 'common'),
('USERCENTER_EMAIL_CODE_REQUIRED', 'en-US', 'Email code cannot be blank', 'common'),
('USERCENTER_EMAIL_UUID_REQUIRED', 'zh-CN', '验证码获取失败，请稍后再试', 'common'),
('USERCENTER_EMAIL_UUID_REQUIRED', 'en-US', 'Failed to get email code. Please try again later', 'common'),
('USERCENTER_EMAIL_CODE_EXPIRED', 'zh-CN', '邮箱验证码已过期', 'common'),
('USERCENTER_EMAIL_CODE_EXPIRED', 'en-US', 'Email code has expired', 'common'),
('USERCENTER_EMAIL_CODE_INVALID', 'zh-CN', '邮箱验证码不正确', 'common'),
('USERCENTER_EMAIL_CODE_INVALID', 'en-US', 'Email code is incorrect', 'common'),
('USERCENTER_EMAIL_SAMEWITHOLD', 'zh-CN', '新邮箱不能与旧邮箱相同', 'common'),
('USERCENTER_EMAIL_SAMEWITHOLD', 'en-US', 'New email cannot be the same as the old email', 'common'),
('USERCENTER_EMAIL_PATTERN_INVALID', 'zh-CN', '邮箱格式不正确', 'common'),
('USERCENTER_EMAIL_PATTERN_INVALID', 'en-US', 'Email pattern is invalid', 'common'),
('USERCENTER_EMAIL_EXISTS', 'zh-CN', '邮箱已被其他账号绑定', 'common'),
('USERCENTER_EMAIL_EXISTS', 'en-US', 'This email is already linked to another account', 'common'),
('USERCENTER_PROFILE_NICKNAME_REQUIRED', 'zh-CN', '用户昵称不能为空', 'common'),
('USERCENTER_PROFILE_NICKNAME_REQUIRED', 'en-US', 'Nickname cannot be blank', 'common'),
('USERCENTER_PROFILE_NICKNAME_EXISTS', 'zh-CN', '昵称已存在，请换一个', 'common'),
('USERCENTER_PROFILE_NICKNAME_EXISTS', 'en-US', 'Nickname already exists, please choose another', 'common'),
('USERCENTER_PROFILE_GENDER_REQUIRED', 'zh-CN', '用户性别不能为空', 'common'),
('USERCENTER_PROFILE_GENDER_REQUIRED', 'en-US', 'Gender cannot be empty', 'common'),
('USERCENTER_PROFILE_GENDER_INVALID', 'zh-CN', '用户性别不合法', 'common'),
('USERCENTER_PROFILE_GENDER_INVALID', 'en-US', 'Invalid gender value', 'common'),
('USERCENTER_PASSWORD_FAILED', 'zh-CN', '密码修改失败', 'common'),
('USERCENTER_PASSWORD_FAILED', 'en-US', 'Failed to update password', 'common'),
('USERCENTER_IMAGE_FAILED', 'zh-CN', '头像修改失败', 'common'),
('USERCENTER_IMAGE_FAILED', 'en-US', 'Failed to update image', 'common'),
('USERCENTER_EMAIL_FAILED', 'zh-CN', '邮箱修改失败', 'common'),
('USERCENTER_EMAIL_FAILED', 'en-US', 'Failed to update email', 'common'),
('USERCENTER_PROFILE_FAILED', 'zh-CN', '信息修改失败', 'common'),
('USERCENTER_PROFILE_FAILED', 'en-US', 'Failed to update profile information', 'common'),
('USERCENTER_WECHAT_ACCOUNT_NAME_REQUIRED', 'zh-CN', '微信公众号名称不能为空', 'common'),
('USERCENTER_WECHAT_ACCOUNT_NAME_REQUIRED', 'en-US', 'TODO', 'common'),
('USERCENTER_WECHAT_APP_ID_REQUIRED', 'zh-CN', '微信公众号AppID不能为空', 'common'),
('USERCENTER_WECHAT_APP_ID_REQUIRED', 'en-US', 'TODO', 'common'),
('USERCENTER_WECHAT_APP_SECRET_REQUIRED', 'zh-CN', '微信公众号AppSecret密文不能为空', 'common'),
('USERCENTER_WECHAT_APP_SECRET_REQUIRED', 'en-US', 'TODO', 'common'),
('USERCENTER_WECHAT_ENABLED_REQUIRED', 'zh-CN', '是否启用不能为空', 'common'),
('USERCENTER_WECHAT_ENABLED_REQUIRED', 'en-US', 'TODO', 'common'),
-- 角色相关
('ROLE_ROLENAME_REQUIRED', 'zh-CN', '角色名称不能为空', 'common'),
('ROLE_ROLENAME_REQUIRED', 'en-US', 'RoleName cannot be blank', 'common'),
('ROLE_ROLENAME_EXISTS', 'zh-CN', '角色名称已存在', 'common'),
('ROLE_ROLENAME_EXISTS', 'en-US', 'RoleName already exist', 'common'),
('ROLE_ROLECODE_REQUIRED', 'zh-CN', '角色编码不能为空', 'common'),
('ROLE_ROLECODE_REQUIRED', 'en-US', 'RoleCode cannot be blank', 'common'),
('ROLE_ROLECODE_EXISTS', 'zh-CN', '角色编码已存在', 'common'),
('ROLE_ROLECODE_EXISTS', 'en-US', 'RoleCode already exist', 'common'),
('ROLE_ROLECODE_PATTERN_INVALID', 'zh-CN', '角色编码格式不正确', 'common'),
('ROLE_ROLECODE_PATTERN_INVALID', 'en-US', 'RoleCode pattern is invalid', 'common'),
('ROLE_ROLECODE_DISABLED', 'zh-CN', '角色编码不可用', 'common'),
('ROLE_ROLECODE_DISABLED', 'en-US', 'RoleCode is disabled', 'common'),
('ROLE_ENABLED_REQUIRED', 'zh-CN', '角色状态不能为空', 'common'),
('ROLE_ENABLED_REQUIRED', 'en-US', 'Role status cannot be blank', 'common'),
('ROLE_DELETE_WITH_USER', 'zh-CN', '角色已与用户关联，请解除关联后再试', 'common'),
('ROLE_DELETE_WITH_USER', 'en-US', 'Role is associated with users. please unbind before deletion', 'common'),
-- 权限相关
('PERM_NAME_REQUIRED', 'zh-CN', '权限名称不能为空', 'common'),
('PERM_NAME_REQUIRED', 'en-US', 'Permission name cannot be blank', 'common'),
('PERM_TYPE_REQUIRED', 'zh-CN', '权限类型不能为空', 'common'),
('PERM_TYPE_REQUIRED', 'en-US', 'Permission type cannot be blank', 'common'),
('PERM_LEVEL_REQUIRED', 'zh-CN', '权限等级不能为空', 'common'),
('PERM_LEVEL_REQUIRED', 'en-US', 'Permission level cannot be blank', 'common'),
('PERM_ENABLED_REQUIRED', 'zh-CN', '权限状态不能为空', 'common'),
('PERM_ENABLED_REQUIRED', 'en-US', 'Permission status cannot be blank', 'common'),
('PERM_HIDDEN_REQUIRED', 'zh-CN', '菜单可见不能为空', 'common'),
('PERM_HIDDEN_REQUIRED', 'en-US', 'Permission hidden cannot be blank', 'common'),
('PERM_CACHEABLE_REQUIRED', 'zh-CN', '菜单缓存不能为空', 'common'),
('PERM_CACHEABLE_REQUIRED', 'en-US', 'Permission cacheable cannot be blank', 'common'),
('PERM_ROUTERPATH_REQUIRED', 'zh-CN', '路由地址不能为空', 'common'),
('PERM_ROUTERPATH_REQUIRED', 'en-US', 'Permission routerPath cannot be blank', 'common'),
('PERM_ROUTERPATH_PATTERN_INVALID', 'zh-CN', '路由地址格式不正确', 'common'),
('PERM_ROUTERPATH_PATTERN_INVALID', 'en-US', 'Permission routerPath is invalid', 'common'),
('PERM_ROUTERPATH_EXISTS', 'zh-CN', '路由地址已存在', 'common'),
('PERM_ROUTERPATH_EXISTS', 'en-US', 'Permission routerPath already exist', 'common'),
('PERM_LINKPATH_REQUIRED', 'zh-CN', '权限外链地址不能为空', 'common'),
('PERM_LINKPATH_REQUIRED', 'en-US', 'Permission linkPath cannot be blank', 'common'),
('PERM_LINKPATH_PATTERN_INVALID', 'zh-CN', '外链地址格式不正确', 'common'),
('PERM_LINKPATH_PATTERN_INVALID', 'en-US', 'Permission linkPath is invalid', 'common'),
('PERM_PERMCODE_REQUIRED', 'zh-CN', '权限编码不能为空', 'common'),
('PERM_PERMCODE_REQUIRED', 'en-US', 'Permission permCode cannot be blank', 'common'),
('PERM_PERMCODE_EXISTS', 'zh-CN', '权限编码已存在', 'common'),
('PERM_PERMCODE_EXISTS', 'en-US', 'Permission permCode exist', 'common'),
('PERM_COMPONENTNAME_REQUIRED', 'zh-CN', '权限组件名称不能为空', 'common'),
('PERM_COMPONENTNAME_REQUIRED', 'en-US', 'Permission componentName cannot be blank', 'common'),
('PERM_COMPONENTNAME_EXISTS', 'zh-CN', '权限组件名称已存在', 'common'),
('PERM_COMPONENTNAME_EXISTS', 'en-US', 'Permission component name already exists', 'common'),
('PERM_DIR_PARENT', 'zh-CN', '目录的上级只能是目录', 'common'),
('PERM_DIR_PARENT', 'en-US', 'Parent of a directory must be a directory', 'common'),
('PERM_LINK_PARENT', 'zh-CN', '外链的上级只能是目录', 'common'),
('PERM_LINK_PARENT', 'en-US', 'Parent of a link must be a directory', 'common'),
('PERM_MENU_PARENT', 'zh-CN', '菜单的上级只能是目录', 'common'),
('PERM_MENU_PARENT', 'en-US', 'Parent of a menu must be a directory', 'common'),
('PERM_BTN_PARENT', 'zh-CN', '按钮的上级只能是目录或菜单', 'common'),
('PERM_BTN_PARENT', 'en-US', 'Parent of a button must be a directory or menu', 'common'),
('PERM_PARENT_NOT_EXISTS', 'zh-CN', '上级权限不存在，请刷新页面后重试', 'common'),
('PERM_PARENT_NOT_EXISTS', 'en-US', 'Parent permission does not exist. Please refresh the page and try again', 'common'),
('PERM_PERMTYPE_EDIT_DISABLED', 'zh-CN', '权限类型不允许编辑', 'common'),
('PERM_PERMTYPE_EDIT_DISABLED', 'en-US', 'Permission permType not allowed edit', 'common'),
('PERM_DELETE_WITH_CHILDREN', 'zh-CN', '该权限存在子节点，无法被删除，请先删除子节点', 'common'),
('PERM_DELETE_WITH_CHILDREN', 'en-US', 'Cannot delete permission because it has child nodes. Please remove the child nodes first', 'common'),
-- 字典相关
('DICT_DICTNAME_REQUIRED', 'zh-CN', '字典名称不能为空', 'common'),
('DICT_DICTNAME_REQUIRED', 'en-US', 'Dict name cannot be blank', 'common'),
('DICT_DICTKEY_REQUIRED', 'zh-CN', '字典KEY不能为空', 'common'),
('DICT_DICTKEY_REQUIRED', 'en-US', 'Dict key cannot be blank', 'common'),
('DICT_ENABLED_REQUIRED', 'zh-CN', '字典状态不能为空', 'common'),
('DICT_ENABLED_REQUIRED', 'en-US', 'Dict status cannot be blank', 'common'),
('DICT_PARENT_NOT_EXISTS', 'zh-CN', '上级字典不存在，请刷新页面后重试', 'common'),
('DICT_PARENT_NOT_EXISTS', 'en-US', 'Parent dict does not exist. Please refresh the page and try again', 'common'),
('DICT_PARENT_TYPE_INVALID', 'zh-CN', '上级字典类型不正确，请刷新页面后重试', 'common'),
('DICT_PARENT_TYPE_INVALID', 'en-US', 'Parent dict type is invalid. Please refresh the page and try again', 'common'),
('DICT_DELETE_WITH_CHILDREN', 'zh-CN', '该字典存在子节点，无法被删除', 'common'),
('DICT_DELETE_WITH_CHILDREN', 'en-US', 'Cannot delete dict with child nodes', 'common'),
-- 版本相关
('VERSION_NAME_REQUIRED', 'zh-CN', '版本名称不能为空', 'common'),
('VERSION_NAME_REQUIRED', 'en-US', 'Version name cannot be blank', 'common'),
('VERSION_UPDATE_CONTENT_REQUIRED', 'zh-CN', '修订内容不能为空', 'common'),
('VERSION_UPDATE_CONTENT_REQUIRED', 'en-US', 'Update content cannot be blank', 'common'),
('VERSION_STALE', 'zh-CN', '版本已变更或仍处于发布状态，请刷新后重试', 'common'),
('VERSION_STALE', 'en-US', 'Version changed or still published. Refresh and try again.', 'common'),
('VERSION_NAME_EXISTS', 'zh-CN', '版本已存在', 'common'),
('VERSION_NAME_EXISTS', 'en-US', 'Version already exist', 'common'),
-- 存储相关
('FILE_NOT_EXISTS', 'zh-CN', '文件不存在或已被删除', 'common'),
('FILE_NOT_EXISTS', 'en-US', 'The file does not exist or has already been deleted', 'common'),
('FILE_UPLOAD_WITHOUT_FILE', 'zh-CN', '上传失败，待上传文件列表为空', 'common'),
('FILE_UPLOAD_WITHOUT_FILE', 'en-US', 'Upload failed: no files selected for upload', 'common'),
('FILE_UPLOAD_SWITCH_OFF', 'zh-CN', '上传失败，文件上传未启用', 'common'),
('FILE_UPLOAD_SWITCH_OFF', 'en-US', 'Upload failed: file upload is disabled', 'common'),
('FILE_UPLOAD_TYPE_NOT_SUPPORT', 'zh-CN', '上传失败，不支持的文件类型 {0}', 'common'),
('FILE_UPLOAD_TYPE_NOT_SUPPORT', 'en-US', 'Upload failed: unsupported file type {0}', 'common'),
('FILE_UPLOAD_IMAGE_INVALID', 'zh-CN', '上传失败，图片内容校验失败', 'common'),
('FILE_UPLOAD_IMAGE_INVALID', 'en-US', 'Upload failed: image content validation failed', 'common'),
('FILE_UPLOAD_IMAGE_RADIO_OVER_MAX', 'zh-CN', '上传失败，图片分辨率过大', 'common'),
('FILE_UPLOAD_IMAGE_RADIO_OVER_MAX', 'en-US', 'Upload failed: image resolution is too large', 'common'),
('FILE_UPLOAD_IMAGE_SIZE_OVER_MAX', 'zh-CN', '上传失败，文件大小不能超过 {0} kb', 'common'),
('FILE_UPLOAD_IMAGE_SIZE_OVER_MAX', 'en-US', 'Upload failed: file size must not exceed {0} KB', 'common'),
('FILE_UPLOAD_WITH_DB_FAILED', 'zh-CN', '上传失败，数据库异常，请稍后再试', 'common'),
('FILE_UPLOAD_WITH_DB_FAILED', 'en-US', 'Upload failed due to a database error. Please try again later', 'common'),
('FILE_DELETE_WITH_BUSINESS', 'zh-CN', '文件已关联业务数据，无法删除', 'common'),
('FILE_DELETE_WITH_BUSINESS', 'en-US', 'The file is associated with business data and cannot be deleted', 'common'),
-- 会话相关
('SESSION_FORBID_KICK_OUT_SELF', 'zh-CN', '无法踢出自己', 'common'),
('SESSION_FORBID_KICK_OUT_SELF', 'en-US', 'Can not kick out self', 'common'),
-- 网站配置
('WEBSITE_CONFIG_NAME_REQUIRED', 'zh-CN', '网站名称不能为空', 'common'),
('WEBSITE_CONFIG_NAME_REQUIRED', 'en-US', 'Website name cannot be blank', 'common'),
('WEBSITE_CONFIG_TITLE_REQUIRED', 'zh-CN', '网站标题不能为空', 'common'),
('WEBSITE_CONFIG_TITLE_REQUIRED', 'en-US', 'Website title cannot be blank', 'common'),
('WEBSITE_CONFIG_AUTHOR_NOT_EXISTS', 'zh-CN', '站长信息不存在，请重新填写', 'common'),
('WEBSITE_CONFIG_AUTHOR_NOT_EXISTS', 'en-US', 'Website author not exist', 'common'),
-- 网站链接
('WEBSITE_LINK_NAME_REQUIRED', 'zh-CN', '网站链接名称不能为空', 'common'),
('WEBSITE_LINK_NAME_REQUIRED', 'en-US', 'Website link name cannot be blank', 'common'),
('WEBSITE_LINK_TYPE_REQUIRED', 'zh-CN', '网站链接类型不能为空', 'common'),
('WEBSITE_LINK_TYPE_REQUIRED', 'en-US', 'Website link type cannot be blank', 'common'),
('WEBSITE_LINK_TYPE_EXISTS', 'zh-CN', '网站链接类型已存在', 'common'),
('WEBSITE_LINK_TYPE_EXISTS', 'en-US', 'Website link type exist', 'common'),
('WEBSITE_LINK_ENABLED_REQUIRED', 'zh-CN', '网站链接状态不能为空', 'common'),
('WEBSITE_LINK_ENABLED_REQUIRED', 'en-US', 'Website link enabled cannot be blank', 'common'),
-- 友链
('FRIEND_LINK_EXISTS', 'zh-CN', '友链已存在', 'common'),
('FRIEND_LINK_EXISTS', 'en-US', 'Friend link exist', 'common'),
('FRIEND_LINK_URL_INVALID', 'zh-CN', '网站地址解析错误，请检查您的输入', 'common'),
('FRIEND_LINK_URL_INVALID', 'en-US', 'Friend link url invalid', 'common'),
('FRIEND_LINK_LOGO_INVALID', 'zh-CN', '网站封面地址解析错误，请检查您的输入', 'common'),
('FRIEND_LINK_LOGO_INVALID', 'en-US', 'Friend link logo invalid', 'common'),
('FRIEND_LINK_NAME_REQUIRED', 'zh-CN', '请填写网站名称', 'common'),
('FRIEND_LINK_NAME_REQUIRED', 'en-US', 'Friend link name cannot be blank', 'common'),
('FRIEND_LINK_URL_REQUIRED', 'zh-CN', '请填写网站链接', 'common'),
('FRIEND_LINK_URL_REQUIRED', 'en-US', 'Friend link url cannot be blank', 'common'),
('FRIEND_LINK_TYPE_REQUIRED', 'zh-CN', '请选择友链类型', 'common'),
('FRIEND_LINK_TYPE_REQUIRED', 'en-US', 'Friend link type cannot be blank', 'common'),
('FRIEND_LINK_VISIBLE_REQUIRED', 'zh-CN', '请选择友链是否展示', 'common'),
('FRIEND_LINK_VISIBLE_REQUIRED', 'en-US', 'Friend link visible cannot be blank', 'common'),
('FRIEND_LINK_FOLLOW_REQUIRED', 'zh-CN', '请选择友链是否开启SEO', 'common'),
('FRIEND_LINK_FOLLOW_REQUIRED', 'en-US', 'Friend link follow cannot be blank', 'common'),
('FRIEND_LINK_CHECK_REQUIRED', 'zh-CN', '请选择友链是否开启健康检测', 'common'),
('FRIEND_LINK_CHECK_REQUIRED', 'en-US', 'Friend link check cannot be blank', 'common'),
('FRIEND_LINK_STATUS_REQUIRED', 'zh-CN', '请选择友链审核状态', 'common'),
('FRIEND_LINK_STATUS_REQUIRED', 'en-US', 'Friend link status cannot be blank', 'common'),
('FRIEND_LINK_STATUS_INVALID', 'zh-CN', '友链已被审核，请勿重复操作', 'common'),
('FRIEND_LINK_STATUS_INVALID', 'en-US', 'Friend link status invalid', 'common'),
-- 页面
('PAGE_PAGENAME_REQUIRED', 'zh-CN', '页面名称不能为空', 'common'),
('PAGE_PAGENAME_REQUIRED', 'en-US', 'Page name cannot be blank', 'common'),
('PAGE_PAGELABEL_REQUIRED', 'zh-CN', '页面标签不能为空', 'common'),
('PAGE_PAGELABEL_REQUIRED', 'en-US', 'Page label cannot be blank', 'common'),
('PAGE_DISPLAYMODE_REQUIRED', 'zh-CN', '页面展示模式不能为空', 'common'),
('PAGE_DISPLAYMODE_REQUIRED', 'en-US', 'Page displayMode cannot be blank', 'common'),
('PAGE_PAGELABEL_EXISTS', 'zh-CN', '页面标签已存在', 'common'),
('PAGE_PAGELABEL_EXISTS', 'en-US', 'Page label exist', 'common'),
-- 主题
('THEME_THEMENAME_REQUIRED', 'zh-CN', '主题名称不能为空', 'common'),
('THEME_THEMENAME_REQUIRED', 'en-US', 'Theme name cannot be blank', 'common'),
('THEME_THEMENAME_EXISTS', 'zh-CN', '主题名称已存在', 'common'),
('THEME_THEMENAME_EXISTS', 'en-US', 'Theme name exist', 'common'),
('THEME_THEMETYPE_REQUIRED', 'zh-CN', '主题类型不能为空', 'common'),
('THEME_THEMETYPE_REQUIRED', 'en-US', 'Theme type cannot be blank', 'common'),
('THEME_PAGE_REQUIRED', 'zh-CN', '请上传页面预览图', 'common'),
('THEME_PAGE_REQUIRED', 'en-US', 'Theme page cannot be blank', 'common'),
('THEME_PAGEID_REQUIRED', 'zh-CN', '请选择页面', 'common'),
('THEME_PAGEID_REQUIRED', 'en-US', 'Theme pageId cannot be blank', 'common'),
('THEME_STATUS_REQUIRED', 'zh-CN', '主题状态不能为空', 'common'),
('THEME_STATUS_REQUIRED', 'en-US', 'Theme status cannot be blank', 'common'),
('THEME_ONLY_USER_THEME_STATUS', 'zh-CN', '只允许修改用户主题状态', 'common'),
('THEME_ONLY_USER_THEME_STATUS', 'en-US', 'Only user theme status can be modified', 'common'),
('THEME_ONLY_SYSTEM_THEME_STATUS', 'zh-CN', '只允许修改系统主题状态', 'common'),
('THEME_ONLY_SYSTEM_THEME_STATUS', 'en-US', 'Only system theme status can be modified', 'common'),
('THEME_ONLY_OWN_THEME', 'zh-CN', '只允许操作自己创建的主题', 'common'),
('THEME_ONLY_OWN_THEME', 'en-US', 'Only your own themes can be operated', 'common'),
('THEME_ONLY_USER_THEME_UPGRADE', 'zh-CN', '只允许升级用户主题', 'common'),
('THEME_ONLY_USER_THEME_UPGRADE', 'en-US', 'Only user themes can be upgraded', 'common'),
-- 评论表情
('COMMENT_IMAGE_NAME_REQUIRED', 'zh-CN', '表情名称不能为空', 'common'),
('COMMENT_IMAGE_NAME_REQUIRED', 'en-US', 'Comment image name cannot be blank', 'common'),
('COMMENT_IMAGE_NAME_INVALID', 'zh-CN', '表情名称格式不正确', 'common'),
('COMMENT_IMAGE_NAME_INVALID', 'en-US', 'Comment image name format is invalid', 'common'),
('COMMENT_IMAGE_URL_REQUIRED', 'zh-CN', '表情图片地址不能为空', 'common'),
('COMMENT_IMAGE_URL_REQUIRED', 'en-US', 'Comment image URL cannot be blank', 'common'),
('COMMENT_IMAGE_URL_INVALID', 'zh-CN', '表情图片地址格式不正确', 'common'),
('COMMENT_IMAGE_URL_INVALID', 'en-US', 'Comment image URL format is invalid', 'common'),
-- 弹幕
('BARRAGE_MESSAGE_STATUS_REQUIRED', 'zh-CN', '弹幕审核状态不能为空', 'common'),
('BARRAGE_MESSAGE_STATUS_REQUIRED', 'en-US', 'BarrageMessage audit status cannot be blank', 'common'),
('BARRAGE_MESSAGE_STATUS_INVALID', 'zh-CN', '弹幕已被审核，请刷新页面重试', 'common'),
('BARRAGE_MESSAGE_STATUS_INVALID', 'en-US', 'BarrageMessage audit status invalid', 'common'),
-- 敏感词
('SENSITIVE_WORD_REQUIRED', 'zh-CN', '请填写敏感词', 'common'),
('SENSITIVE_WORD_REQUIRED', 'en-US', 'SensitiveWord cannot be blank', 'common'),
('SENSITIVE_WORD_STATUS_REQUIRED', 'zh-CN', '敏感词状态不能为空', 'common'),
('SENSITIVE_WORD_STATUS_REQUIRED', 'en-US', 'SensitiveWord status cannot be blank', 'common'),
('SENSITIVE_WORD_EXISTS', 'zh-CN', '敏感词已存在', 'common'),
('SENSITIVE_WORD_EXISTS', 'en-US', 'SensitiveWord exist', 'common'),
-- 评论
('COMMENT_AUDIT_STATUS_REQUIRED', 'zh-CN', '请选择评论审核状态', 'common'),
('COMMENT_AUDIT_STATUS_REQUIRED', 'en-US', 'Comment audit status cannot be blank', 'common'),
('COMMENT_AUDIT_STATUS_INVALID', 'zh-CN', '评论已被审核，请勿重复操作', 'common'),
('COMMENT_AUDIT_STATUS_INVALID', 'en-US', 'Comment audit status invalid', 'common'),
-- 分类相关
-- =========================
('CATEGORY_NAME_REQUIRED', 'zh-CN', '分类名称不能为空', 'common'),
('CATEGORY_NAME_REQUIRED', 'en-US', 'Category name cannot be empty', 'common'),
('CATEGORY_SLUG_REQUIRED', 'zh-CN', '分类路径标识不能为空', 'common'),
('CATEGORY_SLUG_REQUIRED', 'en-US', 'Category slug cannot be empty', 'common'),
('CATEGORY_SEARCH_INDEX_REQUIRED', 'zh-CN', '搜索引擎收录设置不能为空', 'common'),
('CATEGORY_SEARCH_INDEX_REQUIRED', 'en-US', 'Search engine indexing setting cannot be empty', 'common'),
('CATEGORY_STATUS_REQUIRED', 'zh-CN', '分类状态不能为空', 'common'),
('CATEGORY_STATUS_REQUIRED', 'en-US', 'Category status cannot be empty', 'common'),
('CATEGORY_VISIBILITY_REQUIRED', 'zh-CN', '分类显示设置不能为空', 'common'),
('CATEGORY_VISIBILITY_REQUIRED', 'en-US', 'Category visibility setting cannot be empty', 'common'),
('CATEGORY_NAME_EXISTS', 'zh-CN', '分类名称已存在', 'common'),
('CATEGORY_NAME_EXISTS', 'en-US', 'Category name already exists', 'common'),
('CATEGORY_SLUG_EXISTS', 'zh-CN', '分类路径标识已存在', 'common'),
('CATEGORY_SLUG_EXISTS', 'en-US', 'Category slug already exists', 'common'),
('CATEGORY_HAS_CHILDREN', 'zh-CN', '存在子分类，无法删除，请先删除子分类', 'common'),
('CATEGORY_HAS_CHILDREN', 'en-US', 'Cannot delete a category that has child categories. Please delete the child categories first', 'common'),
('CATEGORY_HAS_ARTICLES', 'zh-CN', '分类下存在文章，无法删除，请先将文章迁移到其他分类', 'common'),
('CATEGORY_HAS_ARTICLES', 'en-US', 'Cannot delete a category that has articles. Please move the articles to another category first', 'common'),
('CATEGORY_PARENT_NOT_FOUND', 'zh-CN', '上级分类不存在', 'common'),
('CATEGORY_PARENT_NOT_FOUND', 'en-US', 'Parent category does not exist', 'common'),
('CATEGORY_PARENT_INVALID', 'zh-CN', '上级分类必须是一级分类', 'common'),
('CATEGORY_PARENT_INVALID', 'en-US', 'Parent category must be a top-level category', 'common'),
('CATEGORY_LEVEL_IMMUTABLE', 'zh-CN', '分类级别创建后不可修改', 'common'),
('CATEGORY_LEVEL_IMMUTABLE', 'en-US', 'Category level cannot be changed after creation', 'common'),
-- 标签
('TAG_NAME_REQUIRED', 'zh-CN', '标签名称不能为空', 'common'),
('TAG_NAME_REQUIRED', 'en-US', 'Tag name cannot be blank', 'common'),
('TAG_SLUG_REQUIRED', 'zh-CN', '标签路径标识不能为空', 'common'),
('TAG_SLUG_REQUIRED', 'en-US', 'Tag slug cannot be empty', 'common'),
('TAG_SEARCH_INDEX_REQUIRED', 'zh-CN', '搜索引擎收录设置不能为空', 'common'),
('TAG_SEARCH_INDEX_REQUIRED', 'en-US', 'Search engine indexing setting cannot be empty', 'common'),
('TAG_STATUS_REQUIRED', 'zh-CN', '标签状态不能为空', 'common'),
('TAG_STATUS_REQUIRED', 'en-US', 'Tag status cannot be blank', 'common'),
('TAG_NAME_EXISTS', 'zh-CN', '标签名称已存在', 'common'),
('TAG_NAME_EXISTS', 'en-US', 'Tag name already exists', 'common'),
('TAG_SLUG_EXISTS', 'zh-CN', '标签路径标识已存在', 'common'),
('TAG_SLUG_EXISTS', 'en-US', 'Tag slug already exists', 'common'),
('TAG_HAS_ARTICLES', 'zh-CN', '标签下存在文章，无法删除', 'common'),
('TAG_HAS_ARTICLES', 'en-US', 'Cannot delete a tag that has articles', 'common'),
-- 专栏
('COLUMN_NAME_REQUIRED', 'zh-CN', '请填写专栏名称', 'common'),
('COLUMN_NAME_REQUIRED', 'en-US', 'TODO', 'common'),
('COLUMN_SLUG_REQUIRED', 'zh-CN', '请填写专栏路径标识', 'common'),
('COLUMN_SLUG_REQUIRED', 'en-US', 'TODO', 'common'),
('COLUMN_SLUG_PATTERN_INVALID', 'zh-CN', '路径标识请使用小写字母、数字和中划线', 'common'),
('COLUMN_SLUG_PATTERN_INVALID', 'en-US', 'TODO', 'common'),
('COLUMN_VERSION_CONFLICT', 'zh-CN', '专栏已被其他人修改，请重新打开后再提交', 'common'),
('COLUMN_VERSION_CONFLICT', 'en-US', 'This column has changed. Reopen it before submitting again.', 'common'),
('COLUMN_NAME_EXISTS', 'zh-CN', '专栏名称已存在', 'common'),
('COLUMN_NAME_EXISTS', 'en-US', 'Column name already exists', 'common'),
('COLUMN_SLUG_EXISTS', 'zh-CN', '专栏路径标识已存在', 'common'),
('COLUMN_SLUG_EXISTS', 'en-US', 'Column slug already exists', 'common'),
('COLUMN_ARTICLE_REQUIRED', 'zh-CN', '启用专栏前请至少添加一篇文章', 'common'),
('COLUMN_ARTICLE_REQUIRED', 'en-US', 'Add an article before enabling this column', 'common'),
('COLUMN_ARTICLE_TITLE_REQUIRED', 'zh-CN', '请填写选文标题', 'common'),
('COLUMN_ARTICLE_TITLE_REQUIRED', 'en-US', 'TODO', 'common'),
('COLUMN_ARTICLE_TITLE_DUPLICATE', 'zh-CN', '选文标题重复', 'common'),
('COLUMN_ARTICLE_TITLE_DUPLICATE', 'en-US', 'TODO', 'common'),
('COLUMN_ARTICLE_INVALID', 'zh-CN', '部分文章已不可用，请移除后重试', 'common'),
('COLUMN_ARTICLE_INVALID', 'en-US', 'Remove unavailable articles and try again', 'common'),
('COLUMN_ARTICLE_DUPLICATE', 'zh-CN', '同一专栏不能重复添加文章', 'common'),
('COLUMN_ARTICLE_DUPLICATE', 'en-US', 'Duplicate articles in this column', 'common'),
-- 文章
('ARTICLE_QUERY_TAG_STATUS_EMPTY', 'zh-CN', '请选择文章状态标签', 'common'),
('ARTICLE_QUERY_TAG_STATUS_EMPTY', 'en-US', 'Article query param tagStatus cannot be blank', 'common'),
('ARTICLE_TITLE_REQUIRED', 'zh-CN', '文章标题不能为空', 'common'),
('ARTICLE_TITLE_REQUIRED', 'en-US', 'Article title cannot be blank', 'common'),
('ARTICLE_SLUG_REQUIRED', 'zh-CN', '文章路径标识不能为空', 'common'),
('ARTICLE_SLUG_REQUIRED', 'en-US', 'Article slug cannot be blank', 'common'),
('ARTICLE_SUMMARY_REQUIRED', 'zh-CN', '文章摘要不能为空', 'common'),
('ARTICLE_SUMMARY_REQUIRED', 'en-US', 'Article summary cannot be blank', 'common'),
('ARTICLE_PUBLISH_TIME_REQUIRED', 'zh-CN', '文章自动发布时间不允许为空', 'common'),
('ARTICLE_PUBLISH_TIME_REQUIRED', 'en-US', 'TODO', 'common'),
('ARTICLE_PUBLISH_TIME_INVALID', 'zh-CN', '文章自动发布时间格式错误', 'common'),
('ARTICLE_PUBLISH_TIME_INVALID', 'en-US', 'TODO', 'common'),
('ARTICLE_CATEGORY_ID_REQUIRED', 'zh-CN', '请选择文章分类', 'common'),
('ARTICLE_CATEGORY_ID_REQUIRED', 'en-US', 'Article categoryId cannot be blank', 'common'),
('ARTICLE_COMMENT_FLAG_REQUIRED', 'zh-CN', '请选择文章是否开启评论', 'common'),
('ARTICLE_COMMENT_FLAG_REQUIRED', 'en-US', 'Article commentFlag cannot be blank', 'common'),
('ARTICLE_TYPE_REQUIRED', 'zh-CN', '请选择文章类型', 'common'),
('ARTICLE_TYPE_REQUIRED', 'en-US', 'Article type cannot be blank', 'common'),
('ARTICLE_PERM_REQUIRED', 'zh-CN', '请选择文章权限', 'common'),
('ARTICLE_PERM_REQUIRED', 'en-US', 'Article perm cannot be blank', 'common'),
('ARTICLE_COVER_IMAGE_TYPE_REQUIRED', 'zh-CN', '文章封面类型不能为空', 'common'),
('ARTICLE_COVER_IMAGE_TYPE_REQUIRED', 'en-US', 'Article coverImageType cannot be blank', 'common'),
('ARTICLE_COVER_IMAGE_REQUIRED', 'zh-CN', '请上传文章封面', 'common'),
('ARTICLE_COVER_IMAGE_REQUIRED', 'en-US', 'Article coverImages cannot be blank', 'common'),
('ARTICLE_SOURCE_URL_REQUIRED', 'zh-CN', '请填写原文地址', 'common'),
('ARTICLE_SOURCE_URL_REQUIRED', 'en-US', 'Article sourceUrl cannot be blank', 'common'),
('ARTICLE_X_STATUS_INVALID', 'zh-CN', '文章状态异常，请刷新页面重试', 'common'),
('ARTICLE_X_STATUS_INVALID', 'en-US', 'TODO', 'common'),
('ARTICLE_SLUG_FORBIDDEN_EDIT', 'zh-CN', '文章 SLUG 不允许变更', 'common'),
('ARTICLE_SLUG_FORBIDDEN_EDIT', 'en-US', 'TODO', 'common'),
('ARTICLE_INIT_DRAFT_FAILED', 'zh-CN', '文章草稿初始化失败，请刷新页面重试', 'common'),
('ARTICLE_INIT_DRAFT_FAILED', 'en-US', 'TODO', 'common'),
('ARTICLE_COVER_IMAGE_OVER_MAX', 'zh-CN', '超过最大文章封面上传限制', 'common'),
('ARTICLE_COVER_IMAGE_OVER_MAX', 'en-US', 'Article cover image size over max', 'common'),
('ARTICLE_AUTO_PUBLISH_WITH_SELF', 'zh-CN', '私密文章不允许自动发布', 'common'),
('ARTICLE_AUTO_PUBLISH_WITH_SELF', 'en-US', 'TODO', 'common'),
('ARTICLE_PUBLISH_WECHAT_STATUS_ERROR', 'zh-CN', '只有已发布的文章才能同步到微信公众号', 'common'),
('ARTICLE_PUBLISH_WECHAT_STATUS_ERROR', 'en-US', 'TODO', 'common'),
('ARTICLE_PUBLISH_WECHAT_NOT_CONFIG', 'zh-CN', '请先前往个人用户中心配置微信公众号信息', 'common'),
('ARTICLE_PUBLISH_WECHAT_NOT_CONFIG', 'en-US', 'TODO', 'common'),
('ARTICLE_PUBLISH_WECHAT_FAILED', 'zh-CN', '发布微信公众号失败: {0}', 'common'),
('ARTICLE_PUBLISH_WECHAT_FAILED', 'en-US', 'TODO: {0}', 'common'),
('ARTICLE_CONTENT_UPLOAD_FAILED', 'zh-CN', '文章内容上传失败', 'common'),
('ARTICLE_CONTENT_UPLOAD_FAILED', 'en-US', 'TODO', 'common'),
('ARTICLE_CONTENT_UPLOAD_TYPE_NOT_SUPPORT', 'zh-CN', '不支持的文件格式：{0}', 'common'),
('ARTICLE_CONTENT_UPLOAD_TYPE_NOT_SUPPORT', 'en-US', 'TODO', 'common'),
('ARTICLE_WECHAT_COVER_IMAGE_REQUIRED', 'zh-CN', '请上传微信公众号文章封面', 'common'),
('ARTICLE_WECHAT_COVER_IMAGE_REQUIRED', 'en-US', 'TODO', 'common'),
('ARTICLE_WECHAT_COVER_IMAGE_NOT_EXISTS', 'zh-CN', '微信公众号文章封面上传失败，请重试', 'common'),
('ARTICLE_WECHAT_COVER_IMAGE_NOT_EXISTS', 'en-US', 'TODO', 'common'),
('ARTICLE_UPLOAD_WECHAT_COVER_IMAGE_FAILED', 'zh-CN', '上传文章封面素材失败，请稍后重试', 'common'),
('ARTICLE_UPLOAD_WECHAT_COVER_IMAGE_FAILED', 'en-US', 'TODO', 'common'),
('ARTICLE_WECHAT_ARTICLE_VERSION_REQUIRED', 'zh-CN', '请选择同步版本', 'common'),
('ARTICLE_WECHAT_ARTICLE_VERSION_REQUIRED', 'en-US', 'TODO', 'common'),
('ARTICLE_WECHAT_TITLE_REQUIRED', 'zh-CN', '请填写微信公众号文章标题', 'common'),
('ARTICLE_WECHAT_TITLE_REQUIRED', 'en-US', 'TODO', 'common'),
('ARTICLE_AUDIT_STATUS_REQUIRED', 'zh-CN', '文章审核状态不能为空', 'common'),
('ARTICLE_AUDIT_STATUS_REQUIRED', 'en-US', 'Article audit status cannot be blank', 'common'),
-- 门户
('PORTAL_BARRAGE_MESSAGE_CONTENT_REQUIRED', 'zh-CN', '请填写弹幕信息', 'common'),
('PORTAL_BARRAGE_MESSAGE_CONTENT_REQUIRED', 'en-US', 'BarrageMessage content cannot be blank', 'common'),
('PORTAL_BARRAGE_MESSAGE_RATE_LIMIT', 'zh-CN', '发送太频繁啦，请休息一下再发哦~', 'common'),
('PORTAL_BARRAGE_MESSAGE_RATE_LIMIT', 'en-US', 'You are sending barrage messages too frequently. Please wait a moment before sending another', 'common'),
('PORTAL_FRIEND_LINK_SWITCH_OFF', 'zh-CN', '友链申请开关已关闭，有问题请联系网站管理员', 'common'),
('PORTAL_FRIEND_LINK_SWITCH_OFF', 'en-US', 'FriendLink apply off', 'common'),
('PORTAL_FRIEND_LINK_NAME_REQUIRED', 'zh-CN', '请填写网站名称', 'common'),
('PORTAL_FRIEND_LINK_NAME_REQUIRED', 'en-US', 'FriendLink name required', 'common'),
('PORTAL_FRIEND_LINK_URL_REQUIRED', 'zh-CN', '请填写网站地址', 'common'),
('PORTAL_FRIEND_LINK_URL_REQUIRED', 'en-US', 'FriendLink url required', 'common'),
('PORTAL_FRIEND_LINK_LOGO_REQUIRED', 'zh-CN', '请填写网站封面', 'common'),
('PORTAL_FRIEND_LINK_LOGO_REQUIRED', 'en-US', 'FriendLink logo required', 'common'),
('PORTAL_FRIEND_LINK_DESCRIPTION_REQUIRED', 'zh-CN', '请填写网站简介', 'common'),
('PORTAL_FRIEND_LINK_DESCRIPTION_REQUIRED', 'en-US', 'FriendLink description off', 'common'),
('PORTAL_COMMENT_OBJECT_NOT_EXIST', 'zh-CN', '评论对象不存在', 'common'),
('PORTAL_COMMENT_OBJECT_NOT_EXIST', 'en-US', 'Comment object not exist', 'common'),
('PORTAL_COMMENT_PARENT_NOT_EXIST', 'zh-CN', '评论不存在或已被删除', 'common'),
('PORTAL_COMMENT_PARENT_NOT_EXIST', 'en-US', 'Parent comment not exist', 'common'),
('PORTAL_COMMENT_REPLY_NOT_EXIST', 'zh-CN', '回复的评论不存在或已被删除', 'common'),
('PORTAL_COMMENT_REPLY_NOT_EXIST', 'en-US', 'Reply comment not exist', 'common'),
('PORTAL_COMMENT_PARENT_LEVEL_INVALID', 'zh-CN', '回复层级错误，请稍后再试', 'common'),
('PORTAL_COMMENT_PARENT_LEVEL_INVALID', 'en-US', 'TODO', 'common'),
('PORTAL_COMMENT_OBJECT_INVALID', 'zh-CN', '回复评论无效，请稍后再试', 'common'),
('PORTAL_COMMENT_OBJECT_INVALID', 'en-US', 'TODO', 'common'),
('PORTAL_COMMENT_DELETE_PERM_ERROR', 'zh-CN', '只允许删除自己的评论', 'common'),
('PORTAL_COMMENT_DELETE_PERM_ERROR', 'en-US', 'TODO', 'common'),
('PORTAL_USER_INVALID', 'zh-CN', '身份信息异常，请稍后再试', 'common'),
('PORTAL_USER_INVALID', 'en-US', 'TODO', 'common'),
('PORTAL_NO_LOGIN', 'zh-CN', '请先登录', 'common'),
('PORTAL_NO_LOGIN', 'en-US', 'TODO', 'common');
INSERT INTO i18n_message (code, locale, message, type) VALUES
('ESSAY_CONFLICT', 'zh-CN', '随笔不存在或已修改，请刷新后重试', 'common'),
('ESSAY_CONFLICT', 'en-US', 'Essay unavailable or changed', 'common'),
('ESSAY_EMPTY', 'zh-CN', '请添加随笔内容或图片', 'common'),
('ESSAY_EMPTY', 'en-US', 'Add text or an image', 'common'),
('ESSAY_IMAGE_DUPLICATE', 'zh-CN', '请勿重复选择同一张配图', 'common'),
('ESSAY_IMAGE_DUPLICATE', 'en-US', 'Duplicate essay image', 'common'),
('ALBUM_CONFLICT', 'zh-CN', '相册不存在或已修改，请刷新后重试', 'common'),
('ALBUM_CONFLICT', 'en-US', 'Album unavailable or changed', 'common'),
('ALBUM_NAME_EXISTS', 'zh-CN', '相册名称已存在', 'common'),
('ALBUM_NAME_EXISTS', 'en-US', 'Album name already exists', 'common'),
('ALBUM_NOT_EMPTY', 'zh-CN', '请先移出照片并清空回收站', 'common'),
('ALBUM_NOT_EMPTY', 'en-US', 'Remove photos and empty the trash first', 'common'),
('ALBUM_ACTION_INVALID', 'zh-CN', '照片操作或参数无效', 'common'),
('ALBUM_ACTION_INVALID', 'en-US', 'Invalid photo operation', 'common'),
('ALBUM_PHOTO_CHANGED', 'zh-CN', '照片状态已改变，请刷新后重试', 'common'),
('ALBUM_PHOTO_CHANGED', 'en-US', 'Photo changed or unavailable', 'common'),
('CONTENT_IMAGE_INVALID', 'zh-CN', '图片格式、名称或大小不符合要求', 'common'),
('CONTENT_IMAGE_INVALID', 'en-US', 'Invalid image format, name or size', 'common'),
('CONTENT_IMAGE_UNAVAILABLE', 'zh-CN', '图片不存在或不可访问', 'common'),
('CONTENT_IMAGE_UNAVAILABLE', 'en-US', 'Image unavailable', 'common')
ON DUPLICATE KEY UPDATE message = VALUES(message);

INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4131191417257070613, '默认', 'default', 'BANNER', 0, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (3550262842852638720, '首页', 'home', 'FULL', 1, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (3550263063359782912, '分类', 'category', 'BANNER', 2, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (3550263198819024896, '标签', 'tag', 'BANNER', 3, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (3550263325503782912, '专栏', 'column', 'BANNER', 4, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (3550302122887086080, '文章', 'article', 'BANNER', 5, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (3550302704641245184, '文章列表', 'articles', 'BANNER', 6, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (3550303326471979008, '归档', 'archive', 'BANNER', 7, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (3550312241301553152, '相册', 'album', 'BANNER', 8, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (3550312375179542528, '说说', 'talk', 'BANNER', 9, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (3550320281232867328, '友链', 'link', 'BANNER', 10, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (3550320794401767424, '弹幕', 'barrage', 'FULL', 11, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (3560832866961063936, '个人中心', 'user', 'BANNER', 12, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (3562305820047704064, '404', '404', 'BANNER', 13, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (3562312827270070272, '文章不存在', 'article404', 'BANNER', 14, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (3570495375699615744, '统计', 'statistics', 'BANNER', 16, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4200000000000010000, '搜索', 'search', 'MINI', 17, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4200000000000010001, '关于本站', 'about', 'BANNER', 18, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4200000000000010002, '版权声明', 'copyright', 'NONE', 19, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4200000000000010003, '免责声明', 'disclaimer', 'NONE', 20, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4200000000000010004, '侵权联系', 'infringement', 'NONE', 21, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4200000000000010005, '随笔', 'journal', 'BANNER', 22, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO page (ID, PAGE_NAME, PAGE_LABEL, DISPLAY_MODE, PAGE_SORT, CREATE_USER, CREATE_TIME, UPDATE_USER, UPDATE_TIME) VALUES (4200000000000010006, '留言板', 'message', 'BANNER', 23, 1, '2021-06-10 00:02:58', NULL, NULL);

INSERT INTO theme (`ID`, `THEME_NAME`, `THEME_TYPE`, `OWNER_TYPE`, `OWNER_ID`, `IS_DEFAULT`, `IS_ACTIVE`, `PREVIEW_COVER`, `DESCRIPTION`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4136628987256373248, '默认_W', 'PC', 'SYSTEM', NULL, 1, 0, 'https://file.yiyucangji.com/common/theme/default/pc/4136904387865870336.jpg', 'WEB端系统内置主题', 1, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO theme (`ID`, `THEME_NAME`, `THEME_TYPE`, `OWNER_TYPE`, `OWNER_ID`, `IS_DEFAULT`, `IS_ACTIVE`, `PREVIEW_COVER`, `DESCRIPTION`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4136877934390542336, '默认_M', 'MOBILE', 'SYSTEM', NULL, 1, 0, 'https://file.yiyucangji.com/common/theme/default/mobile/4136914500836130816.jpg', '移动端系统内置主题', 1, 1, '2021-06-10 00:02:58', NULL, NULL);

INSERT INTO theme_page (`ID`, `THEME_ID`, `PAGE_ID`, `PAGE_COVER`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4136915938010202112, 4136628987256373248, 4131191417257070613, 'https://file.yiyucangji.com/common/theme/default/pc/4136904387865870336.jpg', 1, 1, '2021-06-10 00:02:58', NULL, NULL);
INSERT INTO theme_page (`ID`, `THEME_ID`, `PAGE_ID`, `PAGE_COVER`, `VERSION`, `CREATE_USER`, `CREATE_TIME`, `UPDATE_USER`, `UPDATE_TIME`) VALUES (4136915938010202113, 4136877934390542336, 4131191417257070613, 'https://file.yiyucangji.com/common/theme/default/mobile/4136914500836130816.jpg', 1, 1, '2021-06-10 00:02:58', NULL, NULL);

INSERT INTO website_config (ID, WEBSITE_NAME, WEBSITE_TITLE) VALUES (1, 'Z-BLOG', 'Z-BLOG');

INSERT INTO website_link_config (ID, LINK_NAME, LINK_TYPE, LINK_URL, LINK_ICON, SORT, ENABLED) VALUES (1, '网站前台地址', 'WEBSITE_PORTAL_URL', 'http://localhost:31943', NULL, 1, 1);
INSERT INTO website_link_config (ID, LINK_NAME, LINK_TYPE, LINK_URL, LINK_ICON, SORT, ENABLED) VALUES (2, '网站后台地址', 'WEBSITE_ADMIN_URL', 'http://localhost:31945', NULL, 2, 1);
INSERT INTO website_link_config (ID, LINK_NAME, LINK_TYPE, LINK_URL, LINK_ICON, SORT, ENABLED) VALUES (3, '网站文档', 'DOCUMENT', NULL, NULL, 3, 1);
INSERT INTO website_link_config (ID, LINK_NAME, LINK_TYPE, LINK_URL, LINK_ICON, SORT, ENABLED) VALUES (4, 'GitHub', 'GITHUB', NULL, NULL, 4, 1);
INSERT INTO website_link_config (ID, LINK_NAME, LINK_TYPE, LINK_URL, LINK_ICON, SORT, ENABLED) VALUES (5, 'Gitee', 'GITEE', NULL, NULL, 5, 1);
INSERT INTO website_link_config (ID, LINK_NAME, LINK_TYPE, LINK_URL, LINK_ICON, SORT, ENABLED) VALUES (6, '关于我', 'ABOUT_ME', NULL, NULL, 6, 1);
INSERT INTO website_link_config (ID, LINK_NAME, LINK_TYPE, LINK_URL, LINK_ICON, SORT, ENABLED) VALUES (7, 'Issue', 'ISSUE', NULL, NULL, 7, 1);

INSERT INTO `category` (`ID`,`PID`,`NAME`,`SLUG`,`IMAGE_URL`,`DESCRIPTION`,`SEO_TITLE`,`SEO_KEYWORDS`,`SEO_DESCRIPTION`,`SEO_SEARCH`,`VISIBLE`,`ENABLED`,`SORT`,`VERSION`,`CREATE_USER`,`CREATE_TIME`,`UPDATE_USER`,`UPDATE_TIME`) VALUES (4152492274342694913,0,'技术','technology',NULL,'技术开发与编程相关内容','技术','Java,Spring,数据库,中间件,前端','分享 Java、Spring、数据库、中间件及前端开发相关的技术文章。',1,1,1,10,1,1,NOW(),NULL,NULL);
INSERT INTO `category` (`ID`,`PID`,`NAME`,`SLUG`,`IMAGE_URL`,`DESCRIPTION`,`SEO_TITLE`,`SEO_KEYWORDS`,`SEO_DESCRIPTION`,`SEO_SEARCH`,`VISIBLE`,`ENABLED`,`SORT`,`VERSION`,`CREATE_USER`,`CREATE_TIME`,`UPDATE_USER`,`UPDATE_TIME`) VALUES (4152492274342694914,4152492274342694913,'Java','java',NULL,'Java 编程语言及相关开发技术','Java','Java,Java开发,JVM','Java 编程语言、JVM 及 Java 开发相关技术文章。',1,1,1,10,1,1,NOW(),NULL,NULL);
INSERT INTO `category` (`ID`,`PID`,`NAME`,`SLUG`,`IMAGE_URL`,`DESCRIPTION`,`SEO_TITLE`,`SEO_KEYWORDS`,`SEO_DESCRIPTION`,`SEO_SEARCH`,`VISIBLE`,`ENABLED`,`SORT`,`VERSION`,`CREATE_USER`,`CREATE_TIME`,`UPDATE_USER`,`UPDATE_TIME`) VALUES (4152492274342694915,4152492274342694913,'Spring','spring',NULL,'Spring 及 Spring Boot 相关技术','Spring','Spring,Spring Boot,Spring Cloud','Spring、Spring Boot 及相关生态技术文章。',1,1,1,20,1,1,NOW(),NULL,NULL);
INSERT INTO `category` (`ID`,`PID`,`NAME`,`SLUG`,`IMAGE_URL`,`DESCRIPTION`,`SEO_TITLE`,`SEO_KEYWORDS`,`SEO_DESCRIPTION`,`SEO_SEARCH`,`VISIBLE`,`ENABLED`,`SORT`,`VERSION`,`CREATE_USER`,`CREATE_TIME`,`UPDATE_USER`,`UPDATE_TIME`) VALUES (4152492274342694916,4152492274342694913,'数据库','database',NULL,'MySQL、Redis 及其他数据库相关内容','数据库','MySQL,Redis,数据库','MySQL、Redis 及数据库设计、优化相关技术文章。',1,1,1,30,1,1,NOW(),NULL,NULL);
INSERT INTO `category` (`ID`,`PID`,`NAME`,`SLUG`,`IMAGE_URL`,`DESCRIPTION`,`SEO_TITLE`,`SEO_KEYWORDS`,`SEO_DESCRIPTION`,`SEO_SEARCH`,`VISIBLE`,`ENABLED`,`SORT`,`VERSION`,`CREATE_USER`,`CREATE_TIME`,`UPDATE_USER`,`UPDATE_TIME`) VALUES (4152492274342694917,4152492274342694913,'中间件','middleware',NULL,'消息队列、缓存及其他中间件相关内容','中间件','中间件,Redis,消息队列','消息队列、缓存及其他中间件相关技术文章。',1,1,1,40,1,1,NOW(),NULL,NULL);
INSERT INTO `category` (`ID`,`PID`,`NAME`,`SLUG`,`IMAGE_URL`,`DESCRIPTION`,`SEO_TITLE`,`SEO_KEYWORDS`,`SEO_DESCRIPTION`,`SEO_SEARCH`,`VISIBLE`,`ENABLED`,`SORT`,`VERSION`,`CREATE_USER`,`CREATE_TIME`,`UPDATE_USER`,`UPDATE_TIME`) VALUES (4152492274342694918,4152492274342694913,'前端','frontend',NULL,'Vue、JavaScript、CSS 等前端开发内容','前端开发','Vue,JavaScript,CSS,前端','Vue、JavaScript、CSS 及前端工程化相关技术文章。',1,1,1,50,1,1,NOW(),NULL,NULL);
INSERT INTO `category` (`ID`,`PID`,`NAME`,`SLUG`,`IMAGE_URL`,`DESCRIPTION`,`SEO_TITLE`,`SEO_KEYWORDS`,`SEO_DESCRIPTION`,`SEO_SEARCH`,`VISIBLE`,`ENABLED`,`SORT`,`VERSION`,`CREATE_USER`,`CREATE_TIME`,`UPDATE_USER`,`UPDATE_TIME`) VALUES (4152492274342694919,0,'开发实践','development',NULL,'软件开发过程中的实践与经验','开发实践','软件开发,架构,性能优化,源码,开发工具','分享软件开发、架构设计、性能优化及工程实践经验。',1,1,1,20,1,1,NOW(),NULL,NULL);
INSERT INTO `category` (`ID`,`PID`,`NAME`,`SLUG`,`IMAGE_URL`,`DESCRIPTION`,`SEO_TITLE`,`SEO_KEYWORDS`,`SEO_DESCRIPTION`,`SEO_SEARCH`,`VISIBLE`,`ENABLED`,`SORT`,`VERSION`,`CREATE_USER`,`CREATE_TIME`,`UPDATE_USER`,`UPDATE_TIME`) VALUES (4152492274342694920,4152492274342694919,'架构设计','architecture',NULL,'系统架构设计及工程实践','架构设计','架构设计,系统架构,软件架构','系统架构、软件架构及工程设计相关内容。',1,1,1,10,1,1,NOW(),NULL,NULL);
INSERT INTO `category` (`ID`,`PID`,`NAME`,`SLUG`,`IMAGE_URL`,`DESCRIPTION`,`SEO_TITLE`,`SEO_KEYWORDS`,`SEO_DESCRIPTION`,`SEO_SEARCH`,`VISIBLE`,`ENABLED`,`SORT`,`VERSION`,`CREATE_USER`,`CREATE_TIME`,`UPDATE_USER`,`UPDATE_TIME`) VALUES (4152492274342694921,4152492274342694919,'性能优化','performance',NULL,'系统性能分析与优化实践','性能优化','性能优化,JVM,SQL,性能分析','Java、数据库及系统性能分析与优化相关内容。',1,1,1,20,1,1,NOW(),NULL,NULL);
INSERT INTO `category` (`ID`,`PID`,`NAME`,`SLUG`,`IMAGE_URL`,`DESCRIPTION`,`SEO_TITLE`,`SEO_KEYWORDS`,`SEO_DESCRIPTION`,`SEO_SEARCH`,`VISIBLE`,`ENABLED`,`SORT`,`VERSION`,`CREATE_USER`,`CREATE_TIME`,`UPDATE_USER`,`UPDATE_TIME`) VALUES (4152492274342694923,4152492274342694919,'源码阅读','source-code',NULL,'开源项目及技术框架源码分析','源码阅读','源码,源码分析,开源项目','开源项目、Java 框架及技术组件源码分析。',1,1,1,30,1,1,NOW(),NULL,NULL);
INSERT INTO `category` (`ID`,`PID`,`NAME`,`SLUG`,`IMAGE_URL`,`DESCRIPTION`,`SEO_TITLE`,`SEO_KEYWORDS`,`SEO_DESCRIPTION`,`SEO_SEARCH`,`VISIBLE`,`ENABLED`,`SORT`,`VERSION`,`CREATE_USER`,`CREATE_TIME`,`UPDATE_USER`,`UPDATE_TIME`) VALUES (4152492274342694924,4152492274342694919,'开发工具','development-tools',NULL,'开发过程中常用的工具及使用技巧','开发工具','IDEA,Git,Maven,JMeter,开发工具','IntelliJ IDEA、Git、Maven、JMeter 等开发工具使用经验。',1,1,1,40,1,1,NOW(),NULL,NULL);
INSERT INTO `category` (`ID`,`PID`,`NAME`,`SLUG`,`IMAGE_URL`,`DESCRIPTION`,`SEO_TITLE`,`SEO_KEYWORDS`,`SEO_DESCRIPTION`,`SEO_SEARCH`,`VISIBLE`,`ENABLED`,`SORT`,`VERSION`,`CREATE_USER`,`CREATE_TIME`,`UPDATE_USER`,`UPDATE_TIME`) VALUES (4152492274342694925,4152492274342694919,'测试与运维','testing-ops',NULL,'软件测试、部署及运维相关内容','测试与运维','测试,JMeter,运维,部署','软件测试、性能测试、部署及运维相关实践。',1,1,1,50,1,1,NOW(),NULL,NULL);
INSERT INTO `category` (`ID`,`PID`,`NAME`,`SLUG`,`IMAGE_URL`,`DESCRIPTION`,`SEO_TITLE`,`SEO_KEYWORDS`,`SEO_DESCRIPTION`,`SEO_SEARCH`,`VISIBLE`,`ENABLED`,`SORT`,`VERSION`,`CREATE_USER`,`CREATE_TIME`,`UPDATE_USER`,`UPDATE_TIME`) VALUES (4152492274342694926,0,'生活','life',NULL,'记录生活中的点滴与思考','生活','生活,随笔,旅行,摄影,读书','记录生活、旅行、摄影、读书及个人思考。',1,1,1,30,1,1,NOW(),NULL,NULL);
INSERT INTO `category` (`ID`,`PID`,`NAME`,`SLUG`,`IMAGE_URL`,`DESCRIPTION`,`SEO_TITLE`,`SEO_KEYWORDS`,`SEO_DESCRIPTION`,`SEO_SEARCH`,`VISIBLE`,`ENABLED`,`SORT`,`VERSION`,`CREATE_USER`,`CREATE_TIME`,`UPDATE_USER`,`UPDATE_TIME`) VALUES (4152492274342694927,4152492274342694926,'随笔','essays',NULL,'记录日常生活与个人思考','随笔','随笔,生活感悟,个人思考','记录日常生活、个人经历与思考。',1,1,1,10,1,1,NOW(),NULL,NULL);
INSERT INTO `category` (`ID`,`PID`,`NAME`,`SLUG`,`IMAGE_URL`,`DESCRIPTION`,`SEO_TITLE`,`SEO_KEYWORDS`,`SEO_DESCRIPTION`,`SEO_SEARCH`,`VISIBLE`,`ENABLED`,`SORT`,`VERSION`,`CREATE_USER`,`CREATE_TIME`,`UPDATE_USER`,`UPDATE_TIME`) VALUES (4152492274342694928,4152492274342694926,'旅行','travel',NULL,'旅行经历及沿途见闻','旅行','旅行,游记','记录旅行经历、沿途见闻及旅行感受。',1,1,1,20,1,1,NOW(),NULL,NULL);
INSERT INTO `category` (`ID`,`PID`,`NAME`,`SLUG`,`IMAGE_URL`,`DESCRIPTION`,`SEO_TITLE`,`SEO_KEYWORDS`,`SEO_DESCRIPTION`,`SEO_SEARCH`,`VISIBLE`,`ENABLED`,`SORT`,`VERSION`,`CREATE_USER`,`CREATE_TIME`,`UPDATE_USER`,`UPDATE_TIME`) VALUES (4152492274342694929,4152492274342694926,'摄影','photography',NULL,'摄影作品及摄影相关记录','摄影','摄影,照片,摄影作品','分享摄影作品及摄影相关记录。',1,1,1,30,1,1,NOW(),NULL,NULL);
INSERT INTO `category` (`ID`,`PID`,`NAME`,`SLUG`,`IMAGE_URL`,`DESCRIPTION`,`SEO_TITLE`,`SEO_KEYWORDS`,`SEO_DESCRIPTION`,`SEO_SEARCH`,`VISIBLE`,`ENABLED`,`SORT`,`VERSION`,`CREATE_USER`,`CREATE_TIME`,`UPDATE_USER`,`UPDATE_TIME`) VALUES (4152492274342694930,4152492274342694926,'读书','reading',NULL,'读书笔记及阅读分享','读书','读书,读书笔记,阅读','记录读书笔记、阅读心得及书籍推荐。',1,1,1,40,1,1,NOW(),NULL,NULL);
INSERT INTO `category` (`ID`,`PID`,`NAME`,`SLUG`,`IMAGE_URL`,`DESCRIPTION`,`SEO_TITLE`,`SEO_KEYWORDS`,`SEO_DESCRIPTION`,`SEO_SEARCH`,`VISIBLE`,`ENABLED`,`SORT`,`VERSION`,`CREATE_USER`,`CREATE_TIME`,`UPDATE_USER`,`UPDATE_TIME`) VALUES (4152492274342694931,0,'其他','other',NULL,'其他未归类的内容','其他','其他,杂谈','记录其他类型的文章及个人杂谈。',1,1,1,40,1,1,NOW(),NULL,NULL);
INSERT INTO `category` (`ID`,`PID`,`NAME`,`SLUG`,`IMAGE_URL`,`DESCRIPTION`,`SEO_TITLE`,`SEO_KEYWORDS`,`SEO_DESCRIPTION`,`SEO_SEARCH`,`VISIBLE`,`ENABLED`,`SORT`,`VERSION`,`CREATE_USER`,`CREATE_TIME`,`UPDATE_USER`,`UPDATE_TIME`) VALUES (4152492274342694932,4152492274342694931,'杂谈','misc',NULL,'其他主题的文章与随想','杂谈','杂谈,随想','记录其他主题的文章、随想及个人观点。',1,1,1,10,1,1,NOW(),NULL,NULL);

INSERT INTO `tag` (`ID`,`NAME`,`SLUG`,`SEO_TITLE`,`SEO_KEYWORDS`,`SEO_DESCRIPTION`,`SEO_SEARCH`,`ENABLED`,`VERSION`,`CREATE_USER`,`CREATE_TIME`) VALUES
    (1,'Java','java','Java技术文章','Java,后端,编程','Java开发相关技术文章',1,1,1,1,'2026-01-01 10:00:00'),
    (2,'Spring Boot','spring-boot','Spring Boot教程','SpringBoot,Java,框架','Spring Boot开发实战',1,1,1,1,'2026-01-01 10:00:00'),
    (3,'MySQL','mysql','MySQL数据库','MySQL,数据库,SQL','MySQL使用与优化',1,1,1,1,'2026-01-01 10:00:00'),
    (4,'Redis','redis','Redis缓存','Redis,缓存,NoSQL','Redis缓存实战',1,1,1,1,'2026-01-01 10:00:00'),
    (5,'Docker','docker','Docker容器技术','Docker,容器,DevOps','Docker部署与实践',1,1,1,1,'2026-01-01 10:00:00'),
    (6,'Kubernetes','kubernetes','K8s容器编排','Kubernetes,K8s,容器','Kubernetes实战指南',1,1,1,1,'2026-01-01 10:00:00'),
    (7,'Vue','vue','Vue前端框架','Vue,前端,JavaScript','Vue开发指南',1,1,1,1,'2026-01-01 10:00:00'),
    (8,'React','react','React前端框架','React,前端,JS','React开发实践',1,1,1,1,'2026-01-01 10:00:00'),
    (9,'JavaScript','javascript','JavaScript基础','JS,前端,编程','JavaScript深入解析',1,1,1,1,'2026-01-01 10:00:00'),
    (10,'TypeScript','typescript','TypeScript开发','TS,JavaScript,类型系统','TypeScript教程',1,1,1,1,'2026-01-01 10:00:00'),
    (11,'HTML','html','HTML基础','HTML,前端,网页','HTML开发指南',1,1,1,1,'2026-01-01 10:00:00'),
    (12,'CSS','css','CSS样式设计','CSS,前端,样式','CSS布局与优化',1,1,1,1,'2026-01-01 10:00:00'),
    (13,'Node.js','nodejs','Node.js后端开发','Node.js,JavaScript,后端','Node开发指南',1,1,1,1,'2026-01-01 10:00:00'),
    (14,'Nginx','nginx','Nginx配置','Nginx,服务器,反向代理','Nginx实战',1,1,1,1,'2026-01-01 10:00:00'),
    (15,'Linux','linux','Linux系统','Linux,服务器,操作系统','Linux常用命令',1,1,1,1,'2026-01-01 10:00:00'),
    (16,'Git','git','Git版本控制','Git,版本控制,代码管理','Git使用指南',1,1,1,1,'2026-01-01 10:00:00'),
    (17,'算法','algorithm','算法与数据结构','算法,数据结构,编程','算法基础与实战',1,1,1,1,'2026-01-01 10:00:00'),
    (18,'设计模式','design-pattern','设计模式','设计模式,架构,编程','常见设计模式解析',1,1,1,1,'2026-01-01 10:00:00'),
    (19,'微服务','microservices','微服务架构','微服务,架构,SpringCloud','微服务架构实践',1,1,1,1,'2026-01-01 10:00:00'),
    (20,'Spring Cloud','spring-cloud','Spring Cloud教程','SpringCloud,微服务,Java','Spring Cloud开发指南',1,1,1,1,'2026-01-01 10:00:00'),
    (21,'消息队列','mq','消息队列技术','MQ,RabbitMQ,Kafka','消息队列使用',1,1,1,1,'2026-01-01 10:00:00'),
    (22,'Kafka','kafka','Kafka消息队列','Kafka,消息队列,大数据','Kafka实战',1,1,1,1,'2026-01-01 10:00:00'),
    (23,'RabbitMQ','rabbitmq','RabbitMQ消息队列','RabbitMQ,MQ,消息队列','RabbitMQ入门',1,1,1,1,'2026-01-01 10:00:00'),
    (24,'Elasticsearch','elasticsearch','ES搜索引擎','ES,搜索引擎,大数据','Elasticsearch教程',1,1,1,1,'2026-01-01 10:00:00'),
    (25,'日志','log','日志系统','日志,Logback,ELK','日志系统设计',1,1,1,1,'2026-01-01 10:00:00'),
    (26,'安全','security','系统安全','安全,加密,认证','系统安全实践',1,1,1,1,'2026-01-01 10:00:00'),
    (27,'性能优化','performance','性能优化','性能优化,调优','系统性能优化技巧',1,1,1,1,'2026-01-01 10:00:00'),
    (28,'分布式','distributed','分布式系统','分布式,架构','分布式系统设计',1,1,1,1,'2026-01-01 10:00:00'),
    (29,'DevOps','devops','DevOps实践','DevOps,CI/CD','DevOps实践指南',1,1,1,1,'2026-01-01 10:00:00'),
    (30,'测试','test','软件测试','测试,单元测试,自动化','软件测试方法',1,1,1,1,'2026-01-01 10:00:00');

CREATE TABLE schema_migration (
  version VARCHAR(32) NOT NULL PRIMARY KEY COMMENT '数据库版本',
  filename VARCHAR(200) NOT NULL COMMENT '发布或增量脚本',
  checksum CHAR(64) NOT NULL COMMENT '增量脚本 SHA-256',
  started_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  applied_at DATETIME DEFAULT NULL COMMENT '为空表示尚未成功，需人工核查'
) ENGINE=InnoDB COMMENT='数据库升级记录';

INSERT INTO schema_migration (version, filename, checksum, applied_at)
VALUES ('5.0.0', 'v5.0.0.sql', 'baseline', CURRENT_TIMESTAMP);
