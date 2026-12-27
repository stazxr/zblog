<template>
  <PageBanner :label="route.meta.pageLabel" :title="route.meta.title" />
  <section class="page-shell py-8">
    <v-btn v-if="albumId" class="mb-5" variant="tonal" to="/album">返回相册</v-btn>
    <v-skeleton-loader v-if="loading" type="image, paragraph" />
    <v-alert v-else-if="error" type="warning">{{ error }} <v-btn @click="retry">重试</v-btn></v-alert>
    <p v-else-if="!items.length" class="text-center py-12">暂无公开内容</p>
    <div v-else-if="journal" class="journal">
      <v-card v-for="item in items" :key="item.id" class="pa-6 mb-5">
        <small>{{ item.created }}<span v-if="item.location"> · {{ item.location }}</span></small>
        <h2 v-if="item.title" class="mt-2">{{ item.title }}</h2>
        <p class="my-4">{{ item.description }}</p>
        <div class="grid">
          <button v-for="url in item.images" :key="url" @click="show(url)"><img loading="lazy" :src="url" alt="随笔配图"></button>
        </div>
      </v-card>
    </div>
    <div v-else class="grid">
      <v-card v-for="item in items" :key="item.id" :to="albumId ? undefined : { path: '/album', query: { id: item.id } }" @click="albumId && show(item.image)">
        <img v-if="item.image" :src="item.image" :alt="item.title" loading="lazy">
        <div class="pa-4"><strong>{{ item.title }}</strong><small v-if="!albumId"> · {{ item.photoCount }} 张</small><p>{{ item.description }}</p></div>
      </v-card>
    </div>
    <v-pagination v-if="pages>1" class="my-6" :model-value="page" :length="pages" :total-visible="4" @update:model-value="change" />
    <dialog ref="viewer" @click="viewer.close()" @close="image = ''">
      <img :src="image || undefined" alt="照片预览">
      <button autofocus>关闭</button>
    </dialog>
  </section>
</template>
<script setup>
import { computed, ref, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import PageBanner from '@/components/PageBanner.vue'
import { useReading } from '@/composables/useReading'
import portal from '@/api/portal'
defineOptions({ name: 'PortalCollections' })
const route = useRoute()
const router = useRouter()
const journal = computed(() => route.name === 'journal')
const albumId = computed(() => !journal.value && /^[1-9]\d{0,18}$/.test(route.query.id) ? route.query.id : undefined)
const page = computed(() => /^[1-9]\d{0,5}$/.test(route.query.page) ? Number(route.query.page) : 1)
const params = computed(() => ({
  section: journal.value ? 'journal' : albumId.value ? 'photos' : 'album',
  albumId: albumId.value, page: page.value, pageSize: journal.value ? 8 : 24
}))
const { data, error, loading, retry } = useReading(params, portal.collection)
// 从后台返回已打开的随笔页时重新读取公开数据。
function refreshJournal() {
  if (journal.value && !loading.value && !image.value) retry()
}
onMounted(() => window.addEventListener('focus', refreshJournal))
onBeforeUnmount(() => window.removeEventListener('focus', refreshJournal))
const items = computed(() => data.value?.records || [])
const pages = computed(() => Math.ceil(Number(data.value?.total || 0) / params.value.pageSize))
const viewer = ref()
const image = ref('')
function show(url) {
  image.value = url
  viewer.value.showModal()
}
function change(value) {
  router.push({ query: { ...route.query, page: value }})
  window.scrollTo(0, 0)
}
</script>
<style scoped>
.grid { display: grid; grid-template-columns: repeat(auto-fill,minmax(min(100%,260px),1fr)); gap: 16px; }
.grid img { display: block; width: 100%; aspect-ratio: 4/3; object-fit: cover; border-radius: 8px; }
.journal { max-width: 860px; margin: auto; }
.journal .grid { grid-template-columns: repeat(3,minmax(0,1fr)); gap: 8px; }
p { white-space: pre-wrap; overflow-wrap: anywhere; }
dialog { margin: auto; border: none; background: transparent; color: white; text-align: center; }
dialog::backdrop { background: #000d; }
dialog img { max-width: 90vw; max-height: 85vh; display: block; }
dialog button { padding: 12px; }
</style>
