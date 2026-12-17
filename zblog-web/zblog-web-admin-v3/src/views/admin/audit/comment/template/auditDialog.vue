<template>
  <div>
    <muses-dialog
      v-if="dialogVisible"
      title="评论审核"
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
        <el-form-item label="评论内容" prop="content">
          <div class="audit-content" v-html="cleanComment(formData.content || '-')" />
        </el-form-item>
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
import api from '@/api/audit'
import managementApi from '@/api/management'
const { queryConfListByDictKey } = managementApi
import { MusesMessage } from '@/plugins/muses/message'
import { ElForm, ElFormItem, ElSelect, ElOption, ElInput, ElButton } from 'element-plus'
import { useDevice } from '@/utils/useDevice'
import { cleanComment } from '@/utils/cleanComment'

export default {
  setup() {
    return { device: useDevice(), cleanComment }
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
        id: null,
        content: null,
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
      this.$nextTick(() => {
        this.queryCommentDetail(dataId)
      })
      this.loadAuditStatusList()
    },
    queryCommentDetail(dataId) {
      api
        .queryCommentDetail({ commentId: dataId })
        .then((res) => {
          const { data } = res
          this.formData.id = data.id
          this.formData.content = data.content
        })
        .catch(() => {
          this.doClose()
        })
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
          const param = {
            commentId: this.formData.id,
            status: this.formData.auditStatus,
            reason: this.formData.auditReason
          }
          api
            .auditComment(param, { silent: true })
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
        content: null,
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

<style scoped>
.audit-content {
  width: 380px;
  min-height: 80px;
  max-height: 240px;
  padding: 10px 12px;
  overflow-y: auto;
  box-sizing: border-box;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  background: #f5f7fa;
  color: #606266;
  line-height: 24px;
  word-break: break-word;
}

.audit-content >>> img {
  max-width: 48px;
  max-height: 48px;
  margin: 2px 4px;
  border-radius: 4px;
  vertical-align: middle;
  object-fit: contain;
}

@media screen and (max-width: 768px) {
  .audit-content {
    width: 100%;
  }
}
</style>
