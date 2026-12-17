<script setup>
import { computed, reactive, watch, ref } from 'vue'
import { ElButton, ElSkeleton, ElTag } from 'element-plus'
import {
  EditPen,
  Document,
  ChatDotRound,
  User,
  TrendCharts,
  ArrowRight,
  Refresh,
  Clock,
  Folder,
  CollectionTag,
  Setting,
  Link as LinkIcon
} from '@element-plus/icons-vue'
import { prefs } from '@/stores/preferences'
import { config } from '@/services/adminConfig'
import { useSession } from '@/stores/session'
import { usePermission } from '@/utils/usePermission'
import * as api from '@/services/dashboard'
import VisitTrend from './VisitTrend.vue'
import { dailyVisits } from './visits'

defineOptions({ name: 'AdminDashboard' })
const props = defineProps({ menu: Array, recent: Array, favorites: Array })
const show = (key) => !prefs.dashboardHidden.includes(key) && config[key] !== false
const session = useSession()
const has = usePermission()
const now = ref(new Date())
const hello = computed(() => (now.value.getHours() < 12 ? '上午好' : now.value.getHours() < 18 ? '下午好' : '晚上好'))
const views = computed(() => {
  const result = {}
  function visit(item) {
    if (item.component) result[item.viewKey] = item
    item.children.forEach(visit)
  }
  props.menu.forEach(visit)
  return result
})
const page = (key) => views.value['admin/' + key + '/index']?.path
const editor = computed(
  () =>
    ['ARTIA001', 'ARTIU001', 'ARTIU002', 'ARTIU003', 'ARTIQ003'].every(has) &&
    views.value['admin/content/article/template/addOrEditArticle']?.path
)
const shortcuts = computed(() =>
  [
    ['content/article', '我的文章', Document, 'ARTIQ001'],
    ['content/category', '分类管理', Folder, 'CATEQ001'],
    ['content/tag', '标签管理', CollectionTag, 'TAGSQ001'],
    ['audit/comment', '评论管理', ChatDotRound, 'COMNQ001'],
    ['system/user', '用户管理', User, 'USERQ001'],
    ['website/websiteConfig', '前台配置', Setting, 'WEBCQ001']
  ].filter(([key, , , code]) => has(code) && page(key) && !views.value['admin/' + key + '/index'].hidden)
)
const metrics = computed(() =>
  [
    ['myArticles', '我的文章', 'content/article', 'ARTIQ001', Document],
    ['visits', '今日访问', 'analytics/visitorLog', 'VISLQ001', TrendCharts],
    ['comments', '评论总数', 'audit/comment', 'COMNQ001', ChatDotRound],
    ['users', '用户总数', 'system/user', 'USERQ001', User]
  ].filter(([, , key, code]) => page(key) && has(code))
)
const todos = computed(() =>
  !show('todos')
    ? []
    : [
        ['articleReview', '待审核文章', 'audit/article', 'ARTIQ011'],
        ['pendingComments', '待审核评论', 'audit/comment', 'COMNQ001']
      ].filter(([, , key, code]) => page(key) && has(code))
)
const data = reactive({})
const failed = reactive({})
const tasks = computed(() =>
  [
    ...metrics.value.filter(
      ([key]) => show('statistics') || (key === 'visits' && show('trend')) || (key === 'myArticles' && show('articles'))
    ),
    ...todos.value
  ].map(([key]) => key)
)
const showTrend = computed(() => show('trend') && tasks.value.includes('visits'))
const showArticles = computed(() => show('articles') && tasks.value.includes('myArticles'))
let version = 0
async function load(key, id = version) {
  failed[key] = false
  data[key] = null
  try {
    const result = await api[key]()
    if (id === version && result) data[key] = result
    else if (id === version) failed[key] = true
  } catch {
    if (id === version) failed[key] = true
  }
}
function refresh() {
  version++
  now.value = new Date()
  tasks.value.forEach((key) => load(key))
}
watch(tasks, refresh, { immediate: true })
function count(key) {
  if (failed[key]) return '加载失败'
  if (!data[key]) return '…'
  if (key === 'visits') return dailyVisits(data.visits, 1, now.value)[0].label
  return (data[key].total ?? data[key].pendingAuditCount)?.toLocaleString() ?? '—'
}
const statuses = { 1: '草稿', 2: '待审核', 3: '待发布', 4: '审核未通过', 5: '已发布', 91: '已下线' }
</script>
<template>
  <section class="dashboard">
    <header>
      <div>
        <h1>{{ hello }}，{{ session.user.nickname || session.user.username }}</h1>
        <small>{{ now.toLocaleDateString('zh-CN', { dateStyle: 'full' }) }}</small>
      </div>
      <el-button :icon="Refresh" circle aria-label="刷新工作台" @click="refresh" />
      <el-button v-if="editor" :icon="EditPen" type="primary" @click="$router.push(editor)">写文章</el-button>
    </header>
    <div v-if="show('statistics') && metrics.length" class="metrics">
      <router-link v-for="[key, label, target, , icon] in metrics" :key="key" :to="page(target)" class="panel metric">
        <span>{{ label }}</span><component :is="icon" />
        <strong>{{ count(key) }}</strong>
      </router-link>
    </div>
    <div class="columns" :class="{ single: !showTrend && !showArticles }">
      <div v-if="showTrend || showArticles" class="stack">
        <article v-if="showTrend" class="panel">
          <visit-trend v-if="data.visits" :log="data.visits" :now="now" />
          <el-button v-else-if="failed.visits" @click="load('visits')">重新加载访问趋势</el-button>
          <el-skeleton v-else animated :rows="5" />
        </article>
        <article v-if="showArticles" class="panel">
          <h2>最近文章<router-link :to="page('content/article')">查看全部</router-link></h2>
          <el-button v-if="failed.myArticles" @click="load('myArticles')">重新加载文章</el-button>
          <el-skeleton v-else-if="!data.myArticles" animated :rows="4" />
          <small v-else-if="!data.myArticles.records?.length">还没有文章</small>
          <router-link
            v-for="item in data.myArticles?.records"
            :key="item.id"
            class="row"
            :to="editor && !item.deleteFlag ? { path: editor, query: { articleId: item.id } } : page('content/article')"
          >
            <span>{{ item.title || '未命名文章' }}</span>
            <el-tag :type="item.articleStatus === 5 ? 'success' : 'info'">{{
              statuses[item.articleStatus] || '其他'
            }}</el-tag>
            <small>{{ item.updateTime?.slice(0, 10) }}</small>
          </router-link>
        </article>
      </div>
      <div class="stack">
        <article v-if="show('shortcuts')" class="panel">
          <h2>快捷操作</h2>
          <div class="quick">
            <router-link v-for="[key, label, icon] in shortcuts" :key="key" :to="page(key)"
              ><component :is="icon" />{{ label }}</router-link
            >
            <router-link v-if="!shortcuts.length" to="/user/center"><user />个人中心</router-link>
          </div>
        </article>
        <article v-if="todos.length" class="panel">
          <h2>待办事项</h2>
          <router-link
            v-for="[key, label, target] in todos"
            :key="key"
            class="row"
            :to="{ path: page(target), query: key === 'articleReview' ? { _ts: '2' } : { pending: '1' } }"
          >
            <clock /><span>{{ label }}</span
            ><b>{{ count(key) }}</b
            ><arrow-right />
          </router-link>
        </article>
        <article v-if="show('favorites') && favorites.length" class="panel">
          <h2>我的收藏</h2>
          <router-link
            v-for="item in favorites"
            :key="item.path"
            :to="item.path"
            class="row"
            :title="item.trail.join(' / ')"
          >
            <link-icon /><span>{{ item.title }}</span
            ><arrow-right />
          </router-link>
        </article>
        <article v-if="show('recent')" class="panel">
          <h2>最近访问</h2>
          <small v-if="!recent.length">打开菜单后，可在这里快速返回。</small>
          <router-link v-for="item in recent" :key="item.path" :to="item.path" class="row">
            <link-icon /><span>{{ item.title }}</span
            ><arrow-right />
          </router-link>
        </article>
      </div>
    </div>
  </section>
</template>
<style scoped src="./dashboard.css"></style>
