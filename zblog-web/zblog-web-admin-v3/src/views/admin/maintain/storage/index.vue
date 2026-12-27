<template>
  <section>
    <el-tabs v-model="provider">
      <el-tab-pane v-for="(name, i) in providers" :key="name" :label="name" :name="i + 1" :disabled="busy" />
    </el-tabs>
    <input ref="picker" hidden type="file" @change="upload" />
    <muses-list :tools="tools" :key="provider" ref="list" :query="query">
      <template #filters="{ filters, search }">
        <muses-search-form-item
          ><el-input v-model="filters.filename" placeholder="文件名称" clearable
        /></muses-search-form-item>
        <muses-search-form-item
          ><el-input v-model="filters.fileMd5" placeholder="文件 MD5" clearable
        /></muses-search-form-item>
        <muses-search-form-item>
          <el-select v-model="filters.businessType" placeholder="业务类型" clearable @change="search">
            <el-option v-for="item in types" :key="item.value" :label="item.name" :value="item.value" />
          </el-select>
        </muses-search-form-item>
        <muses-search-form-item>
          <el-select v-model="filters.hasBusiness" placeholder="业务状态" clearable @change="search">
            <el-option label="有状态" :value="true" /><el-option label="无状态" :value="false" />
          </el-select>
        </muses-search-form-item>
        <muses-search-form-item
          v-for="(label, key) in { createStartTime: '上传开始时间', createEndTime: '上传结束时间' }"
          :key="key"
        >
          <el-date-picker
            v-model="filters[key]"
            type="datetime"
            :placeholder="label"
            value-format="YYYY-MM-DD HH:mm:ss"
            :default-time="key === 'createEndTime' ? new Date(2000, 0, 1, 23, 59, 59) : new Date(2000, 0, 1)"
          />
        </muses-search-form-item>
      </template>
      <template #actions="{ row }">
        <el-button v-perm="'FILEA002'" type="primary" :disabled="busy" @click="picker.click()">上传</el-button>
        <el-button :disabled="!row || busy" @click="download(row)">下载</el-button>
        <el-button
          v-perm="'FILED002'"
          :disabled="row?.businessId !== null || busy"
          @click="remove(row)"
          type="danger"
          plain
          :icon="btnDelete"
          >删除</el-button
        >
      </template>
      <el-table-column
        :width="tools.widths['文件名']"
        v-if="tools.show('文件名')"
        label="文件名"
        min-width="180"
        show-overflow-tooltip
      >
        <template #default="{ row }">
          <a
            v-if="/^(https?:\/\/|\/)/i.test(row.fileAccessUrl)"
            :href="imageUrl(row)"
            target="_blank"
            rel="noopener"
            >{{ row.originalFilename }}</a
          >
          <span v-else>{{ row.originalFilename }}</span>
        </template>
      </el-table-column>
      <el-table-column v-if="tools.show('预览')" label="预览" :width="tools.widths['预览'] ?? 80">
        <template #default="{ row }">
          <el-image
            v-if="row.fileType?.startsWith('image/')"
            :src="imageUrl(row)"
            :preview-src-list="[imageUrl(row)]"
            preview-teleported
            fit="cover"
          />
        </template>
      </el-table-column>
      <el-table-column
        :width="tools.widths[key]"
        v-for="(label, key) in tools.visible(columns)"
        :key="key"
        :label="label"
        :prop="key"
        :min-width="key === 'createTime' ? 165 : 130"
        show-overflow-tooltip
      >
        <template #default="{ row }">{{
          key === 'businessType' ? types.find((t) => String(t.value) === String(row[key]))?.name || row[key] : row[key]
        }}</template>
      </el-table-column>
    </muses-list>
  </section>
</template>
<script setup>
import { Delete as btnDelete } from '@element-plus/icons-vue'
import { files, uploadFile, downloadFile, deleteFile } from '@/services/maintain'
import monitorApi from '@/api/monitor'
const { getOptions } = monitorApi
defineOptions({ name: 'Storage' })
const providers = ['本地存储', '阿里云（OSS）', '七牛云（Kodo）', '腾讯云（COS）']
const provider = ref(1)
const list = ref()
const picker = ref()
const types = ref([])
const busy = ref(false)
const columns = {
  fileType: '文件类型',
  fileSize: '文件大小',
  fileMd5: '文件 MD5',
  businessType: '业务类型',
  createUsername: '上传用户',
  createTime: '上传时间'
}
const query = (params) => files({ ...params, uploadType: provider.value })
onMounted(async () => {
  try {
    types.value = await getOptions('FILE_BUSINESS_TYPE_CONFIG')
  } catch (e) {
    MusesMessage.error(e.message)
  }
})
async function execute(task) {
  if (busy.value) return
  busy.value = true
  try {
    await task()
  } catch (e) {
    if (e instanceof Error) MusesMessage.error(e.message)
  } finally {
    busy.value = false
  }
}
function upload(event) {
  const [file] = event.target.files
  event.target.value = ''
  if (!file) return
  if (file.size >= 10 * 1024 * 1024) return MusesMessage.warning('请选择小于 10 MB 的文件')
  execute(async () => {
    await MusesMessage.confirm('将「' + file.name + '」上传至' + providers[provider.value - 1] + '？', '上传文件')
    await uploadFile(provider.value, file)
    MusesMessage.success('上传成功')
    await list.value.search()
  })
}
// /file 不携带作用域为 /api 的登录 Cookie，未公开的图片需使用鉴权预览。
function imageUrl(row) {
  return /^image\/(jpeg|png|gif|webp|avif|bmp)$/.test(row.fileType)
    ? '/api/file/previewImage?fileId=' + encodeURIComponent(row.fileId)
    : row.fileAccessUrl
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
    await MusesMessage.confirmDelete('永久删除文件「' + row.originalFilename + '」？', '删除文件')
    await deleteFile(row.fileId)
    MusesMessage.success('文件已删除')
    await list.value.load()
  })
}

const tools = useTableTools('storage', { 文件名: '文件名', 预览: '预览', ...columns })
</script>
<style scoped>
.el-image {
  width: 44px;
  height: 44px;
  border-radius: 4px;
}
a {
  color: #1973bc;
}
</style>
