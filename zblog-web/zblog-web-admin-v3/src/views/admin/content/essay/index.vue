<script setup>
import { ref, computed, watch } from 'vue'
import { ElButton, ElInput, ElImage, ElTag, ElSegmented, ElSkeleton } from 'element-plus'
import { Plus, Refresh } from '@element-plus/icons-vue'
import { usePermission } from '@/utils/usePermission'
import { list, remove } from '@/services/journal'
import { MusesMessage as message } from '@/plugins/muses/message'
import EssayEditor from './EssayEditor.vue'

defineOptions({ name: 'EssayManagement' })
const has = usePermission()
const can = (action) => has('ESSY' + action)
const rows = ref([])
const editing = ref()
const search = ref('')
const status = ref('全部')
const page = ref(1)
const error = ref('')
const busy = ref(false)
const filtered = computed(() =>
  rows.value
    .filter(
      (row) =>
        (status.value === '全部' || row.visibility === status.value) &&
        [row.content, row.location, row.mood].join(' ').toLowerCase().includes(search.value.toLowerCase())
    )
    .sort((a, b) => Number(b.pinned) - Number(a.pinned) || b.updated - a.updated)
)
watch([search, status], () => {
  page.value = 1
})
async function load() {
  if (!can('Q001')) return
  error.value = ''
  busy.value = true
  try {
    rows.value = await list('essays')
    page.value = Math.min(page.value, Math.max(1, Math.ceil(filtered.value.length / 8)))
  } catch (e) {
    error.value = e.message
  } finally {
    busy.value = false
  }
}
async function discard(row) {
  try {
    await message.confirmDelete('确定永久删除这条随笔？', '删除随笔')
    await remove('essays', row.id)
    await load()
  } catch (e) {
    if (e instanceof Error) message.error(e.message)
  }
}
watch(() => can('Q001'), load, { immediate: true })
</script>
<template>
  <section class="journal">
    <header>
      <h1>随笔管理</h1>
      <el-button v-if="can('A001')" :icon="Plus" type="primary" @click="editing = {}">写随笔</el-button>
    </header>
    <p v-if="!can('Q001')">无查看权限</p>
    <template v-else>
      <div class="filters">
        <el-segmented v-model="status" :options="['全部', '公开', '私密', '草稿']" />
        <el-input v-model.trim="search" clearable placeholder="搜索正文、地点或心情" />
        <el-button :icon="Refresh" aria-label="刷新" :loading="busy" @click="load" />
      </div>
      <el-skeleton v-if="busy" animated />
      <p v-else-if="error" role="alert">{{ error }}</p>
      <muses-empty v-else-if="!filtered.length" description="暂无符合条件的随笔" />
      <article v-for="row in filtered.slice((page - 1) * 8, page * 8)" v-else :key="row.id" class="entry">
        <header>
          <el-tag v-if="row.pinned">置顶</el-tag>
          <el-tag :type="row.visibility === '公开' ? 'success' : 'info'">{{ row.visibility }}</el-tag>
          <small>{{ new Date(row.updated).toLocaleString() }}</small>
          <el-button v-if="can('U001')" type="primary" link @click="editing = row">编辑</el-button>
          <el-button v-if="can('D001')" type="danger" link @click="discard(row)">删除</el-button>
        </header>
        <p class="thought">{{ row.content }}</p>
        <div v-if="row.images.length" class="pictures">
          <el-image
            v-for="(pic, i) in row.images"
            :key="i"
            :src="pic.url"
            :alt="pic.name"
            fit="cover"
            preview-teleported
            :preview-src-list="row.images.map((p) => p.url)"
            :initial-index="i"
          />
        </div>
        <small>{{
          [row.mood, row.location, row.commentable ? '允许评论' : '关闭评论'].filter(Boolean).join(' · ')
        }}</small>
        <small> · {{ row.likeCount }} 赞 · {{ row.commentCount }} 条评论</small>
      </article>
      <muses-pagination
        v-if="filtered.length > 8"
        v-model:current-page="page"
        :page-size="8"
        :total="filtered.length"
        layout="total,prev,pager,next"
      />
    </template>
    <essay-editor
      v-if="editing && can(editing.id ? 'U001' : 'A001')"
      :record="editing"
      @close="editing = null"
      @saved="load"
    />
  </section>
</template>
