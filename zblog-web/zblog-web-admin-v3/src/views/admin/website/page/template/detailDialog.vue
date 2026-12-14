<template>
  <div>
    <el-dialog
      title="页面详情"
      :model-value="dialogVisible"
      :fullscreen="device === 'mobile'"
      :destroy-on-close="true"
      :close-on-click-modal="true"
      :close-on-press-escape="true"
      :before-close="handleClose"
      append-to-body
      width="520px"
    >
      <el-descriptions direction="vertical" :column="4" border>
        <!-- 1 -->
        <el-descriptions-item label="页面名称"> {{ dataInfo.pageName }} </el-descriptions-item>
        <el-descriptions-item label="页面编码"> {{ dataInfo.pageLabel }} </el-descriptions-item>
        <el-descriptions-item label="页面排序"> {{ dataInfo.pageSort }} </el-descriptions-item>
        <el-descriptions-item label="展示模式">
          <el-tag v-if="dataInfo.displayMode === 'BANNER'" type="primary">顶部横幅</el-tag>
          <el-tag v-else-if="dataInfo.displayMode === 'FULL'" type="primary">全屏背景</el-tag>
          <span v-else> - </span>
        </el-descriptions-item>
        <!-- 2 -->
        <el-descriptions-item label="创建用户" :span="2"> {{ dataInfo.createUsername }} </el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2"> {{ dataInfo.createTime }} </el-descriptions-item>
        <!-- 3 -->
        <el-descriptions-item label="修改用户" :span="2"> {{ dataInfo.updateUsername }} </el-descriptions-item>
        <el-descriptions-item label="修改时间" :span="2"> {{ dataInfo.updateTime }} </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script>
import * as website from '@/api/website'
import { ElDialog, ElDescriptions, ElDescriptionsItem, ElTag } from 'element-plus'
import 'element-plus/es/components/dialog/style/css'
import 'element-plus/es/components/descriptions/style/css'
import 'element-plus/es/components/descriptions-item/style/css'
import 'element-plus/es/components/tag/style/css'
import { useDevice } from '@/utils/useDevice'

export default {
  setup() {
    const device = useDevice()
    return { device }
  },
  components: { ElDialog, ElDescriptions, ElDescriptionsItem, ElTag },

  props: {
    dialogVisible: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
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
  computed: {

  },
  methods: {
    initData(dataId) {
      this.$nextTick(() => {
        this.queryDetail(dataId)
      })
    },
    queryDetail(dataId) {
      website.queryPageDetail({ pageId: dataId }).then(res => {
        const { data } = res
        Object.keys(this.dataInfo).forEach(key => {
          this.dataInfo[key] = data[key] == null || data[key] === '' ? '-' : data[key].toString()
        })
      }).catch(() => {
        this.doClose()
      })
    },
    handleClose() {
      this.doClose()
    },
    doClose() {
      Object.keys(this.dataInfo).forEach(key => {
        this.dataInfo[key] = ''
      })
      this.$emit('showDetailDone')
    }
  }
}
</script>

<style scoped>

</style>
