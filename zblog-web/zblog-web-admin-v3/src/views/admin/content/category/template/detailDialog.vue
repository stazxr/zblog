<template>
  <div>
    <muses-dialog v-if="dialogVisible" title="分类详情" :width="760" @close="doClose()">
      <el-descriptions :column="device === 'mobile' ? 1 : 2" border>
        <!-- 1 -->

        <el-descriptions-item label="分类名称"> {{ dataInfo.name }} </el-descriptions-item>
        <el-descriptions-item label="路径标识"> {{ dataInfo.slug }} </el-descriptions-item>
        <el-descriptions-item label="分类状态">
          <el-tag v-if="dataInfo.enabled === 'true'" type="success">启用</el-tag>
          <el-tag v-else-if="dataInfo.enabled === 'false'" type="danger">禁用</el-tag>
          <span v-else> - </span>
        </el-descriptions-item>
        <!-- 2 -->
        <el-descriptions-item label="父类名称"> {{ dataInfo.parentName }} </el-descriptions-item>
        <el-descriptions-item label="文章数"> {{ dataInfo.articleCount }} </el-descriptions-item>
        <el-descriptions-item label="前台显示">
          <el-tag v-if="dataInfo.visible === 'true'" type="success">显示</el-tag>
          <el-tag v-else-if="dataInfo.visible === 'false'" type="warning">隐藏</el-tag>
          <span v-else> - </span>
        </el-descriptions-item>
        <el-descriptions-item label="SEO收录状态">
          <el-tag v-if="dataInfo.seoSearch === 'true'" type="success">开启</el-tag>
          <el-tag v-else-if="dataInfo.seoSearch === 'false'" type="warning">关闭</el-tag>
          <span v-else> - </span>
        </el-descriptions-item>
        <!-- 3 -->
        <el-descriptions-item label="分类描述" :span="2"> {{ dataInfo.description }} </el-descriptions-item>
        <!-- 4 -->
        <el-descriptions-item label="SEO标题"> {{ dataInfo.seoTitle }} </el-descriptions-item>
        <el-descriptions-item label="SEO关键字"> {{ dataInfo.seoKeywords }} </el-descriptions-item>
        <!-- 5 -->
        <el-descriptions-item label="SEO描述" :span="2"> {{ dataInfo.seoDescription }} </el-descriptions-item>
        <!-- 6 -->

        <!-- 7 -->
      </el-descriptions>
      <muses-descriptions :groups="[auditGroup]" :data="{ ...dataInfo, id: recordId }" />
      <template #footer><el-button @click="doClose()">关闭</el-button></template>
    </muses-dialog>
  </div>
</template>

<script>
import { auditGroup } from '@/views/admin/system/audit'
import MusesDescriptions from '@/plugins/muses/components/descriptions'
import api from '@/api/content'
import { ElButton, ElDescriptions, ElDescriptionsItem, ElTag } from 'element-plus'
import { useDevice } from '@/utils/useDevice'

export default {
  setup() {
    return { device: useDevice() }
  },
  components: { MusesDescriptions, ElButton, ElDescriptions, ElDescriptionsItem, ElTag },

  props: {
    dialogVisible: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      auditGroup,
      recordId: null,
      dataInfo: {
        id: null,
        name: null,
        parentName: null,
        articleCount: 0,
        slug: null,
        description: null,
        seoTitle: null,
        seoKeywords: null,
        seoDescription: null,
        visible: null,
        seoSearch: null,
        enabled: null,
        createUsername: null,
        createTime: null,
        updateUsername: null,
        updateTime: null
      }
    }
  },
  computed: {},
  methods: {
    initData(dataId) {
      this.recordId = dataId
      this.$nextTick(() => {
        this.queryDetail(dataId)
      })
    },
    queryDetail(dataId) {
      api
        .queryCategoryDetail({ categoryId: dataId })
        .then((res) => {
          const { data } = res
          Object.keys(this.dataInfo).forEach((key) => {
            this.dataInfo[key] = data[key] == null || data[key] === '' ? '-' : data[key].toString()
          })
        })
        .catch(() => {
          Object.keys(this.dataInfo).forEach((key) => {
            this.dataInfo[key] = '-'
          })
        })
    },
    doClose() {
      Object.keys(this.dataInfo).forEach((key) => {
        this.dataInfo[key] = ''
      })
      this.$emit('showDetailDone')
    },
    handleClose() {
      this.doClose()
    }
  }
}
</script>

<style scoped></style>
