<script setup>
import { ref } from 'vue'
import { ElButton, ElInput, ElInputNumber, ElDialog, ElTableColumn } from 'element-plus'
import 'element-plus/es/components/input/style/css'
import 'element-plus/es/components/input-number/style/css'
import 'element-plus/es/components/dialog/style/css'
import { versions, versionDetail, saveVersion, deleteVersion } from '@/api/maintain'
import { MusesMessage as message } from '@/plugins/muses/message'
import { usePermission } from '@/utils/usePermission'
defineOptions({ name:'VersionManagement' })
const can = usePermission()
const list = ref()
const busy = ref(false)
const visible = ref(false)
const form = ref({})
const columns = { versionName:'版本名称', updateContent:'版本描述', sort:'排序', createUsername:'创建用户', createTime:'创建时间', updateUsername:'更新用户', updateTime:'更新时间' }
async function edit(row) {
  busy.value = true
  try {
    const data = row ? await versionDetail(row.id) : { id:null, versionName:'', updateContent:'', sort:99999 }
    form.value = { id:row?.id ?? null, versionName:data.versionName, updateContent:data.updateContent, sort:data.sort }
    visible.value = true
  } catch (e) { message.error(e.message) }
  finally { busy.value = false }
}
async function submit(row) {
  if (busy.value) return
  busy.value = true
  try {
    if (row) {
      await message.confirm('永久删除版本「' + row.versionName + '」？','删除版本')
      await deleteVersion(row.id)
    } else {
      const data = form.value
      if (!data.versionName?.trim() || !data.updateContent?.trim() || !data.sort) return message.warning('请填写版本名称、排序和修订内容')
      await saveVersion(data)
      visible.value = false
    }
    message.success(row ? '版本已删除' : '版本已保存')
    await list.value.load()
  } catch (e) { if (e instanceof Error) message.error(e.message) }
  finally { busy.value = false }
}
</script>
<template>
  <MusesList ref="list" :query="versions">
    <template #filters="{filters}">
      <MusesSearchFormItem><ElInput v-model="filters.versionName" placeholder="版本名称" clearable /></MusesSearchFormItem>
      <MusesSearchFormItem><ElInput v-model="filters.updateContent" placeholder="版本描述" clearable /></MusesSearchFormItem>
    </template>
    <template #actions="{row}">
      <ElButton v-if="can('VERSA001')" type="success" :disabled="busy" @click="edit()">新增</ElButton>
      <ElButton v-if="can('VERSU001')" type="primary" :disabled="!row || busy" @click="edit(row)">编辑</ElButton>
      <ElButton v-if="can('VERSD001')" type="danger" :disabled="!row || busy" @click="submit(row)">删除</ElButton>
    </template>
    <ElTableColumn v-for="(label,key) in columns" :key="key" :prop="key" :label="label" :min-width="key === 'updateContent' ? 260 : key.endsWith('Time') ? 160 : 100" show-overflow-tooltip />
  </MusesList>
  <ElDialog v-model="visible" :title="form.id == null ? '新增版本' : '编辑版本'" width="min(92vw,560px)" :show-close="!busy" :close-on-click-modal="false" :close-on-press-escape="!busy">
    <label>版本名称<ElInput v-model.trim="form.versionName" maxlength="30" /></label>
    <label>排序 <ElInputNumber v-model="form.sort" :min="1" :max="99999" step-strictly /></label>
    <label>修订内容<ElInput v-model="form.updateContent" type="textarea" :rows="6" maxlength="2000" show-word-limit /></label>
    <template #footer>
      <ElButton :disabled="busy" @click="visible=false">取消</ElButton>
      <ElButton type="primary" :loading="busy" @click="submit()">保存</ElButton>
    </template>
  </ElDialog>
</template>
<style scoped>label { display:block; margin:12px 0; line-height:32px }</style>
