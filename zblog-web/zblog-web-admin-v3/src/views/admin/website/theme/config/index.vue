<template>
  <div class="card-container site-list">
    <el-card class="main-card">
      <div class="card-title">{{ pageTitle }}</div>
      <div v-if="isEdit && hasPerm('THEMA002')" class="card-operation">
        <el-button type="primary" @click="addThemePage()">新建页面</el-button>
      </div>
      <el-row v-loading="tableLoading" class="page-container" :gutter="12">
        <muses-empty v-if="tableData.length === 0" />
        <el-col v-for="item of tableData" :key="item.id" :md="6">
          <div class="page-item">
            <div v-if="isEdit && hasPerm(['THEMU005', 'THEMD002'])" class="page-opreation">
              <el-dropdown @command="handleCommand">
                <MoreFilled style="width:16px;vertical-align:middle" />
                <template #dropdown><el-dropdown-menu>
                  <el-dropdown-item v-if="checkPerm('THEMU005')" :command="'1,' + item.id">编辑</el-dropdown-item>
                  <el-dropdown-item v-if="checkPerm('THEMD002')" :command="'2,' + item.id">删除</el-dropdown-item>
                </el-dropdown-menu></template>
              </el-dropdown>
            </div>
            <el-image
              :class="['page-cover', isMobileTheme ? 'mobile-page-cover' : 'pc-page-cover']"
              :src="item.pageCover"
              fit="contain"
            />
            <div class="page-name">{{ item['pageName'] }}</div>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 新增 / 编辑 -->
    <addOrEditDialog
      ref="addOrEditDialogRef"
      :dialog-visible="addOrEditDialogVisible"
      :dialog-title="addOrEditDialogTitle"
      @addOrEditDone="addOrEditDone"
    />
  </div>
</template>

<script>
import * as website from '@/api/website'
import { MusesMessage } from '@/plugins/muses/message'
import { ElCard, ElButton, ElRow, ElCol, ElDropdown, ElDropdownMenu, ElDropdownItem, ElImage } from 'element-plus'
import { MoreFilled } from '@element-plus/icons-vue'
import { ElLoading } from 'element-plus'
import 'element-plus/es/components/card/style/css'
import 'element-plus/es/components/button/style/css'
import 'element-plus/es/components/row/style/css'
import 'element-plus/es/components/col/style/css'
import 'element-plus/es/components/dropdown/style/css'
import 'element-plus/es/components/dropdown-menu/style/css'
import 'element-plus/es/components/dropdown-item/style/css'
import 'element-plus/es/components/image/style/css'
import 'element-plus/es/components/loading/style/css'
import { usePermission } from '@/utils/usePermission'

import addOrEditDialog from '@/views/admin/website/theme/config/template/addOrEditDialog.vue'
export default {
  setup() {
    const can = usePermission()
    const checkPerm = value => Array.isArray(value) ? value.some(can) : can(value)
    return { checkPerm }
  },
  directives: { loading: ElLoading.directive },

  name: 'SiteThemePages',
  components: {
    ElCard, ElButton, ElRow, ElCol, ElDropdown, ElDropdownMenu, ElDropdownItem, ElImage, MoreFilled,
    addOrEditDialog
  },
  data() {
    return {
      theme: null,
      tableData: [],
      tableLoading: false,
      addOrEditDialogTitle: null,
      addOrEditDialogVisible: false
    }
  },
  computed: {
    themeId() {
      return this.$route.params.themeId
    },
    isMobileTheme() {
      return this.theme && this.theme.themeType === 'MOBILE'
    },
    mode() {
      return this.$route.query.mode || 'edit'
    },
    isView() {
      return this.mode === 'view'
    },
    isEdit() {
      return this.mode === 'edit'
    },
    pageTitle() {
      return this.isView ? '主题页面预览' : '主题页面配置'
    }
  },
  created() {
    this.queryThemeDetail()
    this.listTableData()
  },
  methods: {
    hasPerm(value) {
      return this.checkPerm(value)
    },
    queryThemeDetail() {
      website.queryThemeDetail({ themeId: this.themeId }).then(res => {
        const { data } = res
        this.theme = data
      })
    },
    listTableData() {
      this.tableLoading = true
      website.queryThemePageList({ themeId: this.themeId }).then(({ data }) => {
        this.tableData = data
      }).catch(() => {
        this.tableData = []
      }).finally(() => {
        this.tableLoading = false
      })
    },
    handleCommand(command) {
      const arr = command.split(',')
      switch (arr[0]) {
        case '1':
          this.editThemePage(arr[1])
          break
        case '2':
          this.deleteThemePage(arr[1])
          break
      }
    },
    addThemePage() {
      this.addOrEditDialogVisible = true
      this.addOrEditDialogTitle = '新增主题页面'
      this.$refs.addOrEditDialogRef.initData(this.themeId)
    },
    editThemePage(dataId) {
      this.addOrEditDialogVisible = true
      this.addOrEditDialogTitle = '编辑主题页面'
      this.$refs.addOrEditDialogRef.initData(this.themeId, dataId)
    },
    addOrEditDone(result = false) {
      this.addOrEditDialogVisible = false
      this.addOrEditDialogTitle = null
      if (result) {
        this.listTableData()
      }
    },
    deleteThemePage(dataId) {
      MusesMessage.confirm('确认执行删除操作吗？').then(() => {
        return website.deleteThemePage({ themePageId: dataId }).then(res => {
          MusesMessage.success(res.message)
          this.listTableData()
        })
      }).catch(() => {})
    }
  }
}
</script>

<style scoped>
.page-cover {
  position: relative;
  border-radius: 4px;
  background: #f5f7fa;
}
/* PC页面 */
.pc-page-cover {
  width: 100%;
  height: 170px;
}
/* 移动端页面 */
.mobile-page-cover {
  width: 100%;
  height: 260px;
}
:deep(.el-image__inner) {
  object-fit: contain;
}
.page-name {
  text-align:center;
  margin-top:10px;
  white-space:nowrap;
  overflow:hidden;
  text-overflow:ellipsis;
}
.page-item {
  position: relative;
  cursor: pointer;
  margin-bottom: 1rem;
}
.page-opreation {
  position: absolute;
  z-index: 1000;
  top: 0.5rem;
  right: 0.8rem;
}
</style>
