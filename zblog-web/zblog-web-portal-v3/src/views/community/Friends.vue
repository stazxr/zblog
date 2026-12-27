<template>
  <PageBanner label="link" title="友人帐" />
  <div class="friend-page">
    <div class="friend-link-container">
      <section class="my-site-section">
        <div class="section-header">
          <div class="section-title">
            <v-icon class="mr-2" size="22">
              mdi-card-account-details-outline
            </v-icon>
            <span>关于本站</span>
            <v-spacer />
            <v-btn variant="text" size="small" prepend-icon="mdi-content-copy" @click="copy">复制本站资料</v-btn>
          </div>
          <div class="section-desc">
            如果你准备与本站交换友链，可以先了解一下本站
          </div>
        </div>
        <v-card class="my-site-card" flat>
          <div class="my-site-main">
            <div class="my-site-cover">
              <v-img v-if="config.websiteCover" :src="config.websiteCover" alt="" cover class="my-site-cover-image">
                <div class="my-site-cover-mask" />
              </v-img>
            </div>
            <div class="my-site-content">
              <div class="my-site-profile">
                <v-avatar size="72" class="my-site-avatar">
                  <v-img :src="config.websiteAuthorAvatar || '/xiaoyu-apple-touch-icon.png'" alt="" cover><template #error><v-img src="/xiaoyu-apple-touch-icon.png" /></template></v-img>
                </v-avatar>
                <div class="my-site-title">
                  <div class="my-site-name">
                    {{ details.网站名称 }}
                  </div>
                  <div class="my-site-url">
                    {{ details.网站地址 }}
                  </div>
                </div>
              </div>
              <div class="my-site-description">
                {{ config.websiteIntro }}
              </div>
            </div>
          </div>
          <div class="my-site-info">
            <div v-for="(value, key) in details" :key="key" class="site-info-item">
              <div class="site-info-label">{{ key }}</div>
              <div class="site-info-value">
                <a v-if="key.endsWith('地址') && url(value)" class="site-info-url" :href="value" target="_blank" rel="noopener noreferrer">{{ value }}</a>
                <span v-else>{{ value || '—' }}</span>
              </div>
            </div>
          </div>
        </v-card>
      </section>

      <section class="apply-section">
        <div class="section-header">
          <div class="section-title">
            <v-icon class="mr-2" size="22">
              mdi-link-plus
            </v-icon>
            <span>申请方式</span>
          </div>
          <div class="section-desc">
            如果你也有一个正在用心经营的网站，欢迎与本站交换友链
          </div>
        </div>
        <v-card class="apply-card" flat>
          <div class="apply-item">
            <div class="apply-item-icon">
              <v-icon size="24">
                mdi-check-circle-outline
              </v-icon>
            </div>
            <div class="apply-item-content">
              <div class="apply-item-title">
                申请条件
              </div>
              <div class="apply-item-desc">
                网站内容健康，能够正常访问，并保持长期维护
              </div>
            </div>
          </div>
          <div class="apply-divider" />
          <div class="apply-item">
            <div class="apply-item-icon">
              <v-icon size="24">
                mdi-email-outline
              </v-icon>
            </div>
            <div class="apply-item-content">
              <div class="apply-item-title">
                联系方式
              </div>
              <div class="apply-item-desc">
                可以通过 <router-link to="/message">站内留言</router-link> 提供网站名称、地址、封面和简介。
              </div>
            </div>
          </div>
          <template v-if="config.friendLinkApplySwitch">
            <div class="apply-divider" />
            <div class="apply-action">
              <v-btn color="primary" rounded="pill" variant="flat" @click="open = true">
                <v-icon class="mr-2" size="18"> mdi-link-plus</v-icon>
                申请友链
              </v-btn>
            </div>
          </template>
        </v-card>
      </section>
      <VTextField v-if="total > 4 || search" v-model="search" class="search" placeholder="搜索友邻" density="compact" hide-details prepend-inner-icon="mdi-magnify" variant="outlined" rounded="pill" clearable />
      <v-skeleton-loader v-if="loading" type="list-item-avatar-three-line" />
      <v-alert v-else-if="error" type="warning">{{ error }} <v-btn @click="retry">重试</v-btn></v-alert>
      <div v-else-if="!friendSections.length" class="empty-area">
        <v-icon size="48">mdi-link-off</v-icon>
        <div class="empty-text">{{ total ? '没有找到匹配的友邻' : '暂时还没有友链' }}</div>
        <div v-if="!total" class="empty-desc">期待与你的网站成为伙伴</div>
      </div>
      <section
        v-for="section in friendSections"

        :key="section.type"
        class="friend-section"
      >
        <div class="section-header">
          <div class="section-title">
            <v-icon v-if="section.icon" class="mr-2" :color="section.iconColor" size="22">
              {{ section.icon }}
            </v-icon>
            <span>{{ section.title }}</span>
          </div>
          <div class="section-desc">
            {{ section.desc }}
          </div>
        </div>
        <v-row>
          <v-col v-for="item in section.list" :key="item.id" cols="12" sm="6" md="3">
            <v-card
              class="friend-card"
              flat
              :href="url(item.url)"
              target="_blank"
              :rel="item.allowFollow ? 'noopener noreferrer' : 'noopener noreferrer nofollow'"
              @click="logClick(item.id)"
            >
              <!-- 网站封面 -->
              <div class="friend-cover">
                <img v-if="url(item.logo) && !broken.has(item.id)" :src="item.logo" loading="lazy" alt="" class="friend-image" @error="broken.add(item.id)">
                <v-icon v-else size="36" color="medium-emphasis">mdi-web</v-icon>
                <!-- 图片遮罩 -->
                <div class="friend-cover-mask" />
              </div>

              <!-- 信息 -->
              <div class="friend-content">
                <div class="friend-name">
                  {{ item.name }}
                </div>
                <div class="friend-description">
                  {{ item.description || '这个站点暂时没有留下介绍' }}
                </div>
                <div class="friend-meta">
                  <div v-if="item.createTime" class="friend-time">
                    <v-icon size="14">mdi-calendar</v-icon>
                    <span>{{ item.createTime }}</span>
                  </div>
                  <div class="friend-hot">
                    <v-icon size="15">mdi-fire</v-icon>
                    <span>{{ item.hotValue ?? item.clickCount ?? 0 }}</span>
                  </div>
                </div>
              </div>
            </v-card>
          </v-col>
        </v-row>
      </section>
    </div>
    <v-snackbar :model-value="!!notice" @update:model-value="notice = ''">{{ notice }}</v-snackbar>
    <v-dialog v-model="open" max-width="530" :persistent="busy">
      <v-card rounded="xl" class="pa-6">
        <div class="d-flex align-center justify-space-between"><h2>申请友链</h2>
          <v-btn icon="mdi-close" variant="text" aria-label="关闭" :disabled="busy" @click="open = false" />
        </div>
        <p>请先添加本站友链，审核通过后将展示在友人帐。</p>
        <form @submit.prevent="apply">
          <component
            :is="key === 'description' ? VTextarea : VTextField"
            v-for="(label,key) in fields"
            :key="key"
            v-model.trim="form[key]"
            density="comfortable"
            hide-details="auto"
            :rows="3"
            :label="label"
            :type="['url','logo'].includes(key) ? 'url' : 'text'"
            required
            :maxlength="limits[key]"
            variant="outlined"
          />
          <div class="sample">
            <v-avatar v-if="url(form.logo)" :image="form.logo" />
            <div><strong>{{ form.name || '友链预览' }}</strong><p>{{ form.description || '写一句站点介绍' }}</p></div>
          </div>
          <p role="alert">{{ failure }}</p>
          <div class="tools justify-end">
            <v-btn variant="text" :disabled="busy" @click="open = false">取消</v-btn>
            <v-btn :loading="busy" type="submit" color="primary">提交审核</v-btn>
          </div>
        </form>
      </v-card>
    </v-dialog>
  </div>
</template>
<script setup>
import { VTextField, VTextarea } from 'vuetify/components'
import { computed, reactive, ref } from 'vue'
import PageBanner from '@/components/PageBanner.vue'
import { useWebsiteStore } from '@/stores/website'
import { useReading } from '@/composables/useReading'
import portal from '@/api/portal'
defineOptions({ name: 'PortalFriends' })
const site = useWebsiteStore()
const config = computed(() => site.websiteConfig)
const details = computed(() => ({
  网站名称: config.value.websiteName || 'Z-BLOG',
  网站地址: site.links?.WEBSITE_PORTAL_URL || location.origin,
  头像地址: config.value.websiteAuthorAvatar,
  网站简介: config.value.websiteIntro,
  封面地址: config.value.websiteCover
}))
async function copy() {
  try {
    await navigator.clipboard.writeText(Object.entries(details.value).filter(([, value]) => value).map(([key, value]) => key + '：' + value).join('\n'))
    notice.value = '本站资料已复制'
  } catch { notice.value = '请手动复制本站资料' }
}
const broken = ref(new Set())
const failure = ref('')
const search = ref('')
const total = computed(() => Object.values(data.value || {}).flat().length)
const filtered = computed(() => {
  const result = {}
  const term = search.value?.trim().toLowerCase() || ''
  for (const [key, list] of Object.entries(data.value || {})) {
    const matches = list.filter(link => [link.name, link.description, link.url].join(' ').toLowerCase().includes(term))
    if (matches.length) result[key] = matches
  }
  return result
})
const groups = {
  1: { title: '开源伙伴', desc: '因开源而相遇，共同成长', icon: 'mdi-code-tags' },
  2: { title: '特别推荐', desc: '一些值得驻足与分享的优秀站点', icon: 'mdi-star', iconColor: 'orange' },
  3: { title: '同行友站', desc: '感谢相遇，愿我们在各自的路上共同前行', icon: 'mdi-link' }
}
const friendSections = computed(() => Object.entries(filtered.value).map(([type, list]) => ({
  type, list, ...(groups[type] || { title: '友邻', icon: 'mdi-link' })
})))
const { data, loading, error, retry } = useReading(() => true, () => portal.queryFriendLinkList())
const fields = { name: '站点名称', url: '网站地址', logo: '网站封面地址', description: '网站简介' }
const limits = { name: 30, url: 250, logo: 250, description: 100 }
const form = reactive({})
const open = ref(false)
const busy = ref(false)
const notice = ref('')
const url = value => /^https?:\/\//i.test(value) ? value : undefined
function logClick(friendLinkId) {
  portal.recordFriendLinkClickLog({ friendLinkId }).catch(() => {})
}
async function apply() {
  if (!url(form.url) || !url(form.logo)) {
    failure.value = '请填写完整的 http 或 https 地址'
    return
  }
  failure.value = ''
  busy.value = true
  try {
    await portal.applyFriendLink(form)
    notice.value = '申请已提交，审核通过后展示。'
    open.value = false
    Object.keys(form).forEach(key => { form[key] = '' })
  } catch (e) { failure.value = e.message } finally { busy.value = false }
}
</script>
<style scoped>
.friend-link-container {
  width: min(1320px, 94%);
  margin: 40px auto;
  padding: 48px 40px;
  border-radius: 10px;
  background: var(--theme-surface);
  box-shadow: 0 4px 18px #20354a17;
}

.my-site-section {
  margin-bottom: 45px;
}

.section-header {
  margin-bottom: 20px;
}

.section-title {
  display: flex;
  align-items: center;
  color: var(--theme-text);
  font-size: 21px;
  font-weight: 600;
  line-height: 30px;
}

.section-title .v-btn {
  color: rgba(var(--v-theme-on-surface), .68);
  font-size: 13px;
  font-weight: 400;
  letter-spacing: 0;
}

.section-desc {
  margin-top: 4px;
  color: rgba(var(--v-theme-on-surface),.64);
  font-size: 13px;
  line-height: 22px;
}

.my-site-card {
  overflow: hidden;
  border-radius: 14px;
  background: var(--theme-surface);
  box-shadow: 0 2px 12px rgba(0, 0, 0, .06);
}

.my-site-main {
  display: flex;
  min-height: 190px;
}

.my-site-cover {
  position: relative;
  width: 34%;
  min-width: 280px;
  overflow: hidden;
}

.my-site-cover-image {
  width: 100%;
  height: 100%;
}

.my-site-cover-mask {
  position: absolute;
  top: 0;
  right: 0;
  bottom: 0;
  left: 0;
  background: linear-gradient(90deg, rgba(0, 0, 0, .02), rgba(0, 0, 0, .18));
}

.my-site-content {
  flex: 1;
  padding: 28px 32px;
}

.my-site-profile {
  display: flex;
  align-items: center;
}

.my-site-avatar {
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0, 0, 0, .12);
}

.my-site-title {
  min-width: 0;
  margin-left: 16px;
}

.my-site-name {
  overflow: hidden;
  color: var(--theme-text);
  font-size: 20px;
  font-weight: 600;
  line-height: 28px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.my-site-url {
  margin-top: 3px;
  overflow: hidden;
  color: rgba(var(--v-theme-on-surface),.64);
  font-size: 13px;
  line-height: 20px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.my-site-description {
  max-width: 720px;
  margin-top: 22px;
  color: rgba(var(--v-theme-on-surface),.64);
  font-size: 14px;
  line-height: 24px;
}

.my-site-info {
  padding: 20px 24px;
  border-top: 1px solid rgba(0, 0, 0, 0.06);
}

.site-info-item {
  display: flex;
  align-items: flex-start;
  padding: 10px 0;
  line-height: 1.6;
}

.site-info-label {
  flex-shrink: 0;
  width: 90px;
  color: rgba(var(--v-theme-on-surface),.64);
}

.site-info-value {
  flex: 1;
  min-width: 0;
  color: var(--theme-text);
  word-break: break-all;
}

.site-info-url {
  color: #409eff;
  word-break: break-all;
}

.site-info-intro-item .site-info-value {
  white-space: pre-line;
}

.apply-section {
  margin-bottom: 50px;
}

.apply-card {
  display: flex;
  align-items: center;
  padding: 24px 28px;
  border: 1px solid var(--theme-divider);
  border-radius: 12px;
  background: var(--theme-surface);
}

.apply-item {
  display: flex;
  align-items: center;
  flex: 1;
  min-width: 0;
}

.apply-item-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 46px;
  height: 46px;
  flex-shrink: 0;
  border-radius: 50%;
  background: rgba(25, 118, 210, .08);
  color: #1976d2;
}

.apply-item-content {
  min-width: 0;
  margin-left: 14px;
}

.apply-item-title {
  color: var(--theme-text);
  font-size: 15px;
  font-weight: 600;
  line-height: 22px;
}

.apply-item-desc {
  margin-top: 3px;
  color: rgba(var(--v-theme-on-surface),.64);
  font-size: 12px;
  line-height: 20px;
}

.apply-divider {
  width: 1px;
  height: 42px;
  margin: 0 25px;
  background: var(--theme-divider);
}

.apply-action {
  margin-left: 25px;
  flex-shrink: 0;
}

.friend-section {
  margin-bottom: 50px;
}

/* ==================== 友链卡片 ==================== */

.friend-card {
  display: flex;
  flex-direction: column;
  height: 280px;
  overflow: hidden;
  margin-bottom: 5px;
  border-radius: 12px;
  background: var(--theme-surface);
  box-shadow: 0 2px 8px rgba(0, 0, 0, .06);
  cursor: pointer;
}

.friend-card:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, .06) !important;
}

.friend-cover {
  position: relative;
  width: 100%;
  height: 175px;
  flex-shrink: 0;
  overflow: hidden;
  background: #f5f5f5;
}

.friend-image {
  width: 100%;
  height: 100%;
  transition: transform .5s ease;
}

.friend-card:hover .friend-image {
  transform: scale(1.06);
}

.friend-cover-mask {
  position: absolute;
  right: 0;
  bottom: 0;
  left: 0;
  height: 45px;
  pointer-events: none;
  background: linear-gradient(to bottom, transparent, rgba(0, 0, 0, .08));
}

.friend-content {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-height: 0;
  box-sizing: border-box;
  padding: 11px 18px 10px;
  overflow: hidden;
}

.friend-name {
  flex-shrink: 0;
  overflow: hidden;
  color: var(--theme-text);
  font-size: 16px;
  font-weight: 600;
  line-height: 22px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.friend-description {
  flex: 1;
  min-height: 0;
  margin-top: 4px;
  padding-right: 5px;
  overflow: hidden;
  color: rgba(var(--v-theme-on-surface),.64);
  font-size: 13px;
  line-height: 19px;

  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.friend-meta {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-shrink: 0;
  margin-top: auto;
  padding-top: 6px;
}

.friend-time,
.friend-hot {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: rgba(var(--v-theme-on-surface),.64);
}

.friend-hot {
  opacity: 0.85;
}

.friend-hot .v-icon {
  color: inherit;
}

.empty-area {
  padding: 80px 20px;
  text-align: center;
}

.empty-text {
  margin-top: 15px;
  color: rgba(var(--v-theme-on-surface),.64);
  font-size: 16px;
}

.empty-desc {
  margin-top: 8px;
  color: rgba(var(--v-theme-on-surface),.64);
  font-size: 13px;
}

@media (min-width: 760px) {
  .friend-link-container {
    max-width: 1320px !important;
  }
}

@media (max-width: 900px) {
  .my-site-main {
    flex-direction: column;
  }

  .my-site-cover {
    width: 100%;
    height: 180px;
  }

  .my-site-info {
    grid-template-columns: repeat(2, 1fr);
  }

  .site-info-item:nth-child(2) {
    border-right: 0;
  }

  .site-info-item:nth-child(3),
  .site-info-item:nth-child(4),
  .site-info-item:nth-child(5) {
    border-top: 1px solid var(--theme-divider);
  }

  .site-info-cover-item {
    grid-column: span 2;
  }

  .apply-card {
    flex-wrap: wrap;
  }

  .apply-divider {
    margin: 0 15px;
  }
}

@media (max-width: 600px) {
  .my-site-section {
    margin-bottom: 38px;
  }

  .section-title {
    font-size: 19px;
  }

  .section-desc {
    font-size: 12px;
  }

  .my-site-cover {
    height: 145px;
    min-width: 0;
  }

  .my-site-content {
    padding: 20px;
  }

  .my-site-name {
    font-size: 18px;
  }

  .my-site-description {
    margin-top: 17px;
    font-size: 13px;
  }

  .my-site-info {
    padding: 16px;
  }

  .site-info-item {
    flex-direction: column;
    padding: 8px 0;
  }

  .site-info-label {
    width: auto;
    margin-bottom: 2px;
  }

  .apply-card {
    display: block;
    padding: 20px;
  }

  .apply-item {
    align-items: flex-start;
  }

  .apply-divider {
    width: 100%;
    height: 1px;
    margin: 18px 0;
  }

  .apply-action {
    margin-top: 20px;
    margin-left: 0;
  }

  .apply-action .v-btn {
    width: 100%;
  }

  .friend-section {
    margin-bottom: 38px;
  }

  .friend-card {
    height: 270px;
  }

  .friend-cover {
    height: 165px;
  }

  .friend-content {
    padding: 11px 15px 10px;
  }

  .friend-time {
    font-size: 11px;
  }
}

.friend-page {
  display: flow-root;
  background: linear-gradient(105deg, #ffb16318, #ee89b31a 33%, #74bbee19 67%, #78dca71a);
}
.my-site-cover, .friend-cover {
  display: grid;
  place-items: center;
  background: linear-gradient(120deg, #99abc015, #899bb239);
}
.friend-image { object-fit: cover; }
.my-site-card, .apply-card, .friend-card { box-shadow: 0 4px 16px #20354a1c; }
.site-info-value, .sample { overflow-wrap: anywhere; }
.apply-item-desc a { color: var(--blue-color); }
.search { max-width: 320px; margin: 0 0 24px auto; }
form { display: grid; gap: 18px; margin-top: 18px; }
.sample, .tools { display: flex; align-items: center; gap: 12px; }
.sample { background: var(--theme-background); border-radius: 12px; padding: 14px; }
@media (max-width: 760px) {
  .friend-link-container { padding: 24px 14px; margin: 16px auto; }
  .section-title { font-size: 18px; }
  .search { max-width: none; }
}
</style>

