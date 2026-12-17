<template>
  <div>
    <muses-dialog
      v-if="dialogVisible"
      :title="dialogTitle"
      :width="600"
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
        label-width="90px"
      >
        <el-form-item label="链接名称" prop="linkName">
          <el-input
            v-model="formData.linkName"
            :style="isMobile ? '' : 'width: 170px;'"
            maxlength="25"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="链接类型" prop="linkType">
          <el-input
            v-model="formData.linkType"
            :style="isMobile ? '' : 'width: 170px;'"
            maxlength="30"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="链接状态" prop="enabled">
          <el-select v-model="formData.enabled" :style="isMobile ? '' : 'width: 170px;'">
            <el-option v-for="item in enabledList" :key="item.value" :label="item.name" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="链接排序" prop="sort">
          <el-input-number
            v-model.number="formData.sort"
            :min="1"
            :max="99999"
            step-strictly
            controls-position="right"
            :style="isMobile ? '' : 'width: 170px;'"
          />
        </el-form-item>
        <el-form-item label="链接地址" prop="linkUrl">
          <el-input
            v-model="formData.linkUrl"
            :style="isMobile ? '' : 'width: 445px;'"
            maxlength="1000"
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
import website from '@/api/website'
import { MusesMessage } from '@/plugins/muses/message'
import { ElForm, ElFormItem, ElInput, ElSelect, ElOption, ElInputNumber, ElButton } from 'element-plus'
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
      enabledList: [
        { name: '启用', value: true },
        { name: '禁用', value: false }
      ],
      formData: {
        id: null,
        linkName: null,
        linkType: null,
        linkUrl: null,
        enabled: true,
        sort: 99999
      },
      formRules: {
        linkName: [{ required: true, message: '请填写链接名称', trigger: 'blur' }],
        linkType: [{ required: true, message: '请填写链接类型', trigger: 'blur' }],
        enabled: [{ required: true, message: '请选择链接状态', trigger: 'change' }],
        sort: [{ required: true, message: '请输入链接排序', trigger: 'blur' }]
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
    queryDetail(dataId) {
      website
        .queryWebsiteLinkDetail({ websiteLinkId: dataId })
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
    doClose(result = false) {
      this.formData = {
        id: null,
        linkName: null,
        linkType: null,
        linkUrl: null,
        enabled: true,
        sort: 99999
      }
      this.$refs.addOrEditForm?.clearValidate()
      this.$emit('addOrEditDone', result)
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
    submit() {
      this.saveError = ''
      this.$refs.addOrEditForm.validate((valid) => {
        if (valid) {
          this.submitLoading = true
          if (this.formData.id == null || this.formData.id === '') {
            // add
            website
              .addWebsiteLink(this.formData, { silent: true })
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
            website
              .editWebsiteLink(this.formData, { silent: true })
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
    }
  }
}
</script>

<style rel="stylesheet/scss" lang="scss" scoped>
:deep(.el-input-number .el-input__inner) {
  text-align: left;
}
</style>
