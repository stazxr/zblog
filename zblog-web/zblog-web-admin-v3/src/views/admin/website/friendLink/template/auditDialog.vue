<template>
  <div>
    <el-dialog
      title="友链审核"
      :model-value="dialogVisible"
      :fullscreen="isMobile"
      :close-on-click-modal="false"
      :close-on-press-escape="true"
      :before-close="handleClose"
      append-to-body
      width="520px"
    >
      <el-form ref="auditForm" :inline="!isMobile" :model="formData" :rules="formRules" label-width="80px">
        <el-form-item label="审核结果" prop="auditStatus">
          <el-select v-model="formData.status" :style="isMobile ? '' : 'width: 380px;'" placeholder="审核结果">
            <el-option v-for="item in statusList" :key="item.value" :label="item.name" :value="item.value" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer><div class="dialog-footer">
        <el-button link @click="cancel">取 消</el-button>
        <el-button :loading="submitLoading" type="primary" @click="submit">确 认</el-button>
      </div></template>
    </el-dialog>
  </div>
</template>

<script>
import * as website from '@/api/website'
import { MusesMessage } from '@/plugins/muses/message'
import { ElDialog, ElForm, ElFormItem, ElSelect, ElOption, ElButton } from 'element-plus'
import 'element-plus/es/components/dialog/style/css'
import 'element-plus/es/components/form/style/css'
import 'element-plus/es/components/form-item/style/css'
import 'element-plus/es/components/select/style/css'
import 'element-plus/es/components/option/style/css'
import 'element-plus/es/components/button/style/css'
import { useDevice } from '@/utils/useDevice'

export default {
  setup() {
    const device = useDevice()
    return { device }
  },
  components: { ElDialog, ElForm, ElFormItem, ElSelect, ElOption, ElButton },

  props: {
    dialogVisible: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      submitLoading: false,
      statusList: [],
      formData: {
        id: null,
        status: null
      },
      formRules: {
        status: [
          { required: true, message: '请选择审核结果', trigger: 'blur' }
        ]
      }
    }
  },
  computed: {
    isMobile() {
      return this.device === 'mobile'
    }
  },
  methods: {
    initData(dataId) {
      this.$nextTick(() => {
        this.queryFriendLinkDetail(dataId)
      })
      this.loadStatusList()
    },
    queryFriendLinkDetail(dataId) {
      website.queryFriendLinkDetail({ friendLinkId: dataId }).then(res => {
        const { data } = res
        this.formData.id = data.id
      }).catch(() => {
        this.doClose()
      })
    },
    loadStatusList() {
      website.queryConfListByDictKey({ dictKey: 'AUDIT_STATUS_1_CONFIG' }).then(res => {
        const { data } = res
        this.statusList = data
      }).catch(() => {
        this.statusList = []
      })
    },
    submit() {
      this.$refs.auditForm.validate((valid) => {
        if (valid) {
          this.submitLoading = true
          const param = {
            friendLinkId: this.formData.id,
            status: this.formData.status
          }
          website.auditFriendLink(param).then(res => {
            MusesMessage.success(res.message)
            this.doClose(true)
          }).catch(() => {}).finally(() => {
            this.submitLoading = false
          })
        }
      })
    },
    cancel() {
      this.handleClose()
    },
    handleClose() {
      if (!this.submitLoading) {
        MusesMessage.confirm('是否确认关闭弹窗？').then(() => {
          this.doClose()
        }).catch(() => {})
      }
    },
    doClose(result = false) {
      this.formData = {
        id: null,
        status: null
      }
      this.$refs.auditForm.clearValidate()
      this.submitLoading = false
      this.$emit('auditDone', result)
    }
  }
}
</script>

<style scoped>

</style>
