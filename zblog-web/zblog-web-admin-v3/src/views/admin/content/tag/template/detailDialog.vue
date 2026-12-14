<template>
  <div>
    <el-dialog
      title="标签详情"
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
        <el-descriptions-item label="标签序列"> {{ dataInfo.id }} </el-descriptions-item>
        <el-descriptions-item label="标签名称"> {{ dataInfo.name }} </el-descriptions-item>
        <el-descriptions-item label="路径标识"> {{ dataInfo.slug }} </el-descriptions-item>
        <el-descriptions-item label="标签状态">
          <el-tag v-if="dataInfo.enabled === 'true'">启用</el-tag>
          <el-tag v-else-if="dataInfo.enabled === 'false'" type="warning">禁用</el-tag>
          <span v-else> - </span>
        </el-descriptions-item>
        <!-- 2 -->
        <el-descriptions-item label="文章数" :span="2"> {{ dataInfo.articleCount }} </el-descriptions-item>
        <el-descriptions-item label="SEO收录状态" :span="2">
          <el-tag v-if="dataInfo.seoSearch === 'true'">开启</el-tag>
          <el-tag v-else-if="dataInfo.seoSearch === 'false'" type="warning">关闭</el-tag>
          <span v-else> - </span>
        </el-descriptions-item>
        <!-- 3 -->
        <el-descriptions-item label="SEO标题" :span="2"> {{ dataInfo.seoTitle }} </el-descriptions-item>
        <el-descriptions-item label="SEO关键字" :span="2"> {{ dataInfo.seoKeywords }} </el-descriptions-item>
        <!-- 4 -->
        <el-descriptions-item label="SEO描述" :span="4"> {{ dataInfo.seoDescription }} </el-descriptions-item>
        <!-- 5 -->
        <el-descriptions-item label="创建用户" :span="2"> {{ dataInfo.createUsername }} </el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2"> {{ dataInfo.createTime }} </el-descriptions-item>
        <!-- 6 -->
        <el-descriptions-item label="修改用户" :span="2"> {{ dataInfo.updateUsername }} </el-descriptions-item>
        <el-descriptions-item label="修改时间" :span="2"> {{ dataInfo.updateTime }} </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script>
import * as api from '@/api/content'
import { ElDialog, ElDescriptions, ElDescriptionsItem, ElTag } from 'element-plus'
import 'element-plus/es/components/dialog/style/css'
import 'element-plus/es/components/descriptions/style/css'
import 'element-plus/es/components/descriptions-item/style/css'
import 'element-plus/es/components/tag/style/css'
import { useDevice } from '@/utils/useDevice'

export default {
  setup() { return { device:useDevice() } },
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
        id: null,
        name: null,
        articleCount: 0,
        slug: null,
        seoTitle: null,
        seoKeywords: null,
        seoDescription: null,
        seoSearch: null,
        enabled: null,
        createUsername: null,
        createTime: null,
        updateUsername: null,
        updateTime: null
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
      api.queryTagDetail({ tagId: dataId }).then(res => {
        const { data } = res
        Object.keys(this.dataInfo).forEach(key => {
          this.dataInfo[key] = data[key] == null || data[key] === '' ? '-' : data[key].toString()
        })
      }).catch(() => {
        Object.keys(this.dataInfo).forEach(key => {
          this.dataInfo[key] = '-'
        })
      })
    },
    doClose() {
      Object.keys(this.dataInfo).forEach(key => {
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

<style scoped>

</style>
