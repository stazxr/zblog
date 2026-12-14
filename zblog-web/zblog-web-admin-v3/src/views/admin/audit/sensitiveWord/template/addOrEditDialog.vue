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
        <el-form-item label="敏感词" prop="word">
          <el-input v-model="formData.word" :style="isMobile ? '' : 'width: 380px;'" maxlength="100" show-word-limit />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="formData.status" :style="isMobile ? '' : 'width: 380px;'">
            <el-option v-for="item in statusEnabled" :key="item.value" :label="item.name" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="formData.remark" :style="isMobile ? '' : 'width: 380px;'" type="textarea" maxlength="100" show-word-limit />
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
import * as api from '@/api/audit'
import { MusesMessage } from '@/plugins/muses/message'
import { ElDialog, ElForm, ElFormItem, ElInput, ElSelect, ElOption, ElButton } from 'element-plus'
import 'element-plus/es/components/dialog/style/css'
import 'element-plus/es/components/form/style/css'
import 'element-plus/es/components/form-item/style/css'
import 'element-plus/es/components/input/style/css'
import 'element-plus/es/components/select/style/css'
import 'element-plus/es/components/option/style/css'
import 'element-plus/es/components/button/style/css'
import { useDevice } from '@/utils/useDevice'

export default {
  setup() { return { device:useDevice() } },
  components: { ElDialog, ElForm, ElFormItem, ElInput, ElSelect, ElOption, ElButton },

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
        word: [
          { required: true, message: '请输入敏感词', trigger: 'blur' }
        ],
        status: [
          { required: true, message: '请选择敏感词状态', trigger: 'change' }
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
    initData(data) {
      if (data != null) {
        this.$nextTick(() => {
          this.getSensitiveWordDetail(data)
        })
      }
    },
    getSensitiveWordDetail(data) {
      Object.keys(this.formData).forEach(key => {
        this.formData[key] = data[key]
      })
    },
    submit() {
      this.$refs.addOrEditForm.validate((valid) => {
        if (valid) {
          this.submitLoading = true
          if (this.formData.id === null) {
            // add
            api.addSensitiveWord(this.formData).then(res => {
              MusesMessage.success(res.message)
              this.doClose(true)
            }).catch(() => {}).finally(() => {
              this.submitLoading = false
            })
          } else {
            // edit
            api.editSensitiveWord(this.formData).then(res => {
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

<style scoped>

</style>
