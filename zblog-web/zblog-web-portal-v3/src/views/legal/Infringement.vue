<script setup>
import PageBanner from '@/components/PageBanner.vue'
defineOptions({ name: 'PortalInfringement' })

import { computed } from 'vue'
import { useWebsiteStore } from '@/stores/website'

const websiteStore = useWebsiteStore()

/**
 * 网站配置
 */
const websiteConfig = computed(() => websiteStore.websiteConfig || {})

/**
 * 联系邮箱
 * 暂时使用占位邮箱，后续替换为实际配置字段
 */
const email = computed(() => {
  return websiteConfig.value.email || ''
})

/**
 * 侵权反馈所需信息
 */
const requiredInfo = [
  '您的姓名或名称，以及有效的联系方式。',
  '您认为享有相关权利的内容及相应权利证明。',
  '涉嫌侵权内容所在的具体网页链接。',
  '您认为存在侵权的具体内容及相关说明。',
  '其他有助于核实和处理问题的材料。'
]

/**
 * 复制联系邮箱
 */
async function copyEmail() {
  if (!email.value) {
    return
  }

  try {
    await navigator.clipboard.writeText(email.value)
  } catch (error) {
    console.error('复制联系邮箱失败：', error)
  }
}
</script>

<template>
  <PageBanner label="infringement" title="侵权联系" />
  <div class="legal-page">
    <v-container class="legal-container">
      <div class="legal-header">
        <div class="legal-eyebrow">
          LEGAL INFORMATION
        </div>

        <p>关于版权投诉、侵权反馈及相关问题的联系说明</p>
      </div>

      <article class="legal-card">
        <div class="legal-content">
          <!-- 一、联系说明 -->
          <section class="legal-section">
            <div class="legal-section-heading">
              <span class="legal-section-number">01</span>
              <h2>一、联系说明</h2>
            </div>

            <p>
              如果您认为本站发布的文字、图片、代码、文档或其他内容侵犯了您的合法权益，
              请及时与本站联系。
            </p>

            <p>
              我们重视相关版权问题，并会在收到反馈后尽快核实。
              对于经核实存在相关问题的内容，将根据实际情况采取相应处理措施。
            </p>
          </section>

          <!-- 二、联系方式 -->
          <section class="legal-section">
            <div class="legal-section-heading">
              <span class="legal-section-number">02</span>
              <h2>二、联系方式</h2>
            </div>

            <p>
              如需反馈侵权问题，请通过以下邮箱与本站联系，
              并在邮件主题中注明“侵权反馈”。
            </p>

            <div v-if="email" class="legal-contact-box">
              <div class="legal-contact-info">
                <v-icon icon="mdi-email-outline" size="22" />
                <div>
                  <div class="legal-contact-label">联系邮箱</div>
                  <a
                    class="legal-contact-email"
                    :href="`mailto:${email}`"
                  >
                    {{ email }}
                  </a>
                </div>
              </div>

              <v-btn
                variant="tonal"
                color="primary"
                prepend-icon="mdi-content-copy"
                size="small"
                @click="copyEmail"
              >
                复制邮箱
              </v-btn>
            </div>

            <p v-else class="legal-contact-empty">
              联系邮箱暂未配置，请通过本站其他公开联系方式与作者取得联系。
            </p>
          </section>

          <!-- 三、建议提供的信息 -->
          <section class="legal-section">
            <div class="legal-section-heading">
              <span class="legal-section-number">03</span>
              <h2>三、建议提供的信息</h2>
            </div>

            <p>
              为便于我们快速核实和处理，请在联系时尽可能提供以下信息：
            </p>

            <ol class="legal-info-list">
              <li
                v-for="(item, index) in requiredInfo"
                :key="index"
              >
                {{ item }}
              </li>
            </ol>

            <p>
              请尽可能确保所提供的信息真实、准确、完整。
              如涉及代理或受托维权，请一并提供相应授权证明。
            </p>
          </section>

          <!-- 四、处理方式 -->
          <section class="legal-section">
            <div class="legal-section-heading">
              <span class="legal-section-number">04</span>
              <h2>四、处理方式</h2>
            </div>

            <p>
              收到相关反馈后，我们会根据提供的信息进行核实。
              对于经核实存在相关问题的内容，我们将根据实际情况采取删除、
              屏蔽、断开相关链接或其他必要的处理措施。
            </p>

            <p>
              如果相关反馈涉及第三方内容或需要进一步核实，
              我们可能会联系反馈方补充材料，或根据实际情况进行进一步处理。
            </p>
          </section>

          <!-- 五、补充说明 -->
          <section class="legal-section">
            <div class="legal-section-heading">
              <span class="legal-section-number">05</span>
              <h2>五、补充说明</h2>
            </div>

            <p>
              为避免误处理，对于无法确认权利归属、缺少必要信息
              或无法定位具体内容的反馈，可能需要您补充相关材料。
            </p>

            <p>
              本页面所述联系方式及处理流程可能根据网站实际运营情况进行调整，
              更新后的内容以本页面公布的信息为准。
            </p>
          </section>

          <!-- 六、相关声明 -->
          <section class="legal-section">
            <div class="legal-section-heading">
              <span class="legal-section-number">06</span>
              <h2>六、相关声明</h2>
            </div>

            <p>
              关于本站原创内容、开源项目及第三方素材的授权范围，
              请参阅
              <RouterLink to="/copyright">版权声明</RouterLink>。
            </p>

            <p>
              关于本站内容性质、使用风险及第三方资源的相关说明，
              请参阅
              <RouterLink to="/disclaimer">免责声明</RouterLink>。
            </p>
          </section>
        </div>
      </article>
    </v-container>
  </div>
</template>
