<template>
  <muses-list :tools="tools" ref="list" :query="versions">
    <template #filters="{ filters }">
      <muses-search-form-item
        ><el-input v-model="filters.versionName" placeholder="版本名称" clearable
      /></muses-search-form-item>
      <muses-search-form-item
        ><el-input v-model="filters.updateContent" placeholder="版本描述" clearable
      /></muses-search-form-item>
      <muses-search-form-item>
        <el-select v-model="filters.published" placeholder="发布状态" clearable>
          <el-option label="草稿" :value="false" />
          <el-option label="已发布" :value="true" />
        </el-select>
      </muses-search-form-item>
    </template>
    <template #actions="{ row }">
      <el-button v-perm="'VERSA001'" :disabled="busy" @click="edit()" type="primary" :icon="btnPlus">新增</el-button>
      <el-button v-perm="'VERSU001'" :disabled="!row || busy" @click="edit(row)" plain :icon="btnEdit"
        >编辑</el-button
      >
      <el-button
        v-perm="'VERSD001'"
        :disabled="!row || !!row.publishedTime || busy"
        @click="submit(row)"
        type="danger"
        plain
        :icon="btnDelete"
        >删除</el-button
      >
    </template>
    <el-table-column label="发布状态" width="110">
      <template #default="{ row }">
        <el-tag :type="row.publishedTime ? 'success' : 'info'">{{ row.publishedTime ? '已发布' : '草稿' }}</el-tag>
      </template>
    </el-table-column>
    <el-table-column
      :width="tools.widths[key]"
      v-for="(label, key) in tools.visible(columns)"
      :key="key"
      :prop="key"
      :label="label"
      :min-width="key === 'updateContent' ? 260 : key.endsWith('Time') || key === 'publishedTime' ? 170 : 100"
      show-overflow-tooltip
    />
  </muses-list>
  <muses-dialog
    v-if="visible"
    editing
    :busy="busy"
    :title="form.id == null ? '新增版本' : '编辑版本'"
    :width="560"
    @close="visible = false"
  >
    <muses-form ref="editor" :model="form">
      <el-form-item
        label="版本名称"
        prop="versionName"
        :rules="{ required: true, whitespace: true, message: '请输入版本名称' }"
      >
        <el-input v-model.trim="form.versionName" maxlength="30" show-word-limit />
      </el-form-item>
      <el-form-item label="后台排序" prop="sort" :rules="{ required: true, message: '请填写排序' }"
        ><el-input-number v-model="form.sort" :min="1" :max="99999" step-strictly
      /></el-form-item>
      <el-form-item
        label="修订内容"
        prop="updateContent"
        :rules="{ required: true, whitespace: true, message: '请输入修订内容' }"
        ><el-input v-model="form.updateContent" type="textarea" :rows="6" maxlength="2000" show-word-limit
      /></el-form-item>
      <el-form-item label="门户公开" prop="published">
        <el-switch v-model="form.published" />
        <span class="ml-2">{{ form.published ? '保存后在更新日志中公开' : '仅后台可见，已发布版本将撤回' }}</span>
      </el-form-item>
    </muses-form>
    <template #footer>
      <el-button :disabled="busy" @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="busy" @click="submit()">保存</el-button>
    </template>
  </muses-dialog>
</template>
<script setup>
import { Plus as btnPlus, Edit as btnEdit, Delete as btnDelete } from '@element-plus/icons-vue'
import MusesForm from '@/plugins/muses/components/form'
import { versions, versionDetail, saveVersion, deleteVersion } from '@/services/maintain'
defineOptions({ name: 'Version' })
const list = ref()
const busy = ref(false)
const visible = ref(false)
const form = ref({})
const columns = {
  versionName: '版本名称',
  updateContent: '版本描述',
  publishedTime: '发布时间',
  sort: '后台排序',
  createUsername: '创建用户',
  createTime: '创建时间',
  updateUsername: '更新用户',
  updateTime: '更新时间'
}
const editor = ref()
async function edit(row) {
  busy.value = true
  try {
    const data = row ? await versionDetail(row.id) : { id: null, versionName: '', updateContent: '', sort: 99999 }
    form.value = {
      id: row?.id ?? null,
      versionName: data.versionName,
      updateContent: data.updateContent,
      version: data.version,
      published: !!data.publishedTime,
      sort: data.sort
    }
    visible.value = true
  } catch (e) {
    MusesMessage.error(e.message)
  } finally {
    busy.value = false
  }
}
async function submit(row) {
  if (busy.value) return
  busy.value = true
  try {
    if (!row && !(await editor.value.validate())) return
    if (row) {
      await MusesMessage.confirmDelete('永久删除版本「' + row.versionName + '」？', '删除版本')
      await deleteVersion(row.id, row.version)
    } else {
      const data = form.value
      if (!data.versionName?.trim() || !data.updateContent?.trim() || !data.sort)
        return MusesMessage.warning('请填写版本名称、排序和修订内容')
      await saveVersion({ ...data, updateContent: data.updateContent.trim() })
      visible.value = false
    }
    MusesMessage.success(row ? '版本已删除' : '版本已保存')
    await list.value.load()
  } catch (e) {
    if (e instanceof Error) MusesMessage.error(e.message)
  } finally {
    busy.value = false
  }
}

const tools = useTableTools('maintain-version', columns)
</script>
<style scoped>
label {
  display: block;
  margin: 12px 0;
  line-height: 32px;
}
</style>
