<script setup>
import { ref, computed } from 'vue'
import { ElButton, ElInput, ElSegmented, ElSwitch } from 'element-plus'
import MusesDialog from '@/plugins/muses/components/dialog'
import ImagePicker from '../ImagePicker.vue'
import { save } from '@/services/journal'
import { MusesMessage as message } from '@/plugins/muses/message'
const props = defineProps({ record: Object })
const emit = defineEmits(['close', 'saved'])
const form = ref({
  content: '',
  mood: '',
  location: '',
  visibility: '草稿',
  commentable: true,
  pinned: false,
  ...props.record,
  images: [...(props.record.images || [])]
})
const snapshot = () => JSON.stringify({ ...form.value, images: form.value.images.map((pic) => pic.name) })
const initial = snapshot()
const dirty = computed(
  () => snapshot() !== initial || form.value.images.some((pic, i) => pic.url !== props.record.images?.[i]?.url)
)
const busy = ref(false)
const reading = ref(false)
const error = ref('')
function add(files) {
  if (form.value.images.length + files.length > 9) return (error.value = '每条随笔最多添加 9 张图片')
  error.value = ''
  form.value.images.push(...files)
}
async function submit() {
  if (!form.value.content.trim() && !form.value.images.length) return (error.value = '请写下内容或添加图片')
  busy.value = true
  try {
    await save('essays', form.value)
    message.success('随笔已保存')
    emit('saved')
    emit('close')
  } catch (e) {
    error.value = e.message
  } finally {
    busy.value = false
  }
}
</script>
<template>
  <muses-dialog
    :title="record.id ? '编辑随笔' : '写随笔'"
    :width="650"
    editing
    :dirty="dirty"
    :busy="busy || reading"
    :error="error"
    @close="emit('close')"
  >
    <div class="journal-form">
      <el-input
        v-model="form.content"
        type="textarea"
        placeholder="记录此刻的想法…"
        :rows="6"
        maxlength="3000"
        show-word-limit
      />
      <div class="pictures">
        <div v-for="(pic, i) in form.images" :key="i">
          <img :src="pic.url" :alt="pic.name" />
          <button type="button" aria-label="移除图片" @click="form.images.splice(i, 1)">×</button>
        </div>
      </div>
      <div class="filters">
        <image-picker :disabled="form.images.length >= 9 || busy" @busy="reading = $event" @picked="add" /><small
          >{{ form.images.length }} / 9 张</small
        >
      </div>
      <el-input v-model.trim="form.mood" placeholder="心情（选填）" maxlength="20" />
      <el-input v-model.trim="form.location" placeholder="地点（选填）" maxlength="80" />
      <div class="filters">
        <el-segmented v-model="form.visibility" :options="['草稿', '私密', '公开']" />
        <el-switch v-model="form.pinned" active-text="置顶" />
        <el-switch v-model="form.commentable" active-text="允许评论" />
      </div>
    </div>
    <template #footer="{ close }">
      <el-button :disabled="busy || reading" @click="close">取消</el-button>
      <el-button :loading="busy" :disabled="reading" type="primary" @click="submit">保存随笔</el-button>
    </template>
  </muses-dialog>
</template>
