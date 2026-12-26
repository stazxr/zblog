<script setup>
import PageBanner from '@/components/PageBanner.vue'
defineOptions({ name: 'PortalCopyright' })

const sections = [
  {
    title: '一、原创内容',
    paragraphs: [
      '本站发布的原创文章、教程、经验分享、技术文档及其他原创内容，除特别声明外，相关著作权归本站作者所有。',
      '未经许可，任何个人或组织不得对本站原创内容进行未经授权的商业使用、大量复制或其他可能损害作者合法权益的使用。',
      '如需转载或引用本站原创内容，请注明作者及原文出处，并尽可能保留原文链接。对于合理引用，请遵守相关法律法规及版权规定。'
    ]
  },
  {
    title: '二、开源项目及代码',
    paragraphs: [
      '本站网站程序及相关源代码以开源项目形式发布，项目中由本站作者原创且明确纳入 MIT License 授权范围的代码，按照 MIT License 进行授权。',
      '在遵守 MIT License 相关条款的前提下，您可以对授权范围内的代码进行使用、复制、修改、合并、发布、分发、再许可及商业使用。',
      'MIT License 仅适用于明确纳入该许可证授权范围的项目代码，不代表对本站文章、图片、音乐、视频、字体以及其他第三方资源授予任何使用权利。',
      '项目中使用的第三方依赖、开源组件及其他代码，可能采用各自独立的许可证。具体授权范围及相关条件，请以项目代码仓库中的 LICENSE 文件及相关依赖的许可证声明为准。'
    ]
  },
  {
    title: '三、第三方内容及素材',
    paragraphs: [
      '本站部分页面可能使用或引用来自第三方的文字、图片、插画、音乐、视频、字体、图标、软件、代码、文档、商标及其他网络资源。',
      '上述第三方资源的著作权、商标权及其他相关权利归相应权利人所有，不属于本站开源项目 MIT License 的授权范围。',
      '本站部分图片、音乐、视频及其他素材可能通过购买、授权、开放许可或其他合法方式取得使用权限，并按照相应授权条件进行使用。',
      '对于通过外部 URL、CDN 或其他网络地址加载的第三方资源，相关资源本身不属于本站源代码的一部分，本站也不会因此取得相关资源的所有权。',
      '使用本站开源项目进行部署、二次开发或其他用途时，如相关配置继续引用第三方资源，使用者应自行确认相关资源的版权及授权范围，并遵守相应权利人的许可协议及使用要求。'
    ]
  },
  {
    title: '四、Demo 及展示环境',
    paragraphs: [
      '本站可能提供基于本项目部署的在线 Demo 或示例环境，主要用于展示项目功能及使用效果。',
      'Demo 中展示的部分文章、图片、音乐、视频、字体及其他内容，可能属于本站作者原创内容或第三方资源。',
      'Demo 中使用的第三方资源仅代表该展示环境中的使用情况，不属于本项目 MIT License 的授权内容，也不会随项目源代码一并授权或分发。'
    ]
  },
  {
    title: '五、部署与技术支持',
    paragraphs: [
      '本项目代码以 MIT License 开源，任何人均可以根据许可证条款自行部署和使用本项目。'
    ]
  },
  {
    title: '六、转载与引用',
    paragraphs: [
      '欢迎在遵守相关法律法规及版权规定的前提下合理引用本站内容。',
      '对于转载或引用本站原创文章、教程及其他内容，请注明作者、原文出处，并保留原文链接。',
      '转载或引用时不得对原文进行可能导致事实歪曲、断章取义或造成读者误解的修改。'
    ]
  },
  {
    title: '七、版权问题',
    paragraphs: [
      '如果您认为本站发布的文字、图片、音乐、视频、代码或其他内容侵犯了您的合法权益，请及时与本站联系。',
      '您可以通过侵权联系页面提供的联系方式进行反馈。',
      '为便于我们快速核实和处理相关问题，请尽可能提供具体的内容链接、权利证明及相关说明。我们将在收到有效反馈后及时进行核实，并根据实际情况采取相应处理措施。'
    ]
  },
  {
    title: '八、声明更新',
    paragraphs: [
      '本版权声明可能根据网站内容、项目授权方式及相关法律法规的变化进行调整。更新后的声明将在本页面发布。'
    ]
  }
]
</script>

<template>
  <PageBanner label="copyright" title="版权声明" />
  <div class="legal-page">
    <v-container class="legal-container">
      <div class="legal-header">
        <div class="legal-eyebrow">
          LEGAL INFORMATION
        </div>

        <p>关于本站原创内容、开源项目及第三方素材的版权说明</p>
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
              <template v-if="index === 6 && paragraphIndex === 1">
                您可以通过
                <RouterLink to="/infringement">侵权联系</RouterLink>
                页面提供的联系方式进行反馈。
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
