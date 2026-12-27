<template>
  <div>
    <input ref="input" type="file" hidden :accept="accept" @change="upload" />
    <img v-if="modelValue" :src="preview || modelValue" alt="封面预览" />
    <el-button :loading="busy" @click="input.click()">选择图片</el-button>
    <el-button
      v-if="modelValue"
      :disabled="busy"
      @click="
        emit('update:modelValue', null);
        emit('on-remove')
      "
      >移除</el-button
    >
  </div>
</template>
<script setup>
import { uploadImage } from '../../utils/uploadImage'
const props = defineProps({
  modelValue: String,
  accept: { type: String, default: 'image/png,image/jpeg,image/webp,image/gif' }
})
const emit = defineEmits(['update:modelValue', 'on-success', 'on-remove', 'on-error', 'on-start'])
const input = ref()
const busy = ref(false)
const preview = ref('')
function releasePreview() {
  if (preview.value) URL.revokeObjectURL(preview.value)
  preview.value = ''
}
watch(() => props.modelValue, value => {
  if (value !== uploadedUrl) releasePreview()
})
let uploadedUrl = null
onBeforeUnmount(releasePreview)
async function upload(event) {
  const [file] = event.target.files
  event.target.value = ''
  if (!file) return
  if (!props.accept.split(',').includes(file.type)) return MusesMessage.warning('请选择支持的图片格式')
  busy.value = true
  emit('on-start')
  try {
    const result = await uploadImage(file)
    releasePreview()
    uploadedUrl = result.fileAccessUrl
    preview.value = URL.createObjectURL(file)
    emit('update:modelValue', result.fileAccessUrl)
    emit('on-success', result)
  } catch (e) {
    MusesMessage.error(e.message)
    emit('on-error', e)
  } finally {
    busy.value = false
  }
}
</script>
<style scoped>
img {
  display: block;
  max-width: 100%;
  max-height: 180px;
  margin-bottom: 8px;
}
</style>
