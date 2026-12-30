<template>
  <PageBanner label="releases" title="更新日志" />
  <main class="releases">
    <v-skeleton-loader v-if="loading" type="article, article" />
    <v-alert v-else-if="error" type="warning">
      {{ error }} <v-btn variant="text" @click="retry">重试</v-btn>
    </v-alert>
    <p v-else-if="!entries.length" class="text-center">暂时没有公开的更新记录</p>
    <article v-for="(entry, index) in entries" :key="entry.versionName">
      <time :datetime="entry.publishedTime?.slice(0, 10)">{{ entry.publishedTime?.slice(0, 10) }}</time>
      <div class="notes">
        <h2>
          {{ entry.versionName }}
          <v-chip v-if="page === 1 && index === 0" color="primary" size="small">最新发布</v-chip>
        </h2>
        <p>{{ entry.updateContent }}</p>
      </div>
    </article>
    <v-pagination v-if="pages > 1" :length="pages" :model-value="page" :total-visible="5" @update:model-value="changePage" />
  </main>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import PageBanner from '@/components/PageBanner.vue'
import { useReading } from '@/composables/useReading'
import portal from '@/api/portal'

defineOptions({ name: 'PortalReleases' })
const route = useRoute()
const router = useRouter()
const page = computed(() => /^[1-9]\d{0,5}$/.test(route.query.page) ? Number(route.query.page) : 1)
const { data, loading, error, retry } = useReading(() => ({ page: page.value, pageSize: 10 }), portal.releases)
const entries = computed(() => data.value?.records || [])
const pages = computed(() => Number(data.value?.pages || 0))

function changePage(value) {
  router.push({ name: 'releases', query: value === 1 ? {} : { page: value }})
}
</script>

<style scoped>
.releases { width: min(900px, 92%); margin: 48px auto; }
article { display: grid; grid-template-columns: 130px minmax(0,1fr); }
time { font-size: 14px; padding-top: 5px; }
.notes { position: relative; border-left: 2px solid var(--theme-divider); padding: 0 0 36px 30px; overflow-wrap: anywhere; }
.notes::before { content: ''; position: absolute; left: -7px; top: 10px; width: 12px; height: 12px; border-radius: 50%; background: var(--primary-color); }
h2 { display: flex; align-items: center; gap: 12px; font-size: 21px; }
.notes p { white-space: pre-wrap; margin-top: 12px; line-height: 1.9; }
@media (max-width: 620px) {
  article { display: block; }
  time { display: block; margin: 0 0 6px 22px; }
  .notes { padding-left: 20px; }
}
</style>
