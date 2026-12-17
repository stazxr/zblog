<template>
  <div>
    <muses-dialog
      v-if="dialogVisible"
      :title="dialogTitle"
      :width="520"
      editing
      :busy="submitLoading"
      :error="saveError"
      @close="handleClose"
    >
      <el-form
        class="business-form"
        scroll-to-error
        ref="addOrEditForm"
        :inline="!isMobile"
        :model="formData"
        :rules="formRules"
        label-width="80px"
      >
        <el-form-item label="敏感词" prop="word">
          <el-input v-model="formData.word" :style="isMobile ? '' : 'width: 380px;'" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="formData.status" :style="isMobile ? '' : 'width: 380px;'">
            <el-option v-for="item in statusEnabled" :key="item.value" :label="item.name" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="formData.remark"
            :style="isMobile ? '' : 'width: 380px;'"
            type="textarea"
            maxlength="100"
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
import { MusesMessage } from '@/plugins/muses/message'
import { ElForm, ElFormItem, ElInput, ElSelect, ElOption, ElButton } from 'element-plus'
import { useDevice } from '@/utils/useDevice'

export default {
  setup() {
    return { device: useDevice() }
  },
  components: { ElForm, ElFormItem, ElInput, ElSelect, ElOption, ElButton },

  props: {
    dialogVisible: {
      type: Boolean,
      default: false
    },
    dialogTitle: {
      type: String,
      default: ''
    }
  },
  data() {
    return {
      saveError: '',
      submitLoading: false,
      statusEnabled: [
        { name: '启用', value: 1 },
        { name: '禁用', value: 0 }
      ],
      formData: {
        id: null,
        word: null,
        remark: null,
        status: 1
      },
      formRules: {
        word: [{ required: true, message: '请输入敏感词', trigger: 'blur' }],
        status: [{ required: true, message: '请选择敏感词状态', trigger: 'change' }]
      }
    }
  },
  computed: {
    isMobile() {
      return this.device === 'mobile'
    }
  },
  methods: {
    initData(data) {
      this.saveError = ''
      if (data != null) {
        this.$nextTick(() => {
          this.getSensitiveWordDetail(data)
        })
      }
    },
    getSensitiveWordDetail(data) {
      Object.keys(this.formData).forEach((key) => {
        this.formData[key] = data[key]
      })
    },
    submit() {
      this.saveError = ''
      this.$refs.addOrEditForm.validate((valid) => {
        if (valid) {
          this.submitLoading = true
          if (this.formData.id === null) {
            // add
            api
              .addSensitiveWord(this.formData, { silent: true })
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
          } else {
            // edit
            api
              .editSensitiveWord(this.formData, { silent: true })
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
        word: null,
        remark: null,
        status: 1
      }
      this.$refs.addOrEditForm?.clearValidate()
      this.submitLoading = false
      this.$emit('addOrEditDone', result)
    }
  }
}
</script>

<style scoped></style>
