<template>
  <div>
    <muses-dialog v-if="dialogVisible" title="页面详情" :width="760" @close="doClose()">
      <el-descriptions :column="device === 'mobile' ? 1 : 2" border>
        <!-- 1 -->
        <el-descriptions-item label="页面名称"> {{ dataInfo.pageName }} </el-descriptions-item>
        <el-descriptions-item label="页面编码"> {{ dataInfo.pageLabel }} </el-descriptions-item>
        <el-descriptions-item label="页面排序"> {{ dataInfo.pageSort }} </el-descriptions-item>
        <el-descriptions-item label="横幅高度">{{ dataInfo.bannerHeight ? dataInfo.bannerHeight + ' px' : '自动' }}</el-descriptions-item>
        <el-descriptions-item label="展示模式">
          <el-tag v-if="dataInfo.displayMode === 'BANNER'" type="primary">顶部横幅</el-tag>
          <el-tag v-else-if="dataInfo.displayMode === 'FULL'" type="primary">全屏背景</el-tag>
          <el-tag v-else-if="dataInfo.displayMode === 'MINI'" type="success">精简横幅</el-tag>
          <el-tag v-else-if="dataInfo.displayMode === 'NONE'" type="info">不展示</el-tag>
          <span v-else> - </span>
        </el-descriptions-item>
        <!-- 2 -->

        <!-- 3 -->
      </el-descriptions>
      <muses-descriptions :groups="[auditGroup]" :data="{ ...dataInfo, id: recordId }" />
      <template #footer><el-button @click="doClose()">关闭</el-button></template>
    </muses-dialog>
  </div>
</template>

<script>
import { auditGroup } from '@/views/admin/base/audit'
import MusesDescriptions from '@/plugins/muses/components/descriptions'
import website from '@/api/website'
import { useDevice } from '@/utils/useDevice'

export default {
  setup() {
    const device = useDevice()
    return { device }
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
        id: '',
        pageName: '',
        pageLabel: '',
        displayMode: '',
        pageSort: '',
        createUsername: '',
        createTime: '',
        updateUsername: '',
        updateTime: ''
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
      website
        .queryPageDetail({ pageId: dataId })
        .then((res) => {
          const { data } = res
          Object.keys(this.dataInfo).forEach((key) => {
            this.dataInfo[key] = data[key] == null || data[key] === '' ? '-' : data[key].toString()
          })
        })
        .catch(() => {
          this.doClose()
        })
    },
    handleClose() {
      this.doClose()
    },
    doClose() {
      Object.keys(this.dataInfo).forEach((key) => {
        this.dataInfo[key] = ''
      })
      this.$emit('showDetailDone')
    }
  }
}
</script>

<style scoped></style>
