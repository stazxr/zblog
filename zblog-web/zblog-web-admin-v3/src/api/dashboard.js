import api from '@/utils/request'

const get = path => api.httpRequest().get('/api/home/' + path, {}, { silent: true, dataOnly: true })

export default {
  myArticles: () => get('myArticles'),
  articleReview: () => get('articleReview'),
  comments: () => get('comments'),
  pendingComments: () => get('pendingComments'),
  visits: () => get('visits'),
  users: () => get('users')
}
