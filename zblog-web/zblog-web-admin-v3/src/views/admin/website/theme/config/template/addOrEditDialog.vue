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
        <el-form-item label="页面名称" prop="pageId">
          <el-select v-model="formData.pageId" :style="isMobile ? '' : 'width: 360px;'" placeholder="请选择页面">
            <el-option
              v-for="item in pageList"
              :key="item.id"
              :label="item.pageName + '（' + item.pageLabel + '）'"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="页面封面" prop="pageCover">
          <muses-image-upload
            v-model="formData.pageCover"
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
import pageApi from '@/api/page'
import themePageApi from '@/api/themePage'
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
      pageList: [],
      formData: {
        id: null,
        version: null,
        themeId: null,
        pageId: null,
        pageCover: null,
        pageCoverId: null
      },
      formRules: {
        pageId: [{ required: true, message: '请选择页面', trigger: 'change' }],
        pageCover: [{ required: true, message: '请上传页面封面', trigger: 'blur' }]
      }
    }
  },
  computed: {
    isMobile() {
      return this.device === 'mobile'
    }
  },
  methods: {
    initData(themeId, dataId, pageId = null) {
      this.formData.pageId = pageId
      this.saveError = ''
      this.formData.themeId = themeId
      if (dataId != null && dataId !== '') {
        this.$nextTick(() => {
          this.getThemePageDetail(dataId)
        })
      }
      this.loadPageList()
    },
    handleUploadSuccess(file) {
      this.formData.pageCoverId = file.fileId
      this.formData.pageCover = file.fileAccessUrl
    },
    handleUploadRemove() {
      this.formData.pageCoverId = null
      this.formData.pageCover = null
    },
    getThemePageDetail(dataId) {
      if (dataId != null && dataId !== '') {
        themePageApi
          .queryThemePageDetail({ themePageId: dataId })
          .then((res) => {
            const { data } = res
            Object.keys(this.formData).forEach((key) => {
              this.formData[key] = data[key]
            })
          })
          .catch(() => {
            this.doClose()
          })
      }
    },
    loadPageList() {
      pageApi
        .pageList()
        .then((res) => {
          const { data } = res
          this.pageList = data
        })
        .catch(() => {
          this.pageList = []
        })
    },
    submit() {
      this.saveError = ''
      this.$refs.addOrEditForm.validate((valid) => {
        if (valid) {
          this.submitLoading = true
          if (this.formData.id == null || this.formData.id === '') {
            // add
            themePageApi
              .addThemePage(this.formData, { silent: true })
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
            themePageApi
              .editThemePage(this.formData, { silent: true })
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
        themeId: null,
        pageId: null,
        pageCover: null,
        pageCoverId: null
      }
      this.$refs.addOrEditForm?.clearValidate()
      this.submitLoading = false
      this.$emit('addOrEditDone', result)
    }
  }
}
</script>

<style lang="scss" scoped></style>
