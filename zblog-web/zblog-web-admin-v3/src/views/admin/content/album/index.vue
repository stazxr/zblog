<template>
  <section class="journal">
    <header>
      <h1>相册管理</h1>
      <el-button v-if="!active && can('A001')" type="primary" :icon="Plus" @click="edit()">新建相册</el-button>
      <el-button :icon="Refresh" aria-label="刷新相册" :loading="busy" @click="load" />
    </header>
    <p v-if="!can('Q001')">无查看权限</p>
    <p v-else-if="error" role="alert">{{ error }}</p>
    <album-photos
      v-else-if="album"
      :key="album.id"
      :album="album"
      :albums="rows"
      :can="can"
      @back="active = ''"
      @changed="load"
    />
    <template v-else>
      <div class="filters">
        <el-segmented v-model="visibility" :options="['全部', '公开', '私密']" />
        <el-input v-model.trim="search" placeholder="搜索相册名称" clearable />
      </div>
      <el-skeleton v-if="busy" animated />
      <muses-empty v-else-if="!covers.length" description="暂无符合条件的相册" />
      <div v-else class="gallery">
        <article v-for="{ row, cover, count } in covers" :key="row.id">
          <button class="cover" @click="active = row.id">
            <el-image v-if="cover" :src="cover" fit="cover" lazy /><picture-icon v-else />
            <strong>{{ row.name }}</strong>
          </button>
          <div class="meta">
            <el-tag type="info">{{ row.visibility }}</el-tag><small>{{ count }} 张</small>
            <el-button v-if="can('U001')" link type="primary" @click="edit(row)">编辑</el-button>
            <el-button v-if="can('D001')" link type="danger" @click="discard(row)">删除</el-button>
          </div>
        </article>
      </div>
    </template>
    <muses-dialog
      v-if="editing && can(editing.id ? 'U001' : 'A001')"
      :title="editing.id ? '编辑相册' : '新建相册'"
      :width="480"
      editing
      :dirty="JSON.stringify(editing) !== initial"
      :busy="busy"
      :error="saveError"
      @close="editing = null"
    >
      <div class="journal-form">
        <el-input v-model.trim="editing.name" placeholder="相册名称" maxlength="60" show-word-limit />
        <el-input
          v-model.trim="editing.description"
          type="textarea"
          :rows="4"
          placeholder="相册简介"
          maxlength="300"
          show-word-limit
        />
        <el-segmented v-model="editing.visibility" :options="['私密', '公开']" />
      </div>
      <template #footer="{ close }">
        <el-button :disabled="busy" @click="close">取消</el-button>
        <el-button type="primary" :loading="busy" @click="submit">保存相册</el-button>
      </template>
    </muses-dialog>
  </section>
</template>
<script setup>
import { computed, ref, watch } from 'vue'
import { ElButton, ElInput, ElSegmented, ElImage, ElTag, ElSkeleton } from 'element-plus'
import { Picture as PictureIcon, Plus, Refresh } from '@element-plus/icons-vue'
import { usePermission } from '@/utils/usePermission'
import { list, remove, save } from '@/services/journal'
import { MusesMessage as message } from '@/plugins/muses/message'
import MusesDialog from '@/plugins/muses/components/dialog'
import AlbumPhotos from './AlbumPhotos.vue'

defineOptions({ name: 'AlbumManagement' })
const has = usePermission()
const can = (action) => has('ALBU' + action)
const rows = ref([])
const search = ref('')
const visibility = ref('全部')
const editing = ref()
const active = ref('')
const busy = ref(false)
const error = ref('')
const saveError = ref('')
const initial = ref('')
const album = computed(() => rows.value.find((row) => row.id === active.value))
const filtered = computed(() =>
  rows.value.filter(
    (row) =>
      (visibility.value === '全部' || row.visibility === visibility.value) &&
      row.name.toLowerCase().includes(search.value.toLowerCase())
  )
)
const covers = computed(() =>
  filtered.value.map((row) => {
    const photos = row.photos.filter((pic) => !pic.deleted)
    return { row, count: photos.length, cover: (photos.find((pic) => pic.id === row.coverId) || photos[0])?.url }
  })
)
async function load() {
  if (!can('Q001')) return
  busy.value = true
  error.value = ''
  try {
    rows.value = await list('albums')
  } catch (e) {
    error.value = e.message
  } finally {
    busy.value = false
  }
}
watch(() => can('Q001'), load, { immediate: true })
function edit(row = {}) {
  const { id, name = '', description = '', visibility = '私密', updated } = row
  editing.value = { id, name, description, visibility, updated }
  initial.value = JSON.stringify(editing.value)
  saveError.value = ''
}
async function submit() {
  if (!editing.value.name.trim()) return (saveError.value = '请填写相册名称')
  busy.value = true
  try {
    await save('albums', editing.value)
    editing.value = null
    message.success('相册已保存')
    await load()
  } catch (e) {
    saveError.value = e.message
  } finally {
    busy.value = false
  }
}
async function discard(row) {
  if (row.photos.length) return message.warning('请先移出照片并清空该相册的回收站')
  try {
    await message.confirmDelete('确定删除空相册「' + row.name + '」？', '删除相册')
    await remove('albums', row.id)
    await load()
  } catch (e) {
    if (e instanceof Error) message.error(e.message)
  }
}
</script>
