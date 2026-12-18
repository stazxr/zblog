<template>
  <header>
    <el-button :disabled="busy || reading" @click="emit('back')">返回相册</el-button>
    <strong>{{ album.name }}</strong><small>{{ album.visibility }}</small>
  </header>
  <p v-if="album.description" class="thought">{{ album.description }}</p>
  <div class="filters">
    <el-segmented v-model="tab" :options="['照片', '回收站']" :disabled="busy || reading" />
    <image-picker v-if="!trash && manage" :disabled="busy" @busy="reading = $event" @picked="update('add', $event)" />
    <small>{{ items.length }} 张 · 已选 {{ selected.length }} 张</small>
    <el-button
      v-if="items.length"
      link
      :disabled="busy"
      @click="selected = selected.length === items.length ? [] : items.map((p) => p.id)"
      >{{ selected.length === items.length ? '取消全选' : '全选' }}</el-button
    >
  </div>
  <div v-if="selected.length && !reading" class="filters">
    <template v-if="!trash && manage">
      <el-button :disabled="busy || selected.length !== 1" @click="update('cover')">设为封面</el-button>
      <el-select v-if="others.length" v-model="target" placeholder="目标相册" :disabled="busy">
        <el-option v-for="a in others" :key="a.id" :value="a.id" :label="a.name + ' · ' + a.visibility" />
      </el-select>
      <el-button v-if="others.length" :disabled="busy || !target" @click="update('move')">移动</el-button>
    </template>
    <el-button v-if="trash && manage" :disabled="busy" @click="update('restore')">恢复</el-button>
    <el-button v-if="discard" type="danger" plain :disabled="busy" @click="update(trash ? 'purge' : 'trash')">{{
      trash ? '永久删除' : '移入回收站'
    }}</el-button>
  </div>
  <muses-empty v-if="!items.length" :description="trash ? '回收站为空' : '相册中暂无照片'" />
  <el-checkbox-group v-model="selected" class="gallery">
    <article v-for="(photo, i) in items" :key="photo.id">
      <el-image
        :src="photo.url"
        :alt="photo.name"
        fit="cover"
        lazy
        preview-teleported
        :preview-src-list="urls"
        :initial-index="i"
      />
      <div class="meta">
        <el-checkbox :value="photo.id" :disabled="busy" :aria-label="photo.name" /> <span>{{ photo.name }}</span><small
          v-if="photo.id === album.coverId"
          >封面</small
        >
      </div>
    </article>
  </el-checkbox-group>
</template>
<script setup>
import { computed, ref, watch } from 'vue'
import { ElButton, ElCheckbox, ElCheckboxGroup, ElImage, ElSelect, ElOption, ElSegmented } from 'element-plus'
import { photos } from '@/services/journal'
import { MusesMessage as message } from '@/plugins/muses/message'
import ImagePicker from '../ImagePicker.vue'

const props = defineProps({ album: Object, albums: Array, can: Function })
const emit = defineEmits(['back', 'changed'])
const manage = computed(() => props.can('U002'))
const discard = computed(() => props.can('D002'))
const tab = ref('照片')
const selected = ref([])
const target = ref('')
const busy = ref(false)
const reading = ref(false)
const trash = computed(() => tab.value === '回收站')
const items = computed(() => props.album.photos.filter((pic) => !!pic.deleted === trash.value))
const urls = computed(() => items.value.map((item) => item.url))
const others = computed(() => props.albums.filter((a) => a.id !== props.album.id))
watch([tab, () => props.album], () => {
  selected.value = []
  target.value = ''
})
async function update(action, files) {
  if (busy.value || !(['purge', 'trash'].includes(action) ? discard.value : manage.value)) return
  busy.value = true
  const ids = selected.value.slice()
  try {
    const destination = others.value.find((a) => a.id === target.value)
    if (action === 'move') {
      if (!destination) return message.warning('请选择目标相册')
      await message.confirm(
        '将 ' + ids.length + ' 张照片移至' + destination.visibility + '相册「' + destination.name + '」？',
        '移动照片'
      )
    }
    if (action === 'trash') await message.confirmDelete('将选中的 ' + ids.length + ' 张照片移至回收站？', '移入回收站')
    if (action === 'purge')
      await message.confirmDelete('永久删除 ' + ids.length + ' 张照片后将无法恢复，确认继续？', '永久删除')
    await photos(
      props.album.id,
      action,
      action === 'add' ? { files } : { ids, targetId: action === 'move' ? target.value : undefined }
    )
    selected.value = []
    message.success('相册已更新')
    emit('changed')
  } catch (e) {
    if (e instanceof Error) message.error(e.message)
  } finally {
    busy.value = false
  }
}
</script>
