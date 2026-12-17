<template>
  <div>
    <muses-dialog
      v-if="dialogVisible"
      title="文章审核"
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
          <el-select v-model="formData.auditStatus" :style="isMobile ? '' : 'width: 380px;'" placeholder="审核结果">
            <el-option v-for="item in auditStatusList" :key="item.value" :label="item.name" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="auditReason">
          <el-input
            v-model="formData.auditReason"
            :style="isMobile ? '' : 'width: 380px;'"
            type="textarea"
            maxlength="200"
            show-word-limit
          />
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
import api from '@/api/article'
import managementApi from '@/api/management'
const { queryConfListByDictKey } = managementApi
import { MusesMessage } from '@/plugins/muses/message'
import { ElForm, ElFormItem, ElSelect, ElOption, ElInput, ElButton } from 'element-plus'
import { useDevice } from '@/utils/useDevice'

export default {
  setup() {
    return { device: useDevice() }
  },
  components: { ElForm, ElFormItem, ElSelect, ElOption, ElInput, ElButton },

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
      auditStatusList: [],
      formData: {
        articleId: null,
        auditStatus: null,
        auditReason: null
      },
      formRules: {
        auditStatus: [{ required: true, message: '请选择审核结果', trigger: 'blur' }]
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
      this.formData.articleId = dataId
      this.loadAuditStatusList()
    },
    loadAuditStatusList() {
      queryConfListByDictKey({ dictKey: 'AUDIT_STATUS_1_CONFIG' })
        .then((res) => {
          const { data } = res
          this.auditStatusList = data
        })
        .catch(() => {
          this.auditStatusList = []
        })
    },
    submit() {
      this.saveError = ''
      this.$refs.auditForm.validate((valid) => {
        if (valid) {
          this.submitLoading = true
          api
            .reviewArticle(this.formData, { silent: true })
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
        articleId: null,
        auditStatus: null,
        auditReason: null
      }
      this.$refs.auditForm?.clearValidate()
      this.submitLoading = false
      this.$emit('auditDone', result)
    }
  }
}
</script>

<style scoped></style>
