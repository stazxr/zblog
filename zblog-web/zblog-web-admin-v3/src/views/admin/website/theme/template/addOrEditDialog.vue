<template>
  <div>
    <muses-dialog
      v-if="dialogVisible"
      :title="dialogTitle"
      :width="530"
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
        label-width="100px"
      >
        <el-form-item label="主题名称" prop="themeName">
          <el-input
            v-model="formData.themeName"
            :style="isMobile ? '' : 'width: 360px;'"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="主题类型" prop="themeType">
          <el-select
            v-model="formData.themeType"
            placeholder="主题类型"
            :disabled="formData.id != null"
            :style="isMobile ? '' : 'width: 360px;'"
          >
            <el-option v-for="item in themeTypeEnums" :key="item.value" :label="item.name" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="主题色" prop="themeColor">
          <el-color-picker v-model="formData.themeColor" color-format="hex" />
          <small style="margin-left: 12px">{{ formData.themeColor || '沿用站点配色' }}</small>
        </el-form-item>
        <el-form-item label="遮罩浓度" prop="maskOpacity">
          <el-input-number v-model="formData.maskOpacity" :min="0" :max="100" :precision="0" :step="5" />
          <small style="margin-left: 12px">%（0 为透明）</small>
        </el-form-item>
        <el-form-item label="主题描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="4"
            maxlength="200"
            show-word-limit
            :style="isMobile ? '' : 'width: 360px;'"
          />
        </el-form-item>
        <el-form-item label="主题预览图" prop="previewCover">
          <muses-image-upload
            v-model="formData.previewCover"
            @on-success="handleUploadSuccess"
            @on-remove="handleUploadRemove"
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
import themeApi from '@/api/theme'
import { useDevice } from '@/utils/useDevice'

export default {
  setup() {
    const device = useDevice()
    return { device }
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
      themeTypeEnums: [
        { name: '移动端', value: 'MOBILE' },
        { name: 'PC端', value: 'PC' }
      ],
      formData: {
        id: null,
        version: null,
        themeName: null,
        themeType: null,
        previewCover: null,
        previewCoverId: null,
        themeColor: null,
        maskOpacity: 35,
        description: null
      },
      formRules: {
        themeName: [{ required: true, message: '请输入主题名称', trigger: 'blur' }],
        themeType: [{ required: true, message: '请选择主题类型', trigger: 'change' }]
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
        if (dataId != null && dataId !== '') {
          this.queryDetail(dataId)
        }
      })
    },
    handleUploadSuccess(file) {
      this.formData.previewCoverId = file.fileId
      this.formData.previewCover = file.fileAccessUrl
    },
    handleUploadRemove() {
      this.formData.previewCoverId = null
      this.formData.previewCover = null
    },
    queryDetail(dataId) {
      themeApi
        .queryThemeDetail({ themeId: dataId })
        .then((res) => {
          const { data } = res
          Object.keys(this.formData).forEach((key) => {
            this.formData[key] = data[key]
          })
        })
        .catch(() => {
          setTimeout(() => {
            this.doClose()
          }, 500)
        })
    },
    submit() {
      this.saveError = ''
      this.$refs.addOrEditForm.validate((valid) => {
        if (valid) {
          this.submitLoading = true
          if (this.formData.id == null || this.formData.id === '') {
            // add
            themeApi
              .addTheme(this.formData, { silent: true })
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
            themeApi
              .editTheme(this.formData, { silent: true })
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
    handleClose() {
      if (!this.submitLoading) {
        MusesMessage.confirm('确认关闭？')
          .then(() => {
            this.doClose()
          })
          .catch(() => {})
      }
    },
    cancel() {
      this.handleClose()
    },
    doClose(result = false) {
      this.formData = {
        id: null,
        version: null,
        themeName: null,
        themeType: null,
        previewCover: null,
        previewCoverId: null,
        themeColor: null,
        maskOpacity: 35,
        description: null
      }
      this.$refs.addOrEditForm?.clearValidate()
      this.submitLoading = false
      this.$emit('addOrEditDone', result)
    }
  }
}
</script>

<style rel="stylesheet/scss" lang="scss" scoped>
:deep(.el-input-number .el-input__inner) {
  text-align: left;
}
</style>
