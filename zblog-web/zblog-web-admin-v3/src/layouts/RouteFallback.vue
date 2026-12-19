<template>
  <section class="lost">
    <div class="illustration" aria-hidden="true">
      <span>{{ status }}</span><i :style="{backgroundImage:'url(' + cat + ')'}"></i>
    </div>
    <h1>{{ status === 403 ? '当前账号没有访问权限' : '小隅没找到这个页面' }}</h1>
    <p>{{ status === 403 ? '请联系管理员确认角色权限，或打开其他已授权的菜单。' : '链接可能已失效，或当前账号无法访问。试试搜索菜单。' }}</p>
    <div class="buttons">
      <el-button type="primary" :icon="House" @click="$router.replace('/')">返回工作台</el-button>
      <el-button :icon="Search" @click="$emit('search')">搜索菜单</el-button>
    </div>
    <nav v-if="recent.length" aria-label="最近访问">
      <small>最近访问</small>
      <router-link v-for="page in recent.slice(0,3)" :key="page.path" :to="page.path">{{ page.title }}</router-link>
    </nav>
  </section>
</template>
<script setup>
import { House, Search } from '@element-plus/icons-vue'
import { ElButton } from 'element-plus'
import cat from '../../../zblog-web-ai/poses.png'
defineProps({ status: Number, recent: Array })
defineEmits(['search'])
</script>
<style scoped>
.lost { min-height:85%; display:flex; flex-direction:column; align-items:center; justify-content:center; text-align:center; padding:24px; }
.illustration { position:relative; width:min(360px,95%); background:radial-gradient(ellipse, var(--admin-tint), transparent 72%); }
.illustration span { font:bold clamp(88px,13vw,148px)/1.3 var(--admin-font); letter-spacing:.04em; color:var(--el-color-primary-light-7); }
.illustration i { display:block; position:absolute; bottom:0; left:50%; margin-left:-48px; width:96px; height:96px; background-size:960px 96px; background-position:-576px 0; image-rendering:pixelated; }
h1 { font-size:22px; margin:14px 0 0; }
p,small { color:var(--el-text-color-secondary); }
.buttons,nav { margin-top:16px; display:flex; flex-wrap:wrap; justify-content:center; align-items:center; gap:12px; }
.buttons button { margin:0; }
nav { border-top:1px solid var(--admin-line); padding-top:16px; margin-top:28px; }
nav a { color:var(--admin-active); text-decoration:none; }
</style>
