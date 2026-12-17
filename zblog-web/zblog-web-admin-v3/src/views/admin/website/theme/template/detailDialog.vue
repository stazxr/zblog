<template>
  <div>
    <muses-dialog v-if="dialogVisible" title="主题详情" :width="760" @close="doClose()">
      <el-descriptions :column="device === 'mobile' ? 1 : 2" border>
        <!-- 1 -->

        <el-descriptions-item label="主题名称"> {{ dataInfo.themeName }} </el-descriptions-item>
        <el-descriptions-item label="主题类型"> {{ dataInfo.themeType }} </el-descriptions-item>
        <el-descriptions-item label="作者"> {{ dataInfo.ownerName }} </el-descriptions-item>
        <!-- 2 -->
        <el-descriptions-item label="主题归属"> {{ dataInfo.ownerType }} </el-descriptions-item>
        <el-descriptions-item label="主题状态">
          <span v-if="dataInfo.ownerType === 'SYSTEM'">
            <el-tag v-if="dataInfo.isDefault === true" type="success">默认主题</el-tag>
            <el-tag v-else type="info">普通主题</el-tag>
          </span>
          <span v-else-if="dataInfo.ownerType === 'USER'">
            <el-tag v-if="dataInfo.isActive === true" type="success">已激活</el-tag>
            <el-tag v-else type="info">未激活</el-tag>
          </span>
          <span v-else>-</span>
        </el-descriptions-item>
        <!-- 3 -->

        <!-- 4 -->
      </el-descriptions>
      <muses-descriptions :groups="[auditGroup]" :data="{ ...dataInfo, id: recordId }" />
      <template #footer><el-button @click="doClose()">关闭</el-button></template>
    </muses-dialog>
  </div>
</template>

<script>
import { auditGroup } from '@/views/admin/system/audit'
import MusesDescriptions from '@/plugins/muses/components/descriptions'
import website from '@/api/website'
import { ElButton, ElDescriptions, ElDescriptionsItem, ElTag } from 'element-plus'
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
        themeName: '',
        themeType: '',
        ownerType: '',
        ownerName: '',
        isDefault: '',
        isActive: '',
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
        .queryThemeDetail({ themeId: dataId })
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
