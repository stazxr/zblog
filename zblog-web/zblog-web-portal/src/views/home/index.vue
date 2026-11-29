<template>
  <div class="home-page">
    <!-- 首页头图 -->
    <section class="home-banner" :style="cover">
      <div class="banner-mask" />
      <div class="banner-content">
        <div class="banner-eyebrow">WELCOME TO MY BLOG</div>
        <h1 class="blog-title">{{ websiteConfig.websiteName }}</h1>
        <p class="blog-intro">
          <span>{{ typedConfig.output }}</span><i class="typed-cursor">|</i>
        </p>
        <button class="banner-scroll" type="button" aria-label="向下滚动" @click="scrollDown">
          <v-icon color="white" size="30">mdi-chevron-down</v-icon>
        </button>
      </div>
      <div class="waves-area">
        <svg class="waves-svg" viewBox="0 24 150 28" preserveAspectRatio="none" aria-hidden="true">
          <defs>
            <path id="home-gentle-wave" d="M -160 44 c 30 0 58 -18 88 -18 s 58 18 88 18 s 58 -18 88 -18 s 58 18 88 18 v 44 h -352 Z" />
          </defs>
          <g class="parallax">
            <use href="#home-gentle-wave" x="48" y="0" />
            <use href="#home-gentle-wave" x="48" y="3" />
            <use href="#home-gentle-wave" x="48" y="5" />
            <use href="#home-gentle-wave" x="48" y="7" />
          </g>
        </svg>
      </div>
    </section>

    <!-- 首页主体：左侧个人信息，右侧文章卡片 -->
    <div class="home-container">
      <aside class="home-sidebar">
        <v-card class="home-panel profile-panel" flat>
          <v-avatar size="104" class="profile-avatar">
            <img :src="websiteConfig.websiteAuthorAvatar" :alt="websiteConfig.websiteAuthorName || websiteConfig.websiteName">
          </v-avatar>
          <div class="profile-name">{{ websiteConfig.websiteAuthorName || websiteConfig.websiteName }}</div>
          <div class="profile-intro">{{ websiteConfig.websiteIntro || '记录生活，分享技术。' }}</div>
          <div class="profile-stats">
            <router-link to="/archives"><strong>{{ countInfo.articleCount || 0 }}</strong><span>文章</span></router-link>
            <router-link to="/categories"><strong>{{ countInfo.categoryCount || 0 }}</strong><span>分类</span></router-link>
            <router-link to="/tags"><strong>{{ countInfo.tagCount || 0 }}</strong><span>标签</span></router-link>
          </div>
          <a v-if="socialConfig.github" class="github-link" :href="socialConfig.github" target="_blank" rel="noopener noreferrer">
            <v-icon small color="white">mdi-star</v-icon> 访问 GitHub
          </a>
          <div class="social-links">
            <a v-if="socialConfig.qq" :href="socialConfig.qq" target="_blank" rel="noopener noreferrer" aria-label="QQ"><svg class="iconfont_svg"><use xlink:href="#icon-social-qq" /></svg></a>
            <a v-if="socialConfig.weChat" :href="socialConfig.weChat" target="_blank" rel="noopener noreferrer" aria-label="微信"><svg class="iconfont_svg"><use xlink:href="#icon-weixin" /></svg></a>
            <a v-if="socialConfig.github" :href="socialConfig.github" target="_blank" rel="noopener noreferrer" aria-label="GitHub"><svg class="iconfont_svg"><use xlink:href="#icon-icon-test" /></svg></a>
            <a v-if="socialConfig.gitee" :href="socialConfig.gitee" target="_blank" rel="noopener noreferrer" aria-label="Gitee"><svg class="iconfont_svg"><use xlink:href="#icon-gitee" /></svg></a>
            <a v-if="socialConfig.csdn" :href="socialConfig.csdn" target="_blank" rel="noopener noreferrer" aria-label="CSDN"><svg class="iconfont_svg"><use xlink:href="#icon-csdn" /></svg></a>
          </div>
        </v-card>

        <v-card v-if="categoryList.length" class="home-panel sidebar-panel" flat>
          <div class="panel-heading"><span>文章分类</span><router-link to="/categories">全部 <v-icon x-small>mdi-chevron-right</v-icon></router-link></div>
          <ul class="category-list">
            <li v-for="item in categoryList" :key="item.id">
              <router-link v-if="item.pid != null" :to="'/categories/' + item.id">
                <span class="category-name"><i />{{ item.name }}</span><span class="category-count">{{ item.articleCount || 0 }}</span>
              </router-link>
              <div v-else class="category-root"><span class="category-name"><i />{{ item.name }}</span><span class="category-count">{{ item.articleCount || 0 }}</span></div>
            </li>
          </ul>
        </v-card>

        <v-card v-if="tagList.length" class="home-panel sidebar-panel" flat>
          <div class="panel-heading"><span>标签云</span><router-link to="/tags">全部 <v-icon x-small>mdi-chevron-right</v-icon></router-link></div>
          <TagCloud3D :tag-list="tagList" />
        </v-card>

        <v-card v-if="hotArticleList.length" class="home-panel sidebar-panel" flat>
          <div class="panel-heading"><span>热门文章</span></div>
          <ol class="hot-list">
            <li v-for="(item, index) in hotArticleList" :key="item.id">
              <span class="hot-index">{{ index + 1 }}</span>
              <router-link :to="'/articles/' + item.id">{{ item.title }}</router-link>
              <small>{{ item.viewCount || 0 }}</small>
            </li>
          </ol>
        </v-card>

        <v-card v-if="lastedCommentList.length" class="home-panel sidebar-panel" flat>
          <div class="panel-heading"><span>最新评论</span></div>
          <div v-for="item in lastedCommentList" :key="item.id" class="latest-comment">
            <img :src="getCommentAvatar(item)" alt="">
            <div><router-link :to="getCommentLink(item)">{{ item.content }}</router-link><small>{{ item.nickname }} · {{ item.ipSource }}</small></div>
          </div>
        </v-card>
      </aside>

      <main class="home-main">
        <v-card v-if="websiteConfig.websiteNotice" class="notice-panel" flat>
          <v-icon color="#f07855">mdi-volume-high</v-icon>
          <span>{{ websiteConfig.websiteNotice }}</span>
        </v-card>

        <section class="article-section">
          <div class="section-heading">
            <div><span class="section-mark" /><h2>最新文章</h2><small>NEWEST POSTS</small></div>
            <router-link to="/archives" class="more-link">更多文章 <v-icon small>mdi-chevron-right</v-icon></router-link>
          </div>
          <v-row class="article-grid">
            <v-col v-for="item in articleList" :key="item.id" cols="12" sm="6" lg="4" class="article-col">
              <v-card class="article-card" flat>
                <router-link class="article-cover" :to="'/articles/' + (item.slug || item.id)">
                  <v-img :src="getArticleCover(item)" aspect-ratio="1.72" class="cover-image">
                    <span class="article-type" v-if="item.articleType === 1">原创</span>
                    <span class="article-type" v-else-if="item.articleType === 2">转载</span>
                    <span class="article-type" v-else-if="item.articleType === 3">翻译</span>
                  </v-img>
                </router-link>
                <div class="article-card-body">
                  <div class="article-time"><v-icon x-small>mdi-calendar-month-outline</v-icon>{{ item.createTime }}</div>
                  <router-link class="article-title" :to="'/articles/' + (item.slug || item.id)">{{ item.title }}</router-link>
                  <p class="article-summary">{{ item.summary || '暂无文章摘要' }}</p>
                  <div class="article-metrics">
                    <span><v-icon x-small color="#f07855">mdi-fire</v-icon>{{ item.viewCount || 0 }}</span>
                    <span><v-icon x-small>mdi-comment-text-outline</v-icon>{{ item.commentCount || 0 }}</span>
                    <span><v-icon x-small>mdi-thumb-up-outline</v-icon>{{ item.likeCount || 0 }}</span>
                  </div>
                  <div class="article-footer">
                    <router-link v-if="item.categoryId" :to="'/categories/' + item.categoryId"><v-icon x-small>mdi-folder-outline</v-icon>{{ item.categoryName }}</router-link>
                    <div class="article-tags">
                      <router-link v-for="(tagId, tagIndex) in (item.tags || []).slice(0, 2)" :key="tagId" :to="'/tags/' + tagId">#{{ (item.tagNames || [])[tagIndex] || '标签' }}</router-link>
                    </div>
                  </div>
                </div>
              </v-card>
            </v-col>
          </v-row>
        </section>

        <infinite-loading ref="infiniteLoading" spinner="bubbles" @infinite="infiniteHandler">
          <div slot="no-more" class="article-load-tip">没有更多文章了</div>
          <div slot="no-results" class="article-load-tip">暂无文章</div>
          <div slot="error" class="article-load-error">
            <p>文章暂时无法加载，请稍后再试</p>
            <button type="button" class="retry-button" @click="retryLoadArticleList"><v-icon small>mdi-refresh</v-icon> 点击重试</button>
          </div>
        </infinite-loading>
      </main>
    </div>
  </div>
</template>

<script>
import { getPageRandomCover } from '@/utils/theme'
import TagCloud3D from '../../components/TagCloud3D.vue'

export default {
  name: 'Home',
  components: { TagCloud3D },
  data() {
    return {
      articleList: [],
      articlePage: 1,
      articlePageSize: 12,
      articleLoading: false,
      articleFinished: false,
      cover: '',
      typedConfig: { output: '' },
      typedTimer: null,
      typedText: '记录生活，分享技术。',
      typedIndex: 0,
      typedDeleting: false,
      noArticleCoverImg: 'https://file.suntaoblog.com/image/no-article-cover.png',
      tagList: [],
      hotArticleList: [],
      categoryList: [],
      lastedCommentList: []
    }
  },
  computed: {
    articleDefaultImg() { return this.$store.state.articleDefaultImg },
    websiteConfig() { return this.$store.state.websiteConfig || {} },
    socialConfig() { return this.$store.state.socialConfig || {} },
    countInfo() { return this.$store.state.countInfo || {} }
  },
  created() {
    this.cover = getPageRandomCover(this.$store.state.pages, 'home')
    this.initBannerText()
    this.loadHomeSidebar()
  },
  beforeDestroy() {
    this.stopTyping()
  },
  methods: {
    /** 初始化首页横幅文案。@author Sun Tao @since 2026-11-28 */
    initBannerText() {
      fetch('https://v1.hitokoto.cn/?c=i')
        .then(response => {
          if (!response.ok) throw new Error('获取一言失败')
          return response.json()
        })
        .then(({ hitokoto }) => {
          this.typedText = hitokoto || '记录生活，分享技术。'
          this.startTyping()
        })
        .catch(() => {
          this.typedText = '记录生活，分享技术。'
          this.startTyping()
        })
    },
    /** 使用原生定时器实现打字效果，避免依赖 easy-typer-js。@author Sun Tao */
    startTyping() {
      this.stopTyping()
      this.typedIndex = 0
      this.typedDeleting = false
      this.typedConfig.output = ''
      this.typeNext()
    },
    typeNext() {
      const text = this.typedText || '记录生活，分享技术。'
      if (!this.typedDeleting) {
        this.typedIndex += 1
        this.typedConfig.output = text.slice(0, this.typedIndex)
        if (this.typedIndex >= text.length) {
          this.typedDeleting = true
          this.typedTimer = setTimeout(() => this.typeNext(), 2200)
          return
        }
        this.typedTimer = setTimeout(() => this.typeNext(), 105)
        return
      }
      this.typedIndex -= 1
      this.typedConfig.output = text.slice(0, this.typedIndex)
      if (this.typedIndex <= 0) {
        this.typedDeleting = false
        this.typedTimer = setTimeout(() => this.typeNext(), 450)
        return
      }
      this.typedTimer = setTimeout(() => this.typeNext(), 45)
    },
    stopTyping() {
      if (this.typedTimer) {
        clearTimeout(this.typedTimer)
        this.typedTimer = null
      }
    },
    scrollDown() {
      const banner = document.querySelector('.home-banner')
      window.scrollTo({ behavior: 'smooth', top: banner ? banner.offsetHeight - 50 : window.innerHeight })
    },
    loadHomeSidebar() {
      this.loadHomeTags()
      this.loadLastedComments()
      this.loadHotArticles()
      this.loadCategories()
    },
    loadHomeTags() {
      this.$mapi.portal.queryBoardTagList().then(({ data }) => { this.tagList = Array.isArray(data) ? data : [] }).catch(() => { this.tagList = [] })
    },
    loadHotArticles() {
      this.$mapi.portal.queryBoardHotArticleList().then(({ data }) => { this.hotArticleList = Array.isArray(data) ? data : [] }).catch(() => { this.hotArticleList = [] })
    },
    loadCategories() {
      this.$mapi.portal.queryBoardCategoryList().then(({ data }) => { this.categoryList = Array.isArray(data) ? data : [] }).catch(() => { this.categoryList = [] })
    },
    loadLastedComments() {
      this.$mapi.portal.queryBoardLastedCommentList().then(({ data }) => { this.lastedCommentList = Array.isArray(data) ? data : [] }).catch(() => { this.lastedCommentList = [] })
    },
    /** 统一处理文章封面，保留当前接口字段约定。 */
    getArticleCover(article) {
      if (!article) return this.noArticleCoverImg
      if (article.coverImageType === 6) return this.noArticleCoverImg
      if (article.coverImageType === 1) return this.websiteConfig.defaultArticleCover || this.articleDefaultImg || this.noArticleCoverImg
      const images = Array.isArray(article.coverImageList) ? article.coverImageList : []
      return images.length > 0 ? images[0] : (this.articleDefaultImg || this.noArticleCoverImg)
    },
    /** 首页文章无限滚动分页。 */
    infiniteHandler($state) {
      if (this.articleLoading || this.articleFinished) return
      this.articleLoading = true
      const requestPage = this.articlePage
      this.$mapi.portal.queryArticleList({ page: requestPage, pageSize: this.articlePageSize })
        .then(({ data }) => {
          const pageData = data || {}
          const records = Array.isArray(pageData.records) ? pageData.records : []
          const total = Number(pageData.total || 0)
          const current = Number(pageData.current || requestPage)
          const size = Number(pageData.size || this.articlePageSize)
          if (records.length) this.articleList.push(...records)
          this.articlePage = current + 1
          this.articleFinished = records.length === 0 || this.articleList.length >= total || records.length < size
          if (this.articleFinished) $state.complete()
          else $state.loaded()
        })
        .catch(() => {
          if ($state && typeof $state.error === 'function') $state.error()
          else this.$toast({ type: 'error', message: '文章列表加载失败，请稍后重试' })
        })
        .finally(() => { this.articleLoading = false })
    },
    retryLoadArticleList() {
      this.$nextTick(() => {
        const infiniteLoading = this.$refs.infiniteLoading
        if (infiniteLoading) infiniteLoading.stateChanger.reset()
      })
    },
    getCommentLink(comment) {
      if (!comment) return '/'
      if (comment.type === 1) return `/articles/${comment.objectId}#${comment.id}`
      if (comment.type === 2) return `/links#${comment.id}`
      if (comment.type === 3) return `/talks/${comment.objectId}#${comment.id}`
      return '/'
    },
    getCommentAvatar(comment) {
      if (comment && comment.avatar) return comment.avatar
      return (this.$store.state.otherConfig || {}).touristAvatar || ''
    }
  }
}
</script>

<style>
.home-page { min-height: 100vh; background: #f7f8fa; color: #30343b; }
.home-banner { position: relative; height: 66vh; min-height: 480px; max-height: 760px; margin-top: -60px; background-position: center; background-size: cover; background-repeat: no-repeat; overflow: hidden; color: #fff; }
.banner-mask { position: absolute; inset: 0; background: linear-gradient(180deg, rgba(10,25,40,.18), rgba(10,25,40,.35)); }
.banner-content { position: absolute; z-index: 2; top: 35%; left: 20px; right: 20px; text-align: center; user-select: none; }
.banner-eyebrow { margin-bottom: 18px; font-size: 12px; letter-spacing: 5px; opacity: .85; }
.blog-title { margin: 0; color: #fff; font-size: clamp(32px, 4vw, 54px); font-weight: 700; letter-spacing: 3px; text-shadow: 0 3px 18px rgba(0,0,0,.22); }
.blog-intro { min-height: 44px; margin: 20px auto 0; color: #fff; font-size: 17px; letter-spacing: 1px; }
.typed-cursor { margin-left: 4px; font-style: normal; animation: home-cursor .8s infinite; }
@keyframes home-cursor { 50% { opacity: 0; } }
.banner-scroll { display: flex; align-items: center; justify-content: center; width: 48px; height: 48px; margin: 26px auto 0; border: 1px solid rgba(255,255,255,.5); border-radius: 50%; background: rgba(0,0,0,.16); cursor: pointer; transition: transform .25s, background .25s; }
.banner-scroll:hover { transform: translateY(5px); background: rgba(0,0,0,.3); }
.waves-area { position: absolute; z-index: 2; bottom: -2px; left: 0; width: 100%; line-height: 0; }
.waves-svg { width: 100%; height: 76px; }
.parallax > use { animation: home-wave 24s cubic-bezier(.55,.5,.45,.5) infinite; }
.parallax > use:nth-child(1) { animation-delay: -2s; animation-duration: 7s; fill: rgba(255,255,255,.22); }
.parallax > use:nth-child(2) { animation-delay: -3s; animation-duration: 10s; fill: rgba(255,255,255,.42); }
.parallax > use:nth-child(3) { animation-delay: -4s; animation-duration: 13s; fill: rgba(255,255,255,.68); }
.parallax > use:nth-child(4) { animation-delay: -5s; animation-duration: 20s; fill: #f7f8fa; }
@keyframes home-wave { 0%,100% { transform: translate3d(-90px,0,0); } 50% { transform: translate3d(85px,0,0); } }
.home-container { position: relative; z-index: 3; display: grid; grid-template-columns: 280px minmax(0,1fr); gap: 32px; width: min(1440px, calc(100% - 64px)); margin: -4px auto 70px; padding: 34px 0 0; }
.home-sidebar { min-width: 0; }
.home-main { min-width: 0; }
.home-panel { margin-bottom: 24px; padding: 24px; border: 1px solid #edf0f3; border-radius: 12px !important; background: #fff !important; box-shadow: 0 5px 22px rgba(31,45,61,.045) !important; }
.profile-panel { text-align: center; padding-top: 30px; }
.profile-avatar { border: 4px solid #f2f5f8; box-shadow: 0 3px 12px rgba(0,0,0,.08); }
.profile-name { margin-top: 13px; font-size: 21px; font-weight: 700; color: #252a31; }
.profile-intro { margin-top: 7px; color: #9299a3; font-size: 13px; line-height: 1.7; }
.profile-stats { display: flex; justify-content: space-around; margin: 24px 0 18px; }
.profile-stats a { display: flex; flex-direction: column; color: #707783 !important; text-decoration: none; }
.profile-stats strong { color: #303640; font-size: 20px; line-height: 1.4; }
.profile-stats span { margin-top: 3px; font-size: 12px; }
.github-link { display: block; height: 36px; border-radius: 5px; background: #f07855; color: #fff !important; font-size: 13px; line-height: 36px; text-decoration: none; }
.social-links { display: flex; justify-content: center; gap: 19px; margin-top: 17px; }
.social-links a { display: inline-flex; align-items: center; color: #7d8794; font-size: 21px; text-decoration: none; transition: color .2s, transform .2s; }
.social-links a:hover { color: #f07855; transform: translateY(-2px); }
.social-links .iconfont_svg { width: 22px; height: 22px; fill: currentColor; }
.sidebar-panel { padding: 20px 22px; }
.panel-heading { display: flex; justify-content: space-between; align-items: center; margin-bottom: 17px; padding-bottom: 12px; border-bottom: 1px solid #f0f1f3; color: #303640; font-size: 16px; font-weight: 700; }
.panel-heading > a { color: #a0a6af; font-size: 12px; font-weight: 400; text-decoration: none; }
.category-list { margin: 0; padding: 0; list-style: none; }
.category-list li + li { margin-top: 13px; }
.category-list li > a, .category-root { display: flex; justify-content: space-between; align-items: center; color: #69727e; font-size: 13px; text-decoration: none; }
.category-name { display: flex; align-items: center; min-width: 0; }
.category-name i { width: 6px; height: 6px; margin-right: 10px; border-radius: 50%; background: #f07855; }
.category-count { color: #aeb4bd; font-size: 12px; }
.hot-list { margin: 0; padding: 0; list-style: none; }
.hot-list li { display: flex; align-items: center; gap: 9px; min-width: 0; margin: 12px 0; }
.hot-index { flex: 0 0 20px; width: 20px; height: 20px; border-radius: 5px; background: #f3f4f6; color: #87909b; font-size: 11px; line-height: 20px; text-align: center; }
.hot-list li:nth-child(-n+3) .hot-index { background: #fff0eb; color: #ed7957; }
.hot-list a { flex: 1; overflow: hidden; color: #606a76; font-size: 12px; text-overflow: ellipsis; white-space: nowrap; text-decoration: none; }
.hot-list small { color: #aeb4bd; font-size: 11px; }
.latest-comment { display: flex; gap: 10px; padding: 10px 0; border-bottom: 1px dashed #edf0f2; }
.latest-comment:last-child { border-bottom: 0; }
.latest-comment img { flex: 0 0 32px; width: 32px; height: 32px; border-radius: 50%; object-fit: cover; }
.latest-comment > div { min-width: 0; }
.latest-comment a { display: -webkit-box; overflow: hidden; color: #626c78; font-size: 12px; line-height: 1.6; text-decoration: none; -webkit-line-clamp: 2; -webkit-box-orient: vertical; }
.latest-comment small { display: block; margin-top: 5px; color: #aab0b8; font-size: 11px; }
.notice-panel { display: flex; align-items: center; gap: 12px; min-height: 66px; margin-bottom: 27px; padding: 15px 22px; border: 1px dashed #e7e9ec; border-radius: 10px !important; background: #fff !important; color: #737c87; font-size: 14px; }
.notice-panel span { min-width: 0; }
.article-section { min-height: 260px; }
.section-heading { display: flex; justify-content: space-between; align-items: center; margin: 0 0 19px; padding: 0 2px 13px; border-bottom: 1px dashed #dfe3e8; }
.section-heading > div { display: flex; align-items: baseline; gap: 10px; }
.section-mark { width: 8px; height: 20px; border-radius: 4px; background: #f07855; }
.section-heading h2 { margin: 0; color: #343a43; font-size: 19px; font-weight: 700; }
.section-heading small { color: #b1b7c0; font-size: 10px; letter-spacing: 1.5px; }
.more-link { color: #929aa5; font-size: 12px; text-decoration: none; }
.more-link:hover { color: #f07855; }
.article-grid { margin: 0 -9px; }
.article-col { padding: 9px !important; }
.article-card { height: 100%; overflow: hidden; border: 1px solid #edf0f3; border-radius: 11px !important; background: #fff !important; box-shadow: 0 4px 15px rgba(31,45,61,.055) !important; transition: transform .25s, box-shadow .25s; }
.article-card:hover { transform: translateY(-5px); box-shadow: 0 10px 25px rgba(31,45,61,.11) !important; }
.article-cover { position: relative; display: block; overflow: hidden; }
.cover-image { transition: transform .45s; }
.article-card:hover .cover-image { transform: scale(1.045); }
.article-type { position: absolute; top: 12px; left: 12px; padding: 3px 9px; border-radius: 4px; background: rgba(240,120,85,.92); color: #fff; font-size: 11px; }
.article-card-body { padding: 15px 16px 14px; }
.article-time { display: flex; align-items: center; gap: 5px; overflow: hidden; color: #a4abb4; font-size: 11px; white-space: nowrap; }
.article-title { display: -webkit-box; min-height: 48px; overflow: hidden; margin-top: 10px; color: #292f38 !important; font-size: 17px; font-weight: 700; line-height: 1.5; text-decoration: none; -webkit-line-clamp: 2; -webkit-box-orient: vertical; }
.article-title:hover { color: #ed7957 !important; }
.article-summary { display: -webkit-box; height: 42px; overflow: hidden; margin: 8px 0 10px; color: #929aa5; font-size: 12px; line-height: 1.75; -webkit-line-clamp: 2; -webkit-box-orient: vertical; }
.article-metrics { display: flex; align-items: center; gap: 13px; color: #929aa5; font-size: 11px; }
.article-metrics span { display: inline-flex; align-items: center; gap: 3px; }
.article-footer { display: flex; justify-content: space-between; align-items: center; gap: 8px; min-height: 30px; margin-top: 11px; padding-top: 9px; border-top: 1px solid #f1f2f4; }
.article-footer > a { display: inline-flex; align-items: center; gap: 4px; overflow: hidden; color: #8d96a2; font-size: 11px; text-decoration: none; white-space: nowrap; }
.article-tags { display: flex; gap: 7px; overflow: hidden; }
.article-tags a { overflow: hidden; color: #8e83c8; font-size: 11px; text-decoration: none; text-overflow: ellipsis; white-space: nowrap; }
.article-load-tip, .article-load-error { padding: 25px 0; color: #a4abb4; font-size: 13px; text-align: center; }
.retry-button { padding: 6px 13px; border-radius: 4px; background: #f07855; color: #fff; cursor: pointer; }
@media (max-width: 1100px) { .home-container { grid-template-columns: 240px minmax(0,1fr); gap: 22px; width: calc(100% - 40px); } .home-panel { padding-left: 18px; padding-right: 18px; } }
@media (max-width: 900px) { .home-container { display: block; width: calc(100% - 32px); margin-top: 0; padding-top: 22px; } .home-sidebar { display: none; } .home-banner { height: 58vh; min-height: 400px; } .banner-content { top: 31%; } }
@media (max-width: 600px) { .home-banner { height: 52vh; min-height: 350px; margin-top: -56px; } .banner-content { top: 30%; } .blog-title { font-size: 32px; } .blog-intro { font-size: 14px; } .home-container { width: calc(100% - 24px); padding-top: 14px; } .notice-panel { margin-bottom: 20px; padding: 12px 14px; font-size: 12px; } .section-heading h2 { font-size: 17px; } .section-heading small { display: none; } .article-grid { margin: 0 -6px; } .article-col { padding: 6px !important; } .article-card-body { padding: 13px; } .article-title { min-height: 0; font-size: 16px; } .article-summary { height: auto; max-height: 42px; } }
</style>
