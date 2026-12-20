<template>
  <asset-picker v-if="library" ref="picker" headless @choose="insertAsset" />
  <input ref="video" type="file" hidden accept="video/mp4,video/webm" @change="media($event, true)" />
  <input ref="attachment" type="file" hidden @change="media($event, false)" />
  <md-editor
    :theme="editorTheme"
    ref="editor"
    :model-value="modelValue || ''"
    :style="{ height: device === 'mobile' ? '62dvh' : height + 'px' }"
    :preview="device !== 'mobile'"
    :toolbars="tools"
    :sanitize="previewHtml"
    no-prettier
    no-echarts
    code-foldable
    :footers="['markdownTotal', '=', 'scrollSwitch']"
    placeholder="开始写作，或粘贴 Markdown 内容…"
    @update:model-value="emit('update:modelValue', $event)"
    @on-upload-img="images"
    @on-save="emit('save')"
  >
    <template #defToolbars>
      <normal-toolbar title="上传视频" @on-click="video.click()"
        ><template #trigger><video-camera style="width: 18px" /></template
      ></normal-toolbar>
      <normal-toolbar title="上传附件" @on-click="attachment.click()"
        ><template #trigger><paperclip style="width: 18px" /></template
      ></normal-toolbar>
      <normal-toolbar title="段落缩进" @on-click="indent"
        ><template #trigger><d-arrow-right style="width: 18px" /></template
      ></normal-toolbar>
      <normal-toolbar title="下载 Markdown" @on-click="download"
        ><template #trigger><download-icon style="width: 18px" /></template
      ></normal-toolbar>
      <normal-toolbar v-if="library" title="从素材库插入图片" @on-click="picker.showLibrary()">
        <template #trigger><picture-filled style="width: 18px" /></template>
      </normal-toolbar>
    </template>
  </md-editor>
</template>
<script setup>
import { editorTheme } from '@/stores/preferences'
import { ref } from 'vue'
import { MdEditor, NormalToolbar } from 'md-editor-v3'
import { Paperclip, VideoCamera, Download as DownloadIcon, DArrowRight } from '@element-plus/icons-vue'
import { previewHtml } from './markdown'
import AssetPicker from '@/components/AssetPicker.vue'
import { PictureFilled } from '@element-plus/icons-vue'
import { MusesMessage as message } from '../../message'
import { useDevice } from '@/utils/useDevice'

const props = defineProps({
  library: Boolean,
  title: String,
  modelValue: String,
  height: Number,
  uploadImage: Function,
  uploadVideo: Function,
  uploadAttachment: Function
})
const emit = defineEmits(['update:modelValue', 'save'])
const editor = ref()
const video = ref()
const picker = ref()
function insertAsset(item) {
  const url = item.url.replaceAll(')', '%29').replaceAll('(', '%28')
  editor.value?.insert(() => ({ targetValue: '![](' + url + ')', select: false }))
}
const attachment = ref()
const device = useDevice()
const tools = [
  'title',
  'quote',
  '-',
  'bold',
  'italic',
  'underline',
  'strikeThrough',
  'sup',
  'sub',
  '-',
  'unorderedList',
  'orderedList',
  'task',
  2,
  '-',
  'link',
  'image',
  ...(props.library ? [4] : []),
  0,
  1,
  'table',
  '-',
  'codeRow',
  'code',
  'mermaid',
  'katex',
  '-',
  'revoke',
  'next',
  'save',
  3,
  '=',
  'catalog',
  'preview',
  'previewOnly',
  'htmlPreview',
  'pageFullscreen',
  'fullscreen'
]

function indent() {
  editor.value.insert((selected) => ({
    targetValue: '\n::: indent\n' + (selected || '缩进段落') + '\n:::\n',
    select: false
  }))
}
function download() {
  const link = document.createElement('a')
  link.download = (props.title || '未命名文章').replace(/[\\/:*?"<>|]/g, '_') + '.md'
  link.href = URL.createObjectURL(new Blob([props.modelValue || ''], { type: 'text/markdown;charset=utf-8' }))
  link.click()
  setTimeout(() => URL.revokeObjectURL(link.href), 1000)
}

async function images(files, insert) {
  const urls = []
  for (const file of files) {
    try {
      const result = await props.uploadImage(file)
      if (result.url) urls.push(result.url)
    } catch (e) {
      message.error(e.message)
    }
  }
  if (urls.length) insert(urls)
}
async function media(event, isVideo) {
  const [file] = event.target.files
  event.target.value = ''
  if (!file) return
  try {
    const result = await (isVideo ? props.uploadVideo(file) : props.uploadAttachment(file))
    if (!result.url) throw new Error('上传未返回文件地址')
    const url = encodeURI(result.url).replaceAll(')', '%29').replaceAll('(', '%28')
    const name = (result.name || file.name).replace(/[[\]\n]/g, '')
    const targetValue = isVideo ? '\n<video controls src="' + url + '"></video>\n' : '[' + name + '](' + url + ')'
    editor.value?.insert(() => ({ targetValue, select: false }))
  } catch (e) {
    message.error(e.message)
  }
}
</script>
