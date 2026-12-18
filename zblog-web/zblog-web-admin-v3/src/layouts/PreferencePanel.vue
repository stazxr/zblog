<template>
  <button class="preferences-trigger" aria-label="个性化设置" @click="open = true"><setting /></button>
  <el-drawer v-model="open" append-to-body title="个性化设置" size="min(380px, 100vw)" class="preferences">
    <h3>外观模式</h3>
    <el-segmented v-model="prefs.mode" :options="modes" block aria-label="外观模式" />
    <h3>主题色</h3>
    <div class="palette">
      <button
        v-for="(color, name) in accents"
        :key="name"
        :aria-label="name"
        :title="name"
        :aria-pressed="prefs.accent === color"
        :style="{ background: color }"
        @click="prefs.accent = color"
      >
        <check v-if="prefs.accent === color" />
      </button>
    </div>
    <h3>桌面导航</h3>
    <div class="layouts" role="group" aria-label="桌面导航">
      <button
        v-for="item in layouts"
        :key="item.value"
        :aria-pressed="prefs.layout === item.value"
        @click="prefs.layout = item.value"
      >
        <span class="preview" :class="item.value" aria-hidden="true"
          ><i /><i v-if="item.value === 'double'" /><i
        /></span>
        {{ item.label }}
      </button>
    </div>
    <h3>布局密度</h3>
    <el-segmented v-model="prefs.size" :options="density" block aria-label="布局密度" />
    <h3>页面缓存上限</h3>
    <el-segmented v-model="prefs.cacheLimit" :options="cacheLimits" block aria-label="页面缓存上限" />
    <p class="cache-note">仅缓存已开启菜单缓存的页面。超出上限时优先释放久未访问的页面，保留未保存的修改。</p>
    <h3>工作台模块</h3>
    <div class="dashboard-panels">
      <el-checkbox
        v-for="(label, key) in dashboardPanels"
        :key="key"
        :model-value="!prefs.dashboardHidden.includes(key)"
        @change="
          (visible) =>
            (prefs.dashboardHidden = visible
              ? prefs.dashboardHidden.filter((item) => item !== key)
              : [...prefs.dashboardHidden, key])
        "
      >
        {{ label }}
      </el-checkbox>
    </div>
    <h3>工作区</h3>
    <label>收起桌面侧边栏<el-switch v-model="prefs.collapsed" aria-label="收起桌面侧边栏" /></label>
    <label>刷新后恢复标签页<el-switch v-model="prefs.restore" aria-label="刷新后恢复标签页" /></label>
    <label>显示待办角标<el-switch v-model="prefs.menuBadges" aria-label="显示待办角标" /></label>
    <label>显示页脚<el-switch v-model="prefs.footer" aria-label="显示页脚" /></label>
    <template #footer>
      <el-button @click="resetPreferences">恢复默认</el-button>
      <el-button type="primary" @click="open = false">完成</el-button>
    </template>
  </el-drawer>
</template>
<script setup>
import { ref } from 'vue'
import { ElButton, ElCheckbox, ElDrawer, ElSwitch, ElSegmented } from 'element-plus'
import { Setting, Check } from '@element-plus/icons-vue'
import { accents, cacheLimits, dashboardPanels, prefs, resetPreferences } from '@/stores/preferences'

const open = ref(false)
const layouts = [
  { value: 'classic', label: '经典布局' },
  { value: 'double', label: '双栏布局' }
]
const modes = [
  { label: '浅色', value: 'light' },
  { label: '深色', value: 'dark' },
  { label: '跟随系统', value: 'system' }
]
const density = ['Default', 'Medium', 'Small', 'Mini'].map((value, i) => ({
  value,
  label: ['宽松', '标准', '紧凑', '迷你'][i]
}))
</script>
<style scoped>
.dashboard-panels {
  display: grid;
  grid-template-columns: 1fr 1fr;
}
.dashboard-panels :deep(label) {
  min-height: 32px;
  border: 0;
}
.cache-note {
  font-size: 12px;
  line-height: 1.6;
  color: var(--el-text-color-secondary);
}
h3 {
  font-size: 14px;
  margin: 24px 0 12px;
}
h3:first-child {
  margin-top: 0;
}
.palette,
label {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.palette button {
  border: none;
  border-radius: 50%;
  width: 38px;
  height: 38px;
  cursor: pointer;
  color: white;
}
.palette button[aria-pressed='true'] {
  outline: 2px solid var(--el-color-primary);
  outline-offset: 3px;
}
.palette svg {
  display: block;
  width: 20px;
  margin: auto;
}
label {
  min-height: 48px;
  border-bottom: 1px solid var(--el-border-color-lighter);
}
.el-segmented {
  min-height: 40px;
}
.layouts {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}
.layouts button {
  padding: 10px;
  background: var(--el-bg-color);
  border: 1px solid var(--el-border-color);
  border-radius: 8px;
  cursor: pointer;
  color: inherit;
  font: inherit;
}
.layouts button[aria-pressed='true'] {
  border-color: var(--admin-active, var(--accent));
  color: var(--admin-active, var(--accent));
  background: var(--admin-tint);
}
.preview {
  height: 54px;
  display: flex;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 8px;
  background: var(--el-fill-color);
}
.preview i:first-child {
  width: 29%;
  background: #314761;
}
.preview.double i:first-child {
  width: 13%;
  background: #1f3046;
}
.preview.double i:nth-child(2) {
  width: 25%;
  background: #536b87;
}
.preview i:last-child {
  flex: 1;
  border-top: 10px solid var(--el-bg-color);
  margin: 1px;
  box-shadow: inset 0 4px var(--el-border-color-lighter);
}
</style>
