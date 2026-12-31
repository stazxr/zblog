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
        <el-form-item label="页面名称" prop="pageName">
          <el-input
            v-model="formData.pageName"
            :style="isMobile ? '' : 'width: 380px;'"
            maxlength="25"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="页面标识" prop="pageLabel">
          <el-input
            v-model="formData.pageLabel"
            :style="isMobile ? '' : 'width: 380px;'"
            maxlength="25"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="展示模式" prop="displayMode">
          <el-select v-model="formData.displayMode" :style="isMobile ? '' : 'width: 380px;'" placeholder="展示模式">
            <el-option v-for="item in displayModeList" :key="item.value" :label="item.name" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="['BANNER', 'MINI'].includes(formData.displayMode)" label="横幅高度" prop="bannerHeight">
          <el-input-number v-model="formData.bannerHeight" :min="0" :max="900" :precision="0" :step="10" />
          <small style="margin-left: 12px">像素，0 为自动，最小 120</small>
        </el-form-item>
        <el-form-item label="页面排序" prop="pageSort">
          <el-input-number
            v-model.number="formData.pageSort"
            :min="0"
            :max="99999"
            :style="isMobile ? '' : 'width: 380px;'"
            step-strictly
            controls-position="right"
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
import dictApi from '@/api/dict'
import pageApi from '@/api/page'
import { useDevice } from '@/utils/useDevice'

export default {
  setup() {
    const device = useDevice()
    return { device }
  },
  components: { ElForm, ElFormItem, ElInput, ElSelect, ElOption, ElInputNumber, ElButton },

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
      displayModeList: [],
      formData: {
        id: null,
        version: null,
        pageName: null,
        pageLabel: null,
        displayMode: 'BANNER',
        bannerHeight: 0,
        pageSort: 99999
      },
      formRules: {
        pageName: [{ required: true, message: '请输入页面名称', trigger: 'blur' }],
        pageLabel: [{ required: true, message: '请输入页面标识', trigger: 'blur' }],
        displayMode: [{ required: true, message: '请选择页面展示模式', trigger: 'change' }],
        pageSort: [{ required: true, message: '请选择页面排序', trigger: 'change' }]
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
      if (dataId != null && dataId !== '') {
        this.$nextTick(() => {
          this.getPageDetail(dataId)
        })
      }
      this.loadDisplayModeList()
    },
    getPageDetail(dataId) {
      pageApi
        .queryPageDetail({ pageId: dataId })
        .then((res) => {
          const { data } = res
          Object.keys(this.formData).forEach((key) => {
            this.formData[key] = data[key]
          })
        })
        .catch(() => {
          this.doClose()
        })
    },
    loadDisplayModeList() {
      dictApi
        .queryConfListByDictKey({ dictKey: 'PAGE_DISPLAY_MODE_CONFIG' })
        .then((res) => {
          const { data } = res
          this.displayModeList = data
        })
        .catch(() => {
          this.displayModeList = []
        })
    },
    submit() {
      this.saveError = ''
      this.$refs.addOrEditForm.validate((valid) => {
        if (valid) {
          this.submitLoading = true
          if (this.formData.id === null) {
            // add
            pageApi
              .addPage(this.formData, { silent: true })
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
            pageApi
              .editPage(this.formData, { silent: true })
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
        version: null,
        pageName: null,
        pageLabel: null,
        displayMode: 'BANNER',
        bannerHeight: 0,
        pageSort: 99999
      }
      this.$refs.addOrEditForm?.clearValidate()
      this.submitLoading = false
      this.$emit('addOrEditDone', result)
    }
  }
}
</script>

<style scoped>
:deep(.el-input-number .el-input__inner) {
  text-align: left;
}
</style>
