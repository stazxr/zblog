<script setup>
import { computed, reactive, ref } from 'vue'
import { ElButton, ElForm, ElFormItem, ElInput, ElSwitch, ElSegmented, ElAlert } from 'element-plus'
import { Check } from '@element-plus/icons-vue'
import { usePermission } from '@/utils/usePermission'
import { usePageChanges } from '@/router/pageChanges'
import { MusesMessage as message } from '@/plugins/muses/message'
import { accents } from '@/stores/preferences'
import { config, defaults, imageUrl, saveConfig } from '@/services/adminConfig'
import defaultLogo from '@/assets/images/sidebar-logo.png'

defineOptions({ name: 'AdminConfig' })
const has = usePermission()
const editable = computed(() => has('WEBCU002') && has('WEBCQ002'))
const form = reactive({ ...config })
const busy = ref(false)
const error = ref('')
const changed = computed(() => Object.keys(defaults).some((key) => form[key] !== config[key]))
usePageChanges(() => changed.value)
const modes = [
  { label: '浅色', value: 'light' },
  { label: '深色', value: 'dark' },
  { label: '跟随系统', value: 'system' }
]
const sizes = ['Default', 'Medium', 'Small', 'Mini'].map((value, i) => ({
  value,
  label: ['宽松', '标准', '紧凑', '迷你'][i]
}))
const layout = { collapsed: '收起桌面侧边栏', restore: '刷新后恢复标签页', footer: '显示页脚' }
const widgets = {
  statistics: '数据概览',
  trend: '访问趋势',
  articles: '最近文章',
  todos: '待办事项',
  recent: '最近访问'
}
function reset(values) {
  Object.assign(form, values)
  error.value = ''
}
async function save() {
  if (!editable.value || busy.value) return
  if (!form.title.trim()) return (error.value = '请填写后台名称')
  for (const field of ['logo', 'favicon']) {
    if (form[field] && !imageUrl(form[field])) return (error.value = '图片地址仅支持 HTTP、HTTPS 或站内路径')
  }
  busy.value = true
  error.value = ''
  try {
    await saveConfig({ ...form })
    message.success('后台配置已保存')
  } catch (cause) {
    error.value = cause.message || '保存失败，请重试'
  } finally {
    busy.value = false
  }
}
</script>
<template>
  <section class="admin-config">
    <header>
      <h1>后台配置</h1>
      <p>站点模式 · 其他用户重新进入后台后生效</p>
    </header>
    <el-alert v-if="!editable" type="info" title="当前账号仅可查看配置" :closable="false" />
    <el-form label-position="top" :disabled="busy || !editable" @submit.prevent="save">
      <article>
        <h2>站点标识</h2>
        <div class="brand-preview">
          <img
            :key="form.logo"
            :src="imageUrl(form.logo) || defaultLogo"
            alt=""
            @error="$event.target.src = defaultLogo"
          />
          <div>
            {{ form.title }}<small>{{ form.subtitle }}</small>
          </div>
        </div>
        <div class="fields">
          <el-form-item label="后台名称" required><el-input v-model.trim="form.title" maxlength="30" /></el-form-item>
          <el-form-item label="副标题"><el-input v-model.trim="form.subtitle" maxlength="30" /></el-form-item>
          <el-form-item label="Logo 地址"
            ><el-input v-model.trim="form.logo" placeholder="留空使用默认羽毛图标" clearable
          /></el-form-item>
          <el-form-item label="浏览器图标地址"
            ><el-input v-model.trim="form.favicon" placeholder="留空跟随 Logo" clearable
          /></el-form-item>
        </div>
      </article>
      <article>
        <h2>默认外观</h2>
        <p>个人偏好优先。在右上角个性化设置中恢复默认，即可跟随这里的配置。</p>
        <div class="fields">
          <el-form-item label="外观模式"><el-segmented v-model="form.mode" :options="modes" block /></el-form-item>
          <el-form-item label="布局密度"><el-segmented v-model="form.size" :options="sizes" block /></el-form-item>
        </div>
        <el-form-item label="主题色">
          <button
            v-for="(color, name) in accents"
            :key="name"
            class="swatch"
            type="button"
            :disabled="busy || !editable"
            :title="name"
            :aria-label="name"
            :aria-pressed="form.accent === color"
            :style="{ background: color }"
            @click="form.accent = color"
          >
            <check v-if="form.accent === color" />
          </button>
        </el-form-item>
        <div class="switches">
          <label v-for="(label, key) in layout" :key="key"
            >{{ label }}<el-switch v-model="form[key]" :aria-label="label"
          /></label>
        </div>
      </article>
      <article>
        <h2>首页工作台</h2>
        <p>勾选的模块仍按用户权限显示。页面缓存由权限管理中的“缓存菜单”控制。</p>
        <div class="switches">
          <label v-for="(label, key) in widgets" :key="key"
            >{{ label }}<el-switch v-model="form[key]" :aria-label="label"
          /></label>
        </div>
      </article>
      <article>
        <h2>页脚与水印</h2>
        <div class="fields">
          <el-form-item label="版权说明（{year} 自动替换为当年年份）"
            ><el-input v-model.trim="form.copyright" maxlength="80"
          /></el-form-item>
          <el-form-item label="备案号"><el-input v-model.trim="form.icp" maxlength="50" /></el-form-item>
        </div>
        <el-switch v-model="form.watermark" active-text="显示工作区水印" />
        <el-input
          v-if="form.watermark"
          v-model.trim="form.watermarkText"
          placeholder="留空显示当前用户昵称"
          maxlength="30"
        />
      </article>
    </el-form>
    <footer v-if="editable">
      <span v-if="error" role="alert">{{ error }}</span>
      <el-button :disabled="busy" @click="reset(defaults)">恢复初始值</el-button>
      <el-button :disabled="busy || !changed" @click="reset(config)">撤销修改</el-button>
      <el-button :loading="busy" :disabled="!changed" type="primary" @click="save">保存配置</el-button>
    </footer>
  </section>
</template>
<style scoped>
.admin-config {
  max-width: 1080px;
  margin: auto;
  box-sizing: border-box;
}
h1,
h2 {
  margin: 0;
  font-size: 21px;
}
h2 {
  font-size: 16px;
  margin-bottom: 14px;
}
p {
  color: var(--el-text-color-secondary);
  font-size: 13px;
  margin: 6px 0 16px;
}
article,
footer {
  border: 1px solid var(--admin-line);
  background: var(--el-bg-color);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 14px;
}
.brand-preview {
  display: flex;
  align-items: center;
  gap: 12px;
  background: #28384c;
  border-radius: 8px;
  padding: 14px 18px;
  margin-bottom: 18px;
  color: #eef3fa;
  font-weight: 600;
  overflow-wrap: anywhere;
}
.brand-preview img {
  width: 34px;
  height: 34px;
  object-fit: contain;
}
small {
  display: block;
  color: #bfccda;
  font-weight: 400;
  letter-spacing: 0.14em;
}
.fields,
.switches {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  column-gap: 24px;
}
.switches label {
  display: flex;
  align-items: center;
  justify-content: space-between;
  min-height: 44px;
  border-top: 1px solid var(--admin-line);
}
.swatch {
  margin: 4px 14px 4px 2px;
  border: 0;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  color: white;
  cursor: pointer;
}
.swatch[aria-pressed='true'] {
  outline: 2px solid var(--el-text-color-secondary);
  outline-offset: 2px;
}
.swatch svg {
  display: block;
}
footer {
  position: sticky;
  bottom: 0;
  z-index: 3;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  align-items: center;
  justify-content: flex-end;
  padding: 14px;
  box-shadow: 0 -3px 12px #10204009;
}
footer .el-button {
  margin: 0;
}
[role='alert'] {
  color: var(--el-color-danger);
  margin-right: auto;
  overflow-wrap: anywhere;
}
@media (max-width: 760px) {
  .fields,
  .switches {
    grid-template-columns: minmax(0, 1fr);
  }
  article {
    padding: 14px;
  }
  footer {
    padding: 10px 4px;
    justify-content: center;
    gap: 4px;
  }
  footer .el-button {
    padding-inline: 8px;
  }
}
</style>
