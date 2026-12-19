<template>
  <section class="operations checks">
    <div class="op-head">
      <h1>服务检查</h1>
      <el-button type="primary" :loading="busy" @click="check">{{ results.length ? '重新检查' : '检查全部服务' }}</el-button>
    </div>
    <p>检查数据库、缓存、邮件、当前存储与百炼接口。不会发送邮件或调用模型生成内容。</p>
    <el-alert v-if="error" type="error" :title="error" :closable="false" />
    <div v-if="time" class="summary">上次检查 {{ time }} · 正常 {{ count('ok') }} 项 · 异常 {{ count('error') }} 项 · 未确认 {{ count('unknown') }} 项</div>
    <div class="grid">
      <article v-for="(name, index) in names" :key="name">
        <header><el-icon><component :is="icons[index]" /></el-icon><strong>{{ name }}</strong>
          <el-tag :type="busy ? 'info' : types[result(name)?.status] || 'info'">
            {{ busy ? '检查中' : labels[result(name)?.status] || '待检查' }}
          </el-tag>
        </header>
        <p>{{ result(name)?.detail || descriptions[index] }}</p>
        <small v-if="result(name)">耗时 {{ result(name).elapsed }} ms</small>
      </article>
    </div>
    <p class="op-note">检查结果从异常恢复或首次出现异常时会写入消息中心。云存储检查读取已有样本，不上传测试文件。</p>
  </section>
</template>
<script setup>
import { ref } from 'vue'
import { ElButton, ElTag, ElIcon, ElAlert } from 'element-plus'
import { Coin, Lightning, Message, FolderOpened, ChatDotRound } from '@element-plus/icons-vue'
import api from '@/api/ops'
import { useTask } from '@/services/ops'
defineOptions({ name: 'OpsHealth' })
const names = ['MySQL', 'Redis', '邮件', '存储', '千问']
const descriptions = ['执行只读查询', '发送 PING', '验证 SMTP 连接', '检查目录权限或读取云端文件', '验证模型列表访问权限']
const icons = [Coin, Lightning, Message, FolderOpened, ChatDotRound]
const labels = { ok:'正常', error:'异常', unknown:'未确认' }
const types = { ok:'success', error:'danger', unknown:'warning' }
const { run, error, busy } = useTask()
const results = ref([])
const time = ref('')
const result = name => results.value.find(item => item.name === name)
const count = status => results.value.filter(row => row.status === status).length
const check = () => run(async () => {
  results.value = []
  time.value = ''
  results.value = await api.health()
  time.value = new Date().toLocaleString()
})
</script>
<style scoped>
.grid { display:grid; grid-template-columns:repeat(auto-fit,minmax(min(260px,100%),1fr)); gap:16px; margin:20px 0; }
article { border:1px solid var(--admin-line); border-radius:12px; padding:18px; }
header { display:flex; gap:10px; align-items:center; font-size:16px; }
.el-icon { color:var(--el-color-primary); font-size:21px; }
.el-tag { margin-left:auto; }
.summary { margin-top:20px; color:var(--el-text-color-regular); }
small { color:var(--el-text-color-secondary); }
</style>
