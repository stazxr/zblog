<template>
  <section class="overview">
    <header>
      <div><h2>助手概览</h2><span>小隅 · {{ data?.model }}</span></div>
      <el-button :loading="busy" @click="load">刷新</el-button>
    </header>
    <el-alert v-if="failed" title="无法读取概览，请检查服务和数据表。" type="error" :closable="false" />
    <template v-else-if="data">
      <el-tag :type="data.enabled && data.configured ? 'success' : 'warning'">
        {{ !data.enabled ? '对话已关闭' : data.configured ? '对话已启用 · 密钥已配置' : '等待配置密钥' }}
      </el-tag>
      <div class="grid">
        <article v-for="[key,title] in fields" :key="key"><span>{{ title }}</span><strong>{{ Number(data[key]).toLocaleString() }}</strong></article>
      </div>
      <article>
        <b>今日请求完成情况</b>
        <el-progress :percentage="rate" :stroke-width="10" />
        <span v-if="Number(data.requests)">未完成 {{ data.requests - data.successes }} 次，包含进行中、失败及中断。已返回用量 {{ data.metered }} 次。</span>
        <span v-else>今天还没有模型请求。</span>
      </article>
    </template>
  </section>
</template>
<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElAlert, ElButton, ElProgress, ElTag } from 'element-plus'
import api from '@/api/aiAdmin'
defineOptions({ name: 'AiOverview' })
const fields = [['requests','今日请求'], ['successes','今日成功'], ['tokens','今日已计量 Token'], ['sessions','保留会话'], ['users','有会话的账号']]
const busy = ref(false)
const failed = ref(false)
const data = ref()
const rate = computed(() => Number(data.value.requests) ? Math.min(100, Math.round(100 * data.value.successes / data.value.requests)) : 0)
async function load() {
  busy.value = true
  try {
    data.value = await api.overview()
    failed.value = false
  } catch {
    failed.value = true
  } finally {
    busy.value = false
  }
}
onMounted(load)
</script>
<style scoped>
.overview { padding:20px; }
header { display:flex; align-items:center; justify-content:space-between; margin-bottom:14px; }
h2 { margin:0 0 6px; font-size:21px; }
span { color:var(--el-text-color-secondary); font-size:13px; }
.grid { display:grid; grid-template-columns:repeat(auto-fit,minmax(155px,1fr)); gap:14px; margin:20px 0; }
article { border-radius:12px; background:var(--el-bg-color); padding:20px; border:1px solid var(--el-border-color-light); }
strong { display:block; margin-top:12px; font-size:25px; }
.el-progress { margin:18px 0; }
</style>
