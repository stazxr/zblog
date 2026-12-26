<script setup>
import PageBanner from '@/components/PageBanner.vue'
defineOptions({ name: 'PortalDisclaimer' })

const sections = [
  {
    title: '一、内容性质',
    paragraphs: [
      '本站内容主要用于个人学习、技术研究、经验分享及交流。文章中的观点、技术方案、配置方法、代码示例及相关说明，均代表作者在发布时的个人理解和实践。',
      '本站内容仅供参考，不构成针对特定个人、组织或业务场景的专业建议。对于涉及生产环境、信息安全、数据处理及其他重要业务决策的事项，请结合实际情况进行独立判断。'
    ]
  },
  {
    title: '二、内容准确性',
    paragraphs: [
      '作者会尽力保证本站内容的准确性和完整性，但由于软件版本、操作系统、运行环境、依赖组件以及实际业务场景可能存在差异，本站无法保证所有内容始终适用于所有环境。',
      '技术文章可能随着相关技术的发展而失效或发生变化。文章中的配置、代码及操作步骤可能需要根据实际环境进行调整，请以相关软件、框架及官方文档的最新信息为准。',
      '如果您发现本站内容存在错误、遗漏或过时信息，欢迎通过本站提供的联系方式反馈。'
    ]
  },
  {
    title: '三、使用风险',
    paragraphs: [
      '使用本站提供的代码、配置、脚本、技术方案或其他资料前，请根据实际环境进行充分测试和风险评估。',
      '特别是在生产环境中使用相关内容时，请提前做好数据备份、变更评估及必要的回滚准备，避免未经验证直接应用。',
      '因使用或参考本站内容而产生的数据丢失、系统故障、服务中断或其他损失，应结合实际情况及相关法律规定确定责任。'
    ]
  },
  {
    title: '四、第三方链接及资源',
    paragraphs: [
      '本站可能包含指向第三方网站、开源项目、软件服务或其他外部资源的链接。相关网站及资源由第三方独立运营，其内容、服务、隐私政策及其他相关规则由相应提供方负责。',
      '本站不对第三方网站或资源的持续可用性、内容准确性及安全性作出保证。访问或使用第三方网站及资源时，请自行了解并遵守其相关规则。',
      '本站引用或展示第三方内容，不代表本站与相关第三方存在合作、授权或其他关联关系，除非另有明确说明。'
    ]
  },
  {
    title: '五、开源项目及代码',
    paragraphs: [
      '本站可能提供开源项目、代码示例及相关技术资料。使用开源项目或代码时，请遵守对应项目的许可证及第三方依赖的授权要求。',
      '开源项目的使用、部署、修改及二次开发应由使用者根据实际情况进行评估和测试。具体授权范围请以项目仓库中的 LICENSE 文件及相关依赖的许可证声明为准。',
      '本站版权及授权范围的具体说明，请参阅版权声明页面。'
    ]
  },
  {
    title: '六、内容更新与服务调整',
    paragraphs: [
      '本站内容可能因技术发展、软件版本变化、作者实践经验变化或其他原因进行调整、修改、补充或删除，恕不另行通知。',
      '本站可能根据实际运营情况调整网站功能、服务内容及访问方式，并尽可能保持网站内容的连续性和可访问性。'
    ]
  },
  {
    title: '七、免责声明的更新',
    paragraphs: [
      '本免责声明可能根据网站运营情况、内容形式及相关法律法规的变化进行调整。更新后的声明将在本页面发布。',
      '如您继续访问或使用本站，即表示您已阅读并理解本声明的相关内容。对于涉及您合法权益的事项，仍应以适用法律法规及具体事实为准。'
    ]
  }
]
</script>

<template>
  <PageBanner label="disclaimer" title="免责声明" />
  <div class="legal-page">
    <v-container class="legal-container">
      <div class="legal-header">
        <div class="legal-eyebrow">
          LEGAL INFORMATION
        </div>

        <p>关于本站内容、技术资料及相关服务的使用说明</p>
      </div>

      <article class="legal-card">
        <div class="legal-content">
          <section
            v-for="(section, index) in sections"
            :key="section.title"
            class="legal-section"
          >
            <div class="legal-section-heading">
              <span class="legal-section-number">
                {{ String(index + 1).padStart(2, '0') }}
              </span>
              <h2>{{ section.title }}</h2>
            </div>

            <p
              v-for="(paragraph, paragraphIndex) in section.paragraphs"
              :key="paragraphIndex"
            >
              <template v-if="index === 4 && paragraphIndex === 2">
                本站版权及授权范围的具体说明，请参阅
                <RouterLink to="/copyright">版权声明</RouterLink>
                页面。
              </template>
              <template v-else>
                {{ paragraph }}
              </template>
            </p>
          </section>
        </div>
      </article>
    </v-container>
  </div>
</template>
