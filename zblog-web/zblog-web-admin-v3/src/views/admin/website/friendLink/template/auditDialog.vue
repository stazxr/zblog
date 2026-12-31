<template>
  <div>
    <muses-dialog
      v-if="dialogVisible"
      title="友链审核"
      :width="520"
      editing
      :busy="submitLoading"
      :error="saveError"
      @close="handleClose"
    >
      <el-form
        class="business-form"
        scroll-to-error
        ref="auditForm"
        :inline="!isMobile"
        :model="formData"
        :rules="formRules"
        label-width="80px"
      >
        <el-form-item label="审核结果" prop="auditStatus">
          <el-select v-model="formData.status" :style="isMobile ? '' : 'width: 380px;'" placeholder="审核结果">
            <el-option v-for="item in statusList" :key="item.value" :label="item.name" :value="item.value" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button :disabled="submitLoading" @click="cancel">取消</el-button>
        <el-button :loading="submitLoading" type="primary" @click="submit">确认</el-button>
      </template>
    </muses-dialog>
  </div>
</template>

<script>
import dictApi from '@/api/dict'
import friendLinkApi from '@/api/friendLink'
import { useDevice } from '@/utils/useDevice'

export default {
  setup() {
    const device = useDevice()
    return { device }
  },
  components: { ElForm, ElFormItem, ElSelect, ElOption, ElButton },

  props: {
    dialogVisible: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      saveError: '',
      submitLoading: false,
      statusList: [],
      formData: {
        id: null,
        version: null,
        status: null
      },
      formRules: {
        status: [{ required: true, message: '请选择审核结果', trigger: 'blur' }]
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
      this.saveError = ''
      this.$nextTick(() => {
        this.queryFriendLinkDetail(dataId)
      })
      this.loadStatusList()
    },
    queryFriendLinkDetail(dataId) {
      friendLinkApi
        .queryFriendLinkDetail({ friendLinkId: dataId })
        .then((res) => {
          const { data } = res
          this.formData.id = data.id
            this.formData.version = data.version
        })
        .catch(() => {
          this.doClose()
        })
    },
    loadStatusList() {
      dictApi
        .queryConfListByDictKey({ dictKey: 'AUDIT_STATUS_1_CONFIG' })
        .then((res) => {
          const { data } = res
          this.statusList = data
        })
        .catch(() => {
          this.statusList = []
        })
    },
    submit() {
      this.saveError = ''
      this.$refs.auditForm.validate((valid) => {
        if (valid) {
          this.submitLoading = true
          const param = {
            friendLinkId: this.formData.id,
              version: this.formData.version,
            status: this.formData.status
          }
          friendLinkApi
            .auditFriendLink(param, { silent: true })
            .then((res) => {
              MusesMessage.success(res.message)
              this.doClose(true)
            })
            .catch((error) => {
              this.saveError = error.message || '提交失败，请稍后重试'
            })
            .finally(() => {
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
        MusesMessage.confirm('是否确认关闭弹窗？')
          .then(() => {
            this.doClose()
          })
          .catch(() => {})
      }
    },
    doClose(result = false) {
      this.formData = {
        id: null,
        version: null,
        status: null
      }
      this.$refs.auditForm.clearValidate()
      this.submitLoading = false
      this.$emit('auditDone', result)
    }
  }
}
</script>

<style scoped></style>
