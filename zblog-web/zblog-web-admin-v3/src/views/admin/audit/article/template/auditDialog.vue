<template>
  <div>
    <el-dialog
      title="文章审核"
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
          <el-select v-model="formData.auditStatus" :style="isMobile ? '' : 'width: 380px;'" placeholder="审核结果">
            <el-option v-for="item in auditStatusList" :key="item.value" :label="item.name" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注" prop="auditReason">
          <el-input v-model="formData.auditReason" :style="isMobile ? '' : 'width: 380px;'" type="textarea" maxlength="200" show-word-limit />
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
import * as api from '@/api/article'
import { queryConfListByDictKey } from '@/api/management'
import { MusesMessage } from '@/plugins/muses/message'
import { ElDialog, ElForm, ElFormItem, ElSelect, ElOption, ElInput, ElButton } from 'element-plus'
import 'element-plus/es/components/dialog/style/css'
import 'element-plus/es/components/form/style/css'
import 'element-plus/es/components/form-item/style/css'
import 'element-plus/es/components/select/style/css'
import 'element-plus/es/components/option/style/css'
import 'element-plus/es/components/input/style/css'
import 'element-plus/es/components/button/style/css'
import { useDevice } from '@/utils/useDevice'

export default {
  setup() { return { device:useDevice() } },
  components: { ElDialog, ElForm, ElFormItem, ElSelect, ElOption, ElInput, ElButton },

  props: {
    dialogVisible: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      submitLoading: false,
      auditStatusList: [],
      formData: {
        articleId: null,
        auditStatus: null,
        auditReason: null
      },
      formRules: {
        auditStatus: [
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
      this.formData.articleId = dataId
      this.loadAuditStatusList()
    },
    loadAuditStatusList() {
      queryConfListByDictKey({ dictKey: 'AUDIT_STATUS_1_CONFIG' }).then(res => {
        const { data } = res
        this.auditStatusList = data
      }).catch(() => {
        this.auditStatusList = []
      })
    },
    submit() {
      this.$refs.auditForm.validate((valid) => {
        if (valid) {
          this.submitLoading = true
          api.reviewArticle(this.formData).then(res => {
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

<style scoped>

</style>
