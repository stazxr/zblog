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
      width="520px"
    >
      <el-form ref="addOrEditForm" :inline="!isMobile" :model="formData" :rules="formRules" label-width="80px">
        <el-form-item label="页面名称" prop="pageName">
          <el-input v-model="formData.pageName" :style="isMobile ? '' : 'width: 380px;'" maxlength="25" show-word-limit />
        </el-form-item>
        <el-form-item label="页面标识" prop="pageLabel">
          <el-input v-model="formData.pageLabel" :style="isMobile ? '' : 'width: 380px;'" maxlength="25" show-word-limit />
        </el-form-item>
        <el-form-item label="展示模式" prop="displayMode">
          <el-select v-model="formData.displayMode" :style="isMobile ? '' : 'width: 380px;'" placeholder="展示模式">
            <el-option v-for="item in displayModeList" :key="item.value" :label="item.name" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="页面排序" prop="pageSort">
          <el-input-number v-model.number="formData.pageSort" :min="1" :max="99999" :style="isMobile ? '' : 'width: 380px;'" step-strictly controls-position="right" />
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
import * as website from '@/api/website'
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
  setup() {
    const device = useDevice()
    return { device }
  },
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
      submitLoading: false,
      displayModeList: [],
      formData: {
        id: null,
        pageName: null,
        pageLabel: null,
        displayMode: 'BANNER',
        pageSort: 99999
      },
      formRules: {
        pageName: [
          { required: true, message: '请输入页面名称', trigger: 'blur' }
        ],
        pageLabel: [
          { required: true, message: '请输入页面标识', trigger: 'blur' }
        ],
        displayMode: [
          { required: true, message: '请选择页面展示模式', trigger: 'change' }
        ],
        pageSort: [
          { required: true, message: '请选择页面排序', trigger: 'change' }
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
      if (dataId != null && dataId !== '') {
        this.$nextTick(() => {
          this.getPageDetail(dataId)
        })
      }
      this.loadDisplayModeList()
    },
    getPageDetail(dataId) {
      website.queryPageDetail({ pageId: dataId }).then(res => {
        const { data } = res
        Object.keys(this.formData).forEach(key => {
          this.formData[key] = data[key]
        })
      }).catch(() => {
        this.doClose()
      })
    },
    loadDisplayModeList() {
      website.queryConfListByDictKey({ dictKey: 'PAGE_DISPLAY_MODE_CONFIG' }).then(res => {
        const { data } = res
        this.displayModeList = data
      }).catch(() => {
        this.displayModeList = []
      })
    },
    submit() {
      this.$refs.addOrEditForm.validate((valid) => {
        if (valid) {
          this.submitLoading = true
          if (this.formData.id === null) {
            // add
            website.addPage(this.formData).then(res => {
              MusesMessage.success(res.message)
              this.doClose(true)
            }).catch(() => {}).finally(() => {
              this.submitLoading = false
            })
          } else {
            // edit
            website.editPage(this.formData).then(res => {
              MusesMessage.success(res.message)
              this.doClose(true)
            }).catch(() => {}).finally(() => {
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
        MusesMessage.confirm('是否确认关闭弹窗？').then(() => {
          this.doClose()
        }).catch(() => {})
      }
    },
    doClose(result = false) {
      this.formData = {
        id: null,
        pageName: null,
        pageLabel: null,
        displayMode: 'BANNER',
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
