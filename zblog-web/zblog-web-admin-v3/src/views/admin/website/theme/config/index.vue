<template>
  <div class="card-container site-list">
    <el-card class="main-card" shadow="never">
      <header>
        <div class="card-title">{{ theme?.themeName || pageTitle }} · {{ configuredCount }} / {{ pages.length }} 个页面已配图</div>
        <div v-if="isEdit" v-perm="'THEMA002'" class="card-operation">
          <el-button type="primary" @click="addThemePage()">添加封面</el-button>
        </div>
      </header>
      <p class="tip">同一页面可添加多张封面，门户随机展示一张。未配图时依次使用主题默认封面和站点封面。文章自己的封面优先。</p>
      <el-row v-loading="tableLoading" class="page-container" :gutter="12">
        <muses-empty v-if="cards.length === 0" />
        <el-col v-for="item of cards" :key="item.id || item.pageLabel" :sm="12" :md="8" :lg="6">
          <div class="page-item">
            <div v-if="isEdit && item.id" v-perm.any="['THEMU005', 'THEMD002']" class="page-operation">
              <el-dropdown @command="handleCommand">
                <button aria-label="页面操作"><more-filled style="width: 16px" /></button>
                <template #dropdown
                  ><el-dropdown-menu>
                    <el-dropdown-item v-perm="'THEMU005'" :command="'1,' + item.id">编辑</el-dropdown-item>
                    <el-dropdown-item v-perm="'THEMD002'" :command="'2,' + item.id">删除</el-dropdown-item>
                  </el-dropdown-menu></template
                >
              </el-dropdown>
            </div>
            <div class="scene" :class="{ mobile: isMobileTheme }" :style="{ backgroundColor: theme?.themeColor }">
              <el-image
                v-if="item.pageCover || defaultCover"
                :src="item.pageCover || defaultCover"
                fit="cover"
                preview-teleported
                :preview-src-list="[item.pageCover || defaultCover]"
              />
              <span :style="{ backgroundColor: 'rgb(5 20 32 / ' + (theme?.maskOpacity ?? 35) + '%)' }">{{ item.pageName }}</span>
            </div>
            <div class="page-name">
              <strong>{{ item.pageName }}</strong>
              <small>{{ item.pageLabel }} · {{ modeName(item) }}</small>
            </div>
            <footer>
              <span>{{ item.id ? '独立封面' : defaultCover ? '主题默认封面' : '站点默认背景' }}</span>
              <el-button v-if="isEdit" v-perm="'THEMA002'" link type="primary" @click="addThemePage(item.pageId)">
                {{ item.id ? '追加图片' : '上传封面' }}
              </el-button>
            </footer>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 新增 / 编辑 -->
    <add-or-edit-dialog
      ref="addOrEditDialogRef"
      :dialog-visible="addOrEditDialogVisible"
      :dialog-title="addOrEditDialogTitle"
      @addOrEditDone="addOrEditDone"
    />
  </div>
</template>

<script>
import pageApi from '@/api/page'
import themeApi from '@/api/theme'
import themePageApi from '@/api/themePage'
import { MoreFilled } from '@element-plus/icons-vue'
import addOrEditDialog from '@/views/admin/website/theme/config/template/addOrEditDialog.vue'
export default {
  directives: { loading: ElLoading.directive },

  name: 'ThemePageConfig',
  components: {
    ElCard,
    ElButton,
    ElRow,
    ElCol,
    ElDropdown,
    ElDropdownMenu,
    ElDropdownItem,
    ElImage,
    MoreFilled,
    addOrEditDialog
  },
  data() {
    return {
      theme: null,
      pages: [],
      tableData: [],
      tableLoading: false,
      addOrEditDialogTitle: null,
      addOrEditDialogVisible: false
    }
  },
  computed: {
    configuredCount() {
      return new Set(this.tableData.map(row => row.pageId)).size
    },
    defaultCover() {
      return this.tableData.find(row => row.pageLabel === 'default')?.pageCover
    },
    cards() {
      if (!this.pages.length) return this.tableData
      return this.pages.flatMap(page => {
        const covers = this.tableData.filter(row => String(row.pageId) === String(page.id))
        return covers.length ? covers : [{ ...page, id: null, pageId: page.id }]
      })
    },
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
  watch: {
    themeId: {
      immediate: true,
      handler(id) {
        if (!id) return
        this.theme = null
        this.tableData = []
        pageApi.pageList().then(({ data }) => {
          this.pages = data || []
        }).catch(() => { this.pages = [] })
        if (this.$perm('THEMQ002')) {
          themeApi.queryThemeDetail({ themeId: id }).then(({ data }) => {
            if (id === this.themeId) this.theme = data
          }).catch(() => {})
        }
        this.listTableData()
      }
    }
  },
  methods: {
    modeName(item) {
      if (item.displayMode === 'NONE') return '不展示'
      if (item.displayMode === 'FULL') return '全屏'
      const mode = item.displayMode === 'MINI' ? '精简' : '横幅'
      return mode + (item.bannerHeight ? ' ' + item.bannerHeight + 'px' : ' 自动')
    },
    listTableData() {
      const id = this.themeId
      this.tableLoading = true
      themePageApi
        .queryThemePageList({ themeId: this.themeId })
        .then(({ data }) => {
          if (id === this.themeId) this.tableData = data || []
        })
        .catch(() => {
          if (id === this.themeId) this.tableData = []
        })
        .finally(() => {
          if (id === this.themeId) this.tableLoading = false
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
    addThemePage(pageId = null) {
      this.addOrEditDialogVisible = true
      this.addOrEditDialogTitle = '新增主题页面'
      this.$refs.addOrEditDialogRef.initData(this.themeId, null, pageId)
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
      MusesMessage.confirmDelete('确认执行删除操作吗？')
        .then(() => {
          return themePageApi.deleteThemePage({ themePageId: dataId }).then((res) => {
            MusesMessage.success(res.message)
            this.listTableData()
          })
        })
        .catch(() => {})
    }
  }
}
</script>

<style scoped>
.card-container {
  padding: clamp(8px, 1.3vw, 20px);
  background: var(--el-bg-color-page);
}
.main-card {
  border-radius: 10px;
  background: var(--el-bg-color);
}
header {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 18px;
}
.card-title {
  font-size: 16px;
  font-weight: 600;
}
.page-operation button {
  display: grid;
  place-items: center;
  width: 32px;
  height: 32px;
  border: 0;
  border-radius: 8px;
  background: var(--el-bg-color-overlay);
  color: var(--el-text-color-primary);
  cursor: pointer;
  box-shadow: 0 1px 6px #10182030;
}
.page-operation button:hover {
  color: var(--admin-active);
}
.tip { font-size: 13px; margin-bottom: 18px; color: var(--el-text-color-secondary); }
.page-item { position: relative; margin-bottom: 16px; border: 1px solid var(--el-border-color); border-radius: 10px; overflow: hidden; }
.scene { position: relative; height: 150px; background: #43777a; }
.scene.mobile { height: 240px; }
.scene .el-image, .scene span { position: absolute; inset: 0; width: 100%; height: 100%; }
.scene span { display: grid; place-items: center; color: white; font-size: 19px; font-weight: 600; text-shadow: 0 1px 5px #0007; pointer-events: none; }
.page-name, footer { display: flex; gap: 6px; align-items: center; justify-content: space-between; flex-wrap: wrap; padding: 12px; }
.page-name small, footer { color: var(--el-text-color-secondary); font-size: 12px; }
footer { border-top: 1px solid var(--el-border-color-lighter); min-height: 48px; }
.page-operation {
  position: absolute;
  z-index: 1;
  top: 0.5rem;
  right: 0.8rem;
}
</style>
