<script setup>
import { ref, onMounted } from 'vue'
import { ElInput, ElButton, ElSelect, ElOption, ElDatePicker, ElTableColumn, ElImage, ElTabs, ElTabPane } from 'element-plus'
import 'element-plus/es/components/input/style/css'
import 'element-plus/es/components/select/style/css'
import 'element-plus/es/components/date-picker/style/css'
import 'element-plus/es/components/image/style/css'
import 'element-plus/es/components/tabs/style/css'
import { files, uploadFile, downloadFile, deleteFile } from '@/api/maintain'
import { getOptions } from '@/api/monitor'
import { MusesMessage as message } from '@/plugins/muses/message'
import { usePermission } from '@/utils/usePermission'
defineOptions({ name:'StorageManagement' })
const can = usePermission()
const providers = ['本地存储','阿里云（OSS）','七牛云（Kodo）','腾讯云（COS）']
const provider = ref(1)
const list = ref()
const picker = ref()
const types = ref([])
const busy = ref(false)
const columns = { fileType:'文件类型', fileSize:'文件大小', fileMd5:'文件 MD5', businessType:'业务类型', createUsername:'上传用户', createTime:'上传时间' }
const query = params => files({ ...params, uploadType:provider.value })
onMounted(async () => {
  try { types.value = await getOptions('FILE_BUSINESS_TYPE_CONFIG') }
  catch (e) { message.error(e.message) }
})
async function execute(task) {
  if (busy.value) return
  busy.value = true
  try { await task() }
  catch (e) { if (e instanceof Error) message.error(e.message) }
  finally { busy.value = false }
}
function upload(event) {
  const [file] = event.target.files
  event.target.value = ''
  if (!file) return
  if (file.size >= 10 * 1024 * 1024) return message.warning('请选择小于 10 MB 的文件')
  execute(async () => {
    await message.confirm('将「' + file.name + '」上传至' + providers[provider.value - 1] + '？','上传文件')
    await uploadFile(provider.value, file)
    message.success('上传成功')
    await list.value.search()
  })
}
function download(row) {
  execute(async () => {
    const blob = await downloadFile(row.fileId)
    const link = document.createElement('a')
    link.download = row.originalFilename
    link.href = URL.createObjectURL(blob)
    link.click()
    setTimeout(() => URL.revokeObjectURL(link.href), 1000)
  })
}
function remove(row) {
  if (row.businessId !== null) return
  execute(async () => {
    await message.confirm('永久删除文件「' + row.originalFilename + '」？','删除文件')
    await deleteFile(row.fileId)
    message.success('文件已删除')
    await list.value.load()
  })
}
</script>
<template>
  <section>
    <ElTabs v-model="provider">
      <ElTabPane v-for="(name,i) in providers" :key="name" :label="name" :name="i+1" :disabled="busy" />
    </ElTabs>
    <input ref="picker" hidden type="file" @change="upload">
    <MusesList :key="provider" ref="list" :query="query">
      <template #filters="{filters,search}">
        <MusesSearchFormItem><ElInput v-model="filters.filename" placeholder="文件名称" clearable /></MusesSearchFormItem>
        <MusesSearchFormItem><ElInput v-model="filters.fileMd5" placeholder="文件 MD5" clearable /></MusesSearchFormItem>
        <MusesSearchFormItem>
          <ElSelect v-model="filters.businessType" placeholder="业务类型" clearable @change="search">
            <ElOption v-for="item in types" :key="item.value" :label="item.name" :value="item.value" />
          </ElSelect>
        </MusesSearchFormItem>
        <MusesSearchFormItem>
          <ElSelect v-model="filters.hasBusiness" placeholder="业务状态" clearable @change="search">
            <ElOption label="有状态" :value="true" /><ElOption label="无状态" :value="false" />
          </ElSelect>
        </MusesSearchFormItem>
        <MusesSearchFormItem v-for="(label,key) in {createStartTime:'上传开始时间',createEndTime:'上传结束时间'}" :key="key">
          <ElDatePicker v-model="filters[key]" type="datetime" :placeholder="label" value-format="YYYY-MM-DD HH:mm:ss"
            :default-time="key === 'createEndTime' ? new Date(2000,0,1,23,59,59) : new Date(2000,0,1)" />
        </MusesSearchFormItem>
      </template>
      <template #actions="{row}">
        <ElButton v-if="can('FILEA002')" type="primary" :disabled="busy" @click="picker.click()">上传</ElButton>
        <ElButton :disabled="!row || busy" @click="download(row)">下载</ElButton>
        <ElButton v-if="can('FILED002')" type="danger" :disabled="row?.businessId !== null || busy" @click="remove(row)">删除</ElButton>
      </template>
      <ElTableColumn label="文件名" min-width="180" show-overflow-tooltip>
        <template #default="{row}">
          <a v-if="/^(https?:\/\/|\/)/i.test(row.fileAccessUrl)" :href="row.fileAccessUrl" target="_blank" rel="noopener">{{ row.originalFilename }}</a>
          <span v-else>{{ row.originalFilename }}</span>
        </template>
      </ElTableColumn>
      <ElTableColumn label="预览" width="80">
        <template #default="{row}">
          <ElImage v-if="row.fileType?.startsWith('image/')" :src="row.fileAccessUrl" :preview-src-list="[row.fileAccessUrl]" preview-teleported fit="cover" />
        </template>
      </ElTableColumn>
      <ElTableColumn v-for="(label,key) in columns" :key="key" :label="label" :prop="key" :min-width="key === 'createTime' ? 165 : 130" show-overflow-tooltip>
        <template #default="{row}">{{ key === 'businessType' ? types.find(t => String(t.value) === String(row[key]))?.name || row[key] : row[key] }}</template>
      </ElTableColumn>
    </MusesList>
  </section>
</template>
<style scoped>
.el-image { width:44px; height:44px; border-radius:4px }
a { color:#1973bc }
</style>
