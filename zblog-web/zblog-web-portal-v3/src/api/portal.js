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

  // 登录
  webLogin: params => {
    return api.httpRequest().post(`${portalApi}/webLogin`, params)
  },
  // 获取标签列表
  queryTagList: params => {
    return api.httpRequest().get(`${portalApi}/queryTagList`, params)
  },
  // 获取标签详情
  queryTagById: params => {
    return api.httpRequest().get(`${portalApi}/queryTagById`, params)
  },
  // 获取标签云数据
  queryBoardTagList: params => {
    return api.httpRequest().get(`${portalApi}/queryBoardTagList`, params)
  },
  // 获取文章详情
  queryArticleDetail: params => {
    return api.httpRequest().get(`${portalApi}/queryArticleDetail`, params)
  },
  // 获取热门文章列表
  queryBoardHotArticleList: params => {
    return api.httpRequest().get(`${portalApi}/queryBoardHotArticleList`, params)
  },
  // 获取分类专栏列表
  queryBoardCategoryList: params => {
    return api.httpRequest().get(`${portalApi}/queryBoardCategoryList`, params)
  },
  // 获取最新评论列表
  queryBoardLastedCommentList: params => {
    return api.httpRequest().get(`${portalApi}/queryBoardLastedCommentList`, params)
  },
  // 获取说说列表
  queryTalkList: params => {
    return api.httpRequest().get(`${portalApi}/queryTalkList`, params)
  },
  // 获取说说详情
  queryTalkById: params => {
    return api.httpRequest().get(`${portalApi}/queryTalkById`, params)
  },
  // 点赞说说
  likeTalk: params => {
    return api.httpRequest().post(`${portalApi}/likeTalk`, params)
  },
  // 获取分类列表
  queryCategoryList: params => {
    return api.httpRequest().get(`${portalApi}/queryCategoryList`, params)
  },
  // 获取文章归档列表
  queryArchiveList: params => {
    return api.httpRequest().get(`${portalApi}/queryArchiveList`, params)
  },
  // 获取分类详情
  queryCategoryById: params => {
    return api.httpRequest().get(`${portalApi}/queryCategoryById`, params)
  },
  // 点赞文章
  likeArticle: params => {
    return api.httpRequest().post(`${portalApi}/likeArticle`, params)
  },
  // 浏览文章
  viewArticle: params => {
    return api.httpRequest().post(`${portalApi}/viewArticle`, qs.stringify(params), {
      headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' }
    })
  },
  // 根据关键字搜索文章
  searchArticleList: params => {
    return api.httpRequest().get(`${portalApi}/searchArticleList`, params)
  },
  // 查询 Github 贡献日历数据
  queryGithubCalendarData: params => {
    return api.httpRequest().get(`${portalApi}/queryGithubCalendarData`, params)
  },
  // 获取相册列表
  queryAlbumList: params => {
    return api.httpRequest().get(`${portalApi}/queryAlbumList`, params)
  },
  // 获取相册照片列表
  queryAlbumPhotoList: params => {
    return api.httpRequest().get(`${portalApi}/queryAlbumPhotoList`, params)
  },
  // 获取专栏列表
  queryColumnList: params => {
    return api.httpRequest().get(`${portalApi}/queryColumnList`, params)
  },
  // 获取专栏详情
  queryColumnById: params => {
    return api.httpRequest().get(`${portalApi}/queryColumnById`, params)
  },
  // 获取专栏文章列表
  queryColumnArticleList: params => {
    return api.httpRequest().get(`${portalApi}/queryColumnArticleList`, params)
  },
  // 查询前台版本列表
  queryVersionList: params => {
    return api.httpRequest().get(`${portalApi}/queryVersionList`, params)
  },
  // QQ 登录
  loginQq: params => {
    return api.httpRequest().post(`${portalApi}/oauth/login/qq`, params)
  }
}
