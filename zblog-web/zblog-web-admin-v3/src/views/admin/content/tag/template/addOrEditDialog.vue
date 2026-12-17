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
        label-width="100px"
      >
        <el-form-item label="标签名称" prop="name">
          <el-input v-model="formData.name" :style="isMobile ? '' : 'width: 168px;'" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="路径标识" prop="slug">
          <el-input v-model="formData.slug" :style="isMobile ? '' : 'width: 168px;'" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="SEO标题" prop="seoTitle">
          <el-input
            v-model="formData.seoTitle"
            :style="isMobile ? '' : 'width: 450px;'"
            maxlength="255"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="SEO关键词" prop="seoKeywords">
          <el-input
            v-model="formData.seoKeywords"
            :style="isMobile ? '' : 'width: 450px;'"
            maxlength="255"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="SEO描述" prop="seoDescription">
          <el-input
            v-model="formData.seoDescription"
            :style="isMobile ? '' : 'width: 450px;'"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="收录状态" prop="seoSearch">
          <el-select v-model="formData.seoSearch" placeholder="SEO收录状态" :style="isMobile ? '' : 'width: 168px;'">
            <el-option v-for="item in seoSearchEnums" :key="item.value" :label="item.name" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="标签状态" prop="enabled">
          <el-select v-model="formData.enabled" placeholder="标签状态" :style="isMobile ? '' : 'width: 168px;'">
            <el-option v-for="item in enabledEnums" :key="item.value" :label="item.name" :value="item.value" />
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
import api from '@/api/content'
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
      seoSearchEnums: [
        { name: '开启', value: true },
        { name: '关闭', value: false }
      ],
      enabledEnums: [
        { name: '启用', value: true },
        { name: '禁用', value: false }
      ],
      formData: {
        id: null,
        name: null,
        slug: null,
        seoTitle: null,
        seoKeywords: null,
        seoDescription: null,
        seoSearch: false,
        enabled: true
      },
      formRules: {
        name: [{ required: true, message: '请输入标签名称', trigger: 'blur' }],
        slug: [{ required: true, message: '请输入标签路径标识', trigger: 'blur' }],
        seoSearch: [{ required: true, message: '请选择SEO收录配置', trigger: 'change' }],
        enabled: [{ required: true, message: '请选择标签状态', trigger: 'change' }]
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
      api
        .queryTagDetail({ tagId: dataId })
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
        name: null,
        slug: null,
        seoTitle: null,
        seoKeywords: null,
        seoDescription: null,
        seoSearch: false,
        enabled: true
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
            api
              .addTag(this.formData, { silent: true })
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
              .editTag(this.formData, { silent: true })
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

<style rel="stylesheet/scss" lang="scss" scoped></style>
