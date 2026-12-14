<template>
  <div>
    <el-dialog
      :title="dialogTitle"
      :model-value="dialogVisible"
      :fullscreen="isMobile"
      :close-on-click-modal="false"
      :close-on-press-escape="true"
      :before-close="handleClose"
      append-to-body
      width="600px"
    >
      <el-form ref="addOrEditForm" :inline="!isMobile" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="formData.name" :style="isMobile ? '' : 'width: 168px;'" maxlength="50" show-word-limit />
        </el-form-item>
        <el-form-item label="路径标识" prop="slug">
          <el-input v-model="formData.slug" :style="isMobile ? '' : 'width: 168px;'" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="上级分类" prop="pid">
          <el-select
            v-model="formData.pid"
            :style="isMobile ? '' : 'width: 450px;'"
            placeholder="上级分类"
            :disabled="isEditTopLevel"
          >
            <el-option label="无（一级分类）" :value="0" :disabled="isEditSecondLevel" />
            <el-option
              v-for="item in firstCategoryList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
              :disabled="!item.enabled || formData.id === item.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="SEO标题" prop="seoTitle">
          <el-input v-model="formData.seoTitle" :style="isMobile ? '' : 'width: 450px;'" maxlength="255" show-word-limit />
        </el-form-item>
        <el-form-item label="SEO关键词" prop="seoKeywords">
          <el-input v-model="formData.seoKeywords" :style="isMobile ? '' : 'width: 450px;'" maxlength="255" show-word-limit />
        </el-form-item>
        <el-form-item label="SEO描述" prop="seoDescription">
          <el-input v-model="formData.seoDescription" :style="isMobile ? '' : 'width: 450px;'" maxlength="500" show-word-limit />
        </el-form-item>
        <el-form-item label="收录状态" prop="seoSearch">
          <el-select v-model="formData.seoSearch" placeholder="SEO收录状态" :style="isMobile ? '' : 'width: 168px;'">
            <el-option v-for="item in seoSearchEnums" :key="item.value" :label="item.name" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="前台显示" prop="visible">
          <el-select v-model="formData.visible" placeholder="显示状态" :style="isMobile ? '' : 'width: 168px;'">
            <el-option v-for="item in visibleEnums" :key="item.value" :label="item.name" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="分类状态" prop="enabled">
          <el-select v-model="formData.enabled" placeholder="分类状态" :style="isMobile ? '' : 'width: 168px;'">
            <el-option v-for="item in enabledEnums" :key="item.value" :label="item.name" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="分类排序" prop="sort">
          <el-input-number
            v-model.number="formData.sort"
            :min="1"
            :max="99999"
            step-strictly
            controls-position="right"
            :style="isMobile ? '' : 'width: 168px;'"
          />
        </el-form-item>
        <el-form-item label="分类描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="4"
            maxlength="1000"
            show-word-limit
            :style="isMobile ? '' : 'width: 450px;'"
          />
        </el-form-item>
        <el-form-item label="分类略缩图" prop="imageUrl">
          <MusesImageUpload v-model="formData.imageUrl" accept="image/png,image/jpeg" @on-success="handleSuccess" @on-remove="removeImg" />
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
import * as api from '@/api/content'
import { MusesMessage } from '@/plugins/muses/message'
import { ElDialog, ElForm, ElFormItem, ElInput, ElSelect, ElOption, ElInputNumber, ElButton } from 'element-plus'
import 'element-plus/es/components/dialog/style/css'
import 'element-plus/es/components/form/style/css'
import 'element-plus/es/components/form-item/style/css'
import 'element-plus/es/components/input/style/css'
import 'element-plus/es/components/select/style/css'
import 'element-plus/es/components/option/style/css'
import 'element-plus/es/components/input-number/style/css'
import 'element-plus/es/components/button/style/css'
import { useDevice } from '@/utils/useDevice'

export default {
  setup() { return { device:useDevice() } },
  components: { ElDialog, ElForm, ElFormItem, ElInput, ElSelect, ElOption, ElInputNumber, ElButton },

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
      firstCategoryList: [],
      submitLoading: false,
      visibleEnums: [
        { name: '展示', value: true },
        { name: '隐藏', value: false }
      ],
      seoSearchEnums: [
        { name: '开启', value: true },
        { name: '关闭', value: false }
      ],
      enabledEnums: [
        { name: '启用', value: true },
        { name: '禁用', value: false }
      ],
      showImgUpload: false,
      langExt: {
        success: '上传成功!',
        fail: '上传失败!'
      },
      originalPid: null,
      formData: {
        id: null,
        pid: 0,
        name: null,
        slug: null,
        imageId: null,
        imageUrl: null,
        description: null,
        seoTitle: null,
        seoKeywords: null,
        seoDescription: null,
        visible: false,
        seoSearch: false,
        enabled: true,
        sort: 99999
      },
      formRules: {
        name: [
          { required: true, message: '请输入分类名称', trigger: 'blur' }
        ],
        slug: [
          { required: true, message: '请输入分类路径标识', trigger: 'blur' }
        ],
        pid: [
          { required: true, message: '请选择上级分类', trigger: 'change' }
        ],
        seoSearch: [
          { required: true, message: '请选择SEO收录配置', trigger: 'change' }
        ],
        visible: [
          { required: true, message: '请选择是否前台显示', trigger: 'change' }
        ],
        enabled: [
          { required: true, message: '请选择分类状态', trigger: 'change' }
        ],
        sort: [
          { required: true, message: '请输入分类排序', trigger: 'blur' }
        ]
      }
    }
  },
  computed: {
    isMobile() {
      return this.device === 'mobile'
    },
    isEdit() {
      return this.formData.id != null && this.formData.id !== ''
    },
    isEditTopLevel() {
      return this.isEdit && this.originalPid === 0
    },
    isEditSecondLevel() {
      return this.isEdit && this.originalPid !== null && this.originalPid !== 0
    }
  },
  methods: {
    initData(dataId) {
      this.getFirstCategoryList()
      this.$nextTick(() => {
        if (dataId != null && dataId !== '') {
          this.queryDetail(dataId)
        }
      })
    },
    getFirstCategoryList() {
      this.firstCategoryList = []
      api.queryFirstCategoryList().then(res => {
        this.firstCategoryList = res.data || []
      }).catch(() => {
        this.formData.pid = null
        this.firstCategoryList = []
      })
    },
    queryDetail(dataId) {
      api.queryCategoryDetail({ categoryId: dataId }).then(res => {
        const { data } = res
        this.originalPid = data.pid
        Object.keys(this.formData).forEach(key => {
          this.formData[key] = data[key]
        })
      }).catch(() => {
        setTimeout(() => { this.doClose() }, 500)
      })
    },
    handleSuccess(file) {
      this.formData.imageId = file.fileId
      MusesMessage.success('上传成功')
    },
    removeImg() {
      this.formData.imageId = null
      this.formData.imageUrl = null
    },
    doClose(result = false) {
      this.originalPid = null
      this.formData = {
        id: null,
        pid: 0,
        name: null,
        slug: null,
        imageId: null,
        imageUrl: null,
        description: null,
        seoTitle: null,
        seoKeywords: null,
        seoDescription: null,
        seoSearch: false,
        visible: false,
        enabled: true,
        sort: 99999
      }
      this.$refs.addOrEditForm?.clearValidate()
      this.showImgUpload = false
      this.submitLoading = false
      this.$emit('addOrEditDone', result)
    },
    handleClose() {
      if (!this.submitLoading) {
        MusesMessage.confirm('确认关闭？').then(() => {
          this.doClose()
        }).catch(() => {})
      }
    },
    cancel() {
      this.handleClose()
    },
    submit() {
      this.$refs.addOrEditForm.validate((valid) => {
        if (valid) {
          this.submitLoading = true
          if (this.formData.id == null || this.formData.id === '') {
            // add
            api.addCategory(this.formData).then(res => {
              MusesMessage.success(res.message)
              this.doClose(true)
            }).catch(() => {}).finally(() => {
              this.submitLoading = false
            })
          } else {
            // edit
            api.editCategory(this.formData).then(res => {
              MusesMessage.success(res.message)
              this.doClose(true)
            }).catch(() => {}).finally(() => {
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
