<script setup>
import { ref, onBeforeUnmount } from 'vue'
import { ElDialog, ElButton } from 'element-plus'
import Cropper from 'cropperjs'
import 'cropperjs/dist/cropper.css'
import 'element-plus/es/components/dialog/style/css'
import { MusesMessage as message } from './message'

const props = defineProps({ upload:{ type:Function, required:true } })
const picker = ref()
const image = ref()
const url = ref('')
const busy = ref(false)
const ready = ref(false)
let cropper
function clear() {
  cropper?.destroy()
  cropper = null
  ready.value = false
  if (url.value) URL.revokeObjectURL(url.value)
  url.value = ''
}
onBeforeUnmount(clear)
function choose(event) {
  const [file] = event.target.files
  event.target.value = ''
  if (!file) return
  if (!['image/jpeg','image/png','image/webp'].includes(file.type)) return message.warning('请选择 JPG、PNG 或 WebP 图片')
  url.value = URL.createObjectURL(file)
}
function start() {
  cropper = new Cropper(image.value, {
    viewMode:1, aspectRatio:1, autoCropArea:1, dragMode:'move', ready:() => { ready.value = true }
  })
}
async function submit() {
  busy.value = true
  try {
    const canvas = cropper.getCroppedCanvas({ width:400, height:400, fillColor:'#fff' })
    const blob = await new Promise(resolve => canvas.toBlob(resolve,'image/jpeg',0.92))
    if (!blob) throw new Error('图片处理失败')
    await props.upload(blob)
    clear()
  } catch (e) { message.error(e.message) }
  finally { busy.value = false }
}
</script>
<template>
  <input ref="picker" hidden type="file" accept="image/jpeg,image/png,image/webp" @change="choose">
  <button class="crop-trigger" type="button" @click="picker.click()"><slot>选择图片</slot></button>
  <ElDialog v-if="url" :model-value="true" title="裁剪头像" width="min(94vw,500px)" :show-close="!busy"
    :close-on-click-modal="false" :close-on-press-escape="!busy" @opened="start" @close="clear">
    <div class="crop"><img ref="image" :src="url" alt="待裁剪头像" @error="message.error('无法读取图片'); clear()"></div>
    <template #footer>
      <ElButton :disabled="busy || !ready" @click="cropper.rotate(90)">旋转</ElButton>
      <ElButton :disabled="busy" @click="clear">取消</ElButton>
      <ElButton type="primary" :disabled="!ready" :loading="busy" @click="submit">保存头像</ElButton>
    </template>
  </ElDialog>
</template>
<style scoped>
.crop-trigger { display:block; margin:auto; padding:0; background:none; border:0; cursor:pointer; color:#2271bb }
.crop { height:min(48vh,350px) }
.crop img { max-width:100% }
</style>
