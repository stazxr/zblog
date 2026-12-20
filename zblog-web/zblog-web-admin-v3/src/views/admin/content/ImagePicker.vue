<template>
  <input ref="input" type="file" hidden multiple accept="image/jpeg,image/png,image/webp,image/gif" @change="pick" />
  <el-button v-if="has('JRNLA001')" :disabled="disabled" :loading="busy" @click="input.click()">上传图片</el-button>
  <asset-picker :disabled="disabled || busy" @choose="item => emit('picked', [{url:'/api/journal/image?id='+item.id,name:item.name}])"/>
</template>
<script setup>
import AssetPicker from '@/components/AssetPicker.vue'
import { ref } from 'vue'
import { ElButton } from 'element-plus'
import { image } from '@/services/journal'
import { usePermission } from '@/utils/usePermission'
const has = usePermission()
import { MusesMessage } from '@/plugins/muses/message'
defineProps({ disabled: Boolean })
const emit = defineEmits(['picked', 'busy'])
const input = ref()
const busy = ref(false)
async function pick(event) {
  const files = Array.from(event.target.files)
  event.target.value = ''
  if (!files.length) return
  if (files.length > 20) return MusesMessage.warning('每次最多选择 20 张图片')
  busy.value = true
  emit('busy', true)
  try {
    const result = []
    for (const file of files) result.push({ url: await image(file), name: file.name })
    emit('picked', result)
  } catch (e) {
    MusesMessage.error(e.message || '图片读取失败')
  } finally {
    busy.value = false
    emit('busy', false)
  }
}
</script>
