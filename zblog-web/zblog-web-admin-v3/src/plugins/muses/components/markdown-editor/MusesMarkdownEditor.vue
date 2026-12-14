<script setup>
import { ref } from 'vue'
import { MdEditor, NormalToolbar } from 'md-editor-v3'
import { Paperclip, VideoCamera } from '@element-plus/icons-vue'
import { sanitize } from './markdown'
import { MusesMessage as message } from '../../message'
import { useDevice } from '@/utils/useDevice'

const props = defineProps({
  modelValue:String, height:Number, uploadImage:Function, uploadVideo:Function, uploadAttachment:Function
})
const emit = defineEmits(['update:modelValue','save'])
const editor = ref()
const video = ref()
const attachment = ref()
const device = useDevice()
const tools = ['title','quote','-','bold','italic','underline','strikeThrough','-','unorderedList','orderedList','task','-','link','image',0,1,'table','codeRow','code','-','revoke','next','save','=','preview','pageFullscreen','fullscreen']

async function images(files,insert) {
  const urls = []
  for (const file of files) {
    try {
      const result = await props.uploadImage(file)
      if (result.url) urls.push(result.url)
    } catch (e) { message.error(e.message) }
  }
  if (urls.length) insert(urls)
}
async function media(event,isVideo) {
  const [file] = event.target.files
  event.target.value = ''
  if (!file) return
  try {
    const result = await (isVideo ? props.uploadVideo(file) : props.uploadAttachment(file))
    if (!result.url) throw new Error('上传未返回文件地址')
    const url = encodeURI(result.url).replaceAll(')','%29').replaceAll('(','%28')
    const name = (result.name || file.name).replace(/[[\]\n]/g,'')
    const targetValue = isVideo ? '\n<video controls src="' + url + '"></video>\n' : '[' + name + '](' + url + ')'
    editor.value?.insert(() => ({ targetValue, select:false }))
  } catch (e) { message.error(e.message) }
}
</script>
<template>
  <input ref="video" type="file" hidden accept="video/*" @change="media($event,true)">
  <input ref="attachment" type="file" hidden @change="media($event,false)">
  <MdEditor ref="editor" :model-value="modelValue || ''" :style="{height:device === 'mobile' ? '62dvh' : height+'px'}"
    :preview="device !== 'mobile'" :toolbars="tools" :sanitize="sanitize" :footers="[]"
    @update:model-value="emit('update:modelValue',$event)" @on-upload-img="images" @on-save="emit('save')">
    <template #defToolbars>
      <NormalToolbar title="上传视频" @on-click="video.click()"><template #trigger><VideoCamera style="width:18px" /></template></NormalToolbar>
      <NormalToolbar title="上传附件" @on-click="attachment.click()"><template #trigger><Paperclip style="width:18px" /></template></NormalToolbar>
    </template>
  </MdEditor>
</template>
