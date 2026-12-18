<template>
  <input ref="picker" hidden type="file" :accept="acceptImageTypes.join(',')" @change="choose" />
  <button class="crop-trigger" type="button" @click="picker.click()">
    <slot
      ><img
        v-if="modelValue"
        :src="modelValue"
        :width="previewWidth"
        :height="previewHeight"
        style="max-width: 100%; object-fit: contain"
        alt="当前图片"
      /><span
        v-else
        class="upload-tile"
        :style="{ width: (previewWidth || 144) + 'px', height: (previewHeight || previewWidth || 144) + 'px' }"
        ><span aria-hidden="true">＋</span>上传图片</span
      ><span v-if="modelValue">更换图片</span></slot
    >
  </button>
  <el-button v-if="modelValue" link @click="emit('update:modelValue', null)">移除</el-button>
  <el-dialog
    v-if="url"
    :model-value="true"
    :title="upload ? '裁剪头像' : '裁剪图片'"
    width="min(94vw,500px)"
    :show-close="!busy"
    :close-on-click-modal="false"
    :close-on-press-escape="!busy"
    @opened="start"
    @close="clear"
  >
    <div class="crop">
      <img
        ref="image"
        :src="url"
        alt="待裁剪头像"
        @error="
          message.error('无法读取图片');
          clear()
        "
      />
    </div>
    <template #footer>
      <el-button :disabled="busy || !ready" @click="cropper.rotate(90)">旋转</el-button>
      <el-button :disabled="busy" @click="clear">取消</el-button>
      <el-button type="primary" :disabled="!ready" :loading="busy" @click="submit">{{
        upload ? '保存头像' : '确认上传'
      }}</el-button>
    </template>
  </el-dialog>
</template>
<script setup>
import { ref, onBeforeUnmount } from 'vue'
import { ElDialog, ElButton } from 'element-plus'
import Cropper from 'cropperjs'
import 'cropperjs/dist/cropper.css'
import { MusesMessage as message } from '../../message'

import { uploadImage } from '../../utils/uploadImage'
const emit = defineEmits(['update:modelValue', 'success'])
const props = defineProps({
  upload: Function,
  modelValue: String,
  previewWidth: Number,
  previewHeight: Number,
  aspectRatio: { type: Number, default: 1 },
  fixed: { type: Boolean, default: true },
  fixedPreview: Boolean,
  outputWidth: Number,
  outputHeight: Number,
  minWidth: Number,
  minHeight: Number,
  maxSize: Number,
  acceptImageTypes: { type: Array, default: () => ['image/jpeg', 'image/png', 'image/webp'] }
})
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
  if (!props.acceptImageTypes.includes(file.type))
    return message.warning('请选择 ' + props.acceptImageTypes.join('、') + ' 图片')
  if (props.maxSize && file.size > props.maxSize * 1024 * 1024) return message.warning('图片超过大小限制')
  url.value = URL.createObjectURL(file)
}
function start() {
  cropper = new Cropper(image.value, {
    viewMode: 1,
    aspectRatio: props.fixed ? props.aspectRatio : NaN,
    autoCropArea: 1,
    dragMode: 'move',
    ready: () => {
      ready.value = true
    }
  })
}
async function submit() {
  busy.value = true
  try {
    const source = cropper.getImageData()
    if (source.naturalWidth < props.minWidth || source.naturalHeight < props.minHeight)
      return message.warning('原图尺寸过小')
    const canvas = cropper.getCroppedCanvas(
      props.upload
        ? { width: 400, height: 400, fillColor: '#fff' }
        : { width: props.outputWidth, height: props.outputHeight }
    )
    const blob = await new Promise((resolve) => canvas.toBlob(resolve, props.upload ? 'image/jpeg' : 'image/png', 0.92))
    if (!blob) throw new Error('图片处理失败')
    if (props.upload) await props.upload(blob)
    else {
      const file = await uploadImage(blob)
      emit('update:modelValue', file.fileAccessUrl)
      emit('success', file)
    }
    clear()
  } catch (e) {
    message.error(e.message)
  } finally {
    busy.value = false
  }
}
</script>
<style scoped>
.upload-tile {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  max-width: 100%;
  background: #f6f8fb;
  border: 1px dashed #cdd7e5;
  border-radius: 8px;
  color: #687c93;
  box-sizing: border-box;
}
.upload-tile span {
  font: 28px/1 sans-serif;
}
.upload-tile:hover {
  border-color: #409eff;
  color: #2588ed;
  background: #eef6ff;
}
.crop-trigger {
  max-width: 100%;
  display: block;
  margin: auto;
  padding: 0;
  background: none;
  border: 0;
  cursor: pointer;
  color: #2271bb;
}
.crop {
  height: min(48vh, 350px);
}
.crop img {
  max-width: 100%;
}
</style>
