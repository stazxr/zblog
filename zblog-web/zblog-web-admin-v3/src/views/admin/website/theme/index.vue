<template>
  <div class="app-container site-list">
    <div class="head-container">
      <div class="search-opts">
        <muses-search-form
          ref="searchForm"
          :model="filters"
          label-position="right"
          label-width="0"
          :offset="0"
          :item-width="140"
        >
          <muses-search-form-item label="" prop="search-themeName">
            <el-input
              id="search-themeName"
              v-model="filters.themeName"
              clearable
              placeholder="主题名称"
              @keyup.enter="search"
            />
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-ownerName">
            <el-input
              id="search-ownerName"
              v-model="filters.ownerName"
              clearable
              placeholder="作者（用户名）"
              @keyup.enter="search"
            />
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-themeType">
            <el-select
              id="search-themeType"
              v-model="filters.themeType"
              placeholder="主题类型"
              clearable
              @change="search"
            >
              <el-option v-for="item in themeTypeList" :key="item.value" :label="item.name" :value="item.value" />
            </el-select>
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-ownerType">
            <el-select
              id="search-ownerType"
              v-model="filters.ownerType"
              placeholder="归属类型"
              clearable
              @change="search"
            >
              <el-option v-for="item in themeOwnerTypeList" :key="item.value" :label="item.name" :value="item.value" />
            </el-select>
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-isDefault">
            <el-select
              id="search-isDefault"
              v-model="filters.isDefault"
              placeholder="系统主题状态"
              clearable
              @change="search"
            >
              <el-option
                v-for="item in themeSystemStatusList"
                :key="item.value"
                :label="item.name"
                :value="item.value"
              />
            </el-select>
          </muses-search-form-item>
          <muses-search-form-item label="" prop="search-isActive">
            <el-select
              id="search-isActive"
              v-model="filters.isActive"
              placeholder="用户主题状态"
              clearable
              @change="search"
            >
              <el-option v-for="item in themeUserStatusList" :key="item.value" :label="item.name" :value="item.value" />
            </el-select>
          </muses-search-form-item>
          <muses-search-form-item btn btn-open-name="" btn-close-name="">
            <el-button @click="search()" type="primary">查询</el-button>
            <el-button @click="resetSearch()">重置</el-button>
          </muses-search-form-item>
        </muses-search-form>
      </div>
      <div class="crud-opts">
        <span class="crud-opts-left">
          <el-button v-perm="'THEMA001'" @click="addPage" type="primary" :icon="btnPlus">新增</el-button>
          <el-button v-perm="'THEMQ002'" :disabled="!row" @click="showDetail" :icon="btnView">详情</el-button>
          <el-button v-perm="'THEMU001'" :disabled="!row" @click="editPage" plain :icon="btnEdit"
            >编辑</el-button
          >
          <el-button v-perm="'THEMQ003'" :disabled="!row" @click="handleEditCommand('editPageConfig')">页面配置</el-button>
          <el-button @click="cardView = !cardView; row = null">{{ cardView ? '表格视图' : '卡片视图' }}</el-button>
          <el-dropdown trigger="click" :disabled="!row" @command="handleEditCommand">
            <el-button type="info" :disabled="!row">更多 ▾</el-button>
            <template #dropdown
              ><el-dropdown-menu>
                <el-dropdown-item v-if="canActiveTheme" command="activeTheme">激活主题</el-dropdown-item>
                <el-dropdown-item v-if="canInactiveTheme" command="inactiveTheme">取消激活</el-dropdown-item>
                <el-dropdown-item v-if="canUpgradeTheme" command="upgradeTheme">转为系统主题</el-dropdown-item>
                <el-dropdown-item v-if="canSetDefault" command="defaultTheme">设为默认</el-dropdown-item>
                <el-dropdown-item v-if="canCancelDefault" command="cancelDefaultTheme">取消默认</el-dropdown-item>
                <el-dropdown-item v-perm="'THEMQ003'" divided command="showPageConfig"
                  >页面预览</el-dropdown-item
                >
                <el-dropdown-item v-perm="'THEMD001'" divided command="delete">删除</el-dropdown-item>
              </el-dropdown-menu></template
            >
          </el-dropdown>
          <muses-table-toolbar :tools="tools" @refresh="listTableData" />
        </span>
      </div>
    </div>
    <div class="components-container">
      <div v-if="cardView" v-loading="tableLoading" class="theme-grid">
        <muses-empty v-if="!tableData.length" />
        <button v-for="item in tableData" :key="item.id" class="theme-card" type="button"
          :aria-pressed="row?.id === item.id" @click="handleCurrentChange(item)">
          <el-image v-if="item.previewCover" :src="item.previewCover" fit="cover" />
          <span v-else class="cover-placeholder" :style="{ backgroundColor: item.themeColor }">暂无预览图</span>
          <strong><i :style="{ backgroundColor: item.themeColor || 'var(--el-color-primary)' }" />{{ item.themeName }}</strong>
          <span>{{ item.themeType === 'MOBILE' ? '移动端' : '电脑端' }} · {{ item.ownerType === 'SYSTEM' ? '系统主题' : '用户主题 · ' + (item.ownerName || '未知') }}</span>
          <b v-if="item.ownerType === 'SYSTEM' ? item.isDefault : item.isActive">{{ item.ownerType === 'SYSTEM' ? '系统默认' : '已激活' }}</b>
        </button>
      </div>
      <el-table
        v-else        :size="tools.size || undefined"
        ref="themeTable"
        v-loading="tableLoading"
        :data="tableData"
        highlight-current-row
        row-key="id"
        @current-change="handleCurrentChange"
      >
        <el-table-column v-if="tools.show('预览图')" label="预览图" align="center" width="220">
          <template v-slot="scope">
            <el-image
              :class="['theme-cover', scope.row.themeType === 'MOBILE' ? 'mobile-cover' : 'pc-cover']"
              :src="scope.row['previewCover']"
              preview-teleported
              :preview-src-list="getPreviewList(scope.row)"
              fit="contain"
            >
              <template #error
                ><div class="image-slot">
                  <span v-if="scope.row.previewCover === null">未配置</span>
                  <span v-else>加载失败</span>
                </div></template
              >
            </el-image>
          </template>
        </el-table-column>
        <el-table-column
          v-if="tools.show('主题名称')"
          :show-overflow-tooltip="true"
          prop="themeName"
          label="主题名称"
          align="center"
        />
        <el-table-column v-if="tools.show('主题类型')" label="主题类型" align="center" width="100px">
          <template v-slot="scope">
            <el-tag v-if="scope.row.themeType === 'MOBILE'" type="primary">移动端</el-tag>
            <el-tag v-else-if="scope.row.themeType === 'PC'" type="primary">电脑端</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column v-if="tools.show('主题归属')" label="主题归属" align="center" width="100px">
          <template v-slot="scope">
            <el-tag v-if="scope.row.ownerType === 'SYSTEM'" type="primary">系统主题</el-tag>
            <el-tag v-else-if="scope.row.ownerType === 'USER'" type="primary">用户主题</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column
          v-if="tools.show('所属用户')"
          :show-overflow-tooltip="true"
          prop="ownerName"
          label="所属用户"
          align="center"
          width="120px"
        />
        <el-table-column
          v-if="tools.show('状态')"
          :show-overflow-tooltip="true"
          label="状态"
          align="center"
          width="100px"
        >
          <template v-slot="scope">
            <span v-if="scope.row.ownerType === 'SYSTEM'">
              <el-tag v-if="scope.row.isDefault === true" type="success">默认主题</el-tag>
              <el-tag v-else type="info">普通主题</el-tag>
            </span>
            <span v-else-if="scope.row.ownerType === 'USER'">
              <el-tag v-if="scope.row.isActive === true" type="success">已激活</el-tag>
              <el-tag v-else type="info">未激活</el-tag>
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column
          v-if="tools.show('主题描述')"
          :show-overflow-tooltip="true"
          prop="description"
          label="主题描述"
          align="center"
          width="160px"
        />
        <template #empty
          ><div>
            <muses-empty :image="nodataImg" description=" " /></div
        ></template>
      </el-table>
      <div class="pagination-container">
        <muses-pagination
          :total="total"
          v-model:current-page="page"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 30, 50]"
          layout="total, prev, pager, next, sizes"
          @size-change="handleSizeChange"
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <!-- 详情 -->
    <detail-dialog ref="detailDialogRef" :dialog-visible="detailDialogVisible" @showDetailDone="showDetailDone" />
    <!-- 新增 / 编辑 -->
    <add-or-edit-dialog
      ref="addOrEditDialogRef"
      :dialog-title="addOrEditDialogTitle"
      :dialog-visible="addOrEditDialogVisible"
      @addOrEditDone="addOrEditDone"
    />
  </div>
</template>

<script>
import { Plus as btnPlus, View as btnView, Edit as btnEdit } from '@element-plus/icons-vue'
import dictApi from '@/api/dict'
import themeApi from '@/api/theme'
import nodataImg from '@/assets/images/nodata.png'
import detailDialog from '@/views/admin/website/theme/template/detailDialog.vue'
import addOrEditDialog from '@/views/admin/website/theme/template/addOrEditDialog.vue'
import { useSession } from '@/stores/session'
export default {
  setup() {
    return {
      btnPlus,
      btnView,
      btnEdit,
      tools: useTableTools('website-theme', [
        '预览图',
        '主题名称',
        '主题类型',
        '主题归属',
        '所属用户',
        '状态',
        '主题描述'
      ])
    }
  },
  directives: { loading: ElLoading.directive },

  name: 'Theme',
  components: {
    ElInput,
    ElSelect,
    ElOption,
    ElButton,
    ElDropdown,
    ElDropdownMenu,
    ElDropdownItem,
    ElTable,
    ElTableColumn,
    ElImage,
    ElTag,
    detailDialog,
    addOrEditDialog
  },
  data() {
    return {
      filters: {
        themeName: null,
        themeType: null,
        ownerType: null,
        ownerName: null,
        isDefault: null,
        isActive: null
      },
      themeTypeList: [],
      themeOwnerTypeList: [],
      themeSystemStatusList: [],
      themeUserStatusList: [],
      cardView: true,
      tableData: [],
      tableLoading: false,
      nodataImg: nodataImg,
      row: null,
      total: 0,
      page: 1,
      pageSize: 10,
      detailDialogVisible: false,
      addOrEditDialogTitle: null,
      addOrEditDialogVisible: false
    }
  },
  computed: {
    user() {
      return useSession().user
    },
    canActiveTheme() {
      return (
        this.$perm('THEMU002') &&
        this.row &&
        this.row.ownerType === 'USER' &&
        String(this.row.ownerId) === String(this.user.id) &&
        !this.row.isActive
      )
    },
    canInactiveTheme() {
      return (
        this.$perm('THEMU002') &&
        this.row &&
        this.row.ownerType === 'USER' &&
        String(this.row.ownerId) === String(this.user.id) &&
        this.row.isActive
      )
    },
    canUpgradeTheme() {
      return this.$perm('THEMU004') && this.row && this.row.ownerType === 'USER'
    },
    canSetDefault() {
      return this.$perm('THEMU003') && this.row && this.row.ownerType === 'SYSTEM' && !this.row.isDefault
    },
    canCancelDefault() {
      return this.$perm('THEMU003') && this.row && this.row.ownerType === 'SYSTEM' && this.row.isDefault
    }
  },
  mounted() {
    this.loadThemeTypeList()
    this.loadThemeOwnerTypeList()
    this.loadThemeSystemStatusList()
    this.loadThemeUserStatusList()
    this.listTableData()
  },
  methods: {
    handleCurrentChange(row) {
      this.row = row
    },
    loadThemeTypeList() {
      dictApi
        .queryConfListByDictKey({ dictKey: 'THEME_TYPE_CONFIG' })
        .then((res) => {
          const { data } = res
          this.themeTypeList = data
        })
        .catch(() => {
          this.themeTypeList = []
        })
    },
    loadThemeOwnerTypeList() {
      dictApi
        .queryConfListByDictKey({ dictKey: 'THEME_OWNER_TYPE_CONFIG' })
        .then((res) => {
          const { data } = res
          this.themeOwnerTypeList = data
        })
        .catch(() => {
          this.themeOwnerTypeList = []
        })
    },
    loadThemeSystemStatusList() {
      dictApi
        .queryConfListByDictKey({ dictKey: 'THEME_SYSTEM_STATUS_CONFIG' })
        .then((res) => {
          const { data } = res
          this.themeSystemStatusList = data
        })
        .catch(() => {
          this.themeSystemStatusList = []
        })
    },
    loadThemeUserStatusList() {
      dictApi
        .queryConfListByDictKey({ dictKey: 'THEME_USER_STATUS_CONFIG' })
        .then((res) => {
          const { data } = res
          this.themeUserStatusList = data
        })
        .catch(() => {
          this.themeUserStatusList = []
        })
    },
    handleEditCommand(command) {
      switch (command) {
        case 'activeTheme':
          this.activeTheme()
          break
        case 'inactiveTheme':
          this.inactiveTheme()
          break
        case 'upgradeTheme':
          this.upgradeTheme()
          break
        case 'defaultTheme':
          this.setDefault()
          break
        case 'cancelDefaultTheme':
          this.cancelDefault()
          break
        case 'showPageConfig':
          this.showPageConfig()
          break
        case 'editPageConfig':
          this.editPageConfig()
          break
        case 'delete':
          this.deletePage()
          break
      }
    },
    // 查询
    search() {
      this.page = 1
      this.listTableData()
    },
    resetSearch() {
      Object.keys(this.filters).forEach((key) => {
        this.filters[key] = null
      })
      this.page = 1
      this.listTableData()
    },
    handleSizeChange(size) {
      this.page = 1
      this.pageSize = size
      this.listTableData()
    },
    handlePageChange(page) {
      this.page = page
      this.listTableData()
    },
    listTableData() {
      const param = {
        ...this.filters,
        page: this.page,
        pageSize: this.pageSize
      }
      this.tableLoading = true
      themeApi
        .pageThemeList(param)
        .then((res) => {
          const { data } = res
          this.total = data.total
          this.tableData = data.records
        })
        .catch(() => {
          this.total = 0
          this.tableData = []
        })
        .finally(() => {
          this.tableLoading = false
          this.row = null
          this.$refs.themeTable?.setCurrentRow()
        })
    },
    getPreviewList(row) {
      if (row['previewCover'] && row['previewCover'] !== '') {
        return [row['previewCover']]
      } else {
        return []
      }
    },
    // 详情
    showDetail() {
      if (this.row === null) {
        MusesMessage.error('请选择要查看的页面')
        return
      }
      this.detailDialogVisible = true
      this.$refs.detailDialogRef.initData(this.row.id)
    },
    showDetailDone() {
      this.detailDialogVisible = false
    },
    // 新增与编辑
    addPage() {
      this.addOrEditDialogVisible = true
      this.addOrEditDialogTitle = '新增主题'
      this.$refs.addOrEditDialogRef.initData()
    },
    editPage() {
      if (this.row === null) {
        MusesMessage.error('请选择要编辑的主题')
        return
      }
      this.addOrEditDialogVisible = true
      this.addOrEditDialogTitle = '编辑主题'
      this.$refs.addOrEditDialogRef.initData(this.row.id)
    },
    addOrEditDone(result = false) {
      this.addOrEditDialogTitle = null
      this.addOrEditDialogVisible = false
      if (result) {
        this.listTableData()
      }
    },
    // 设置用户主题状态
    activeTheme() {
      this.doSetActiveTheme(true)
    },
    inactiveTheme() {
      this.doSetActiveTheme(false)
    },
    doSetActiveTheme(isActive) {
      if (this.row === null) {
        MusesMessage.error('请选择要操作的主题')
        return
      }
      if (this.row.ownerType !== 'USER') {
        MusesMessage.error('只允许操作用户主题')
        return
      }
      if (this.row.ownerId !== this.user.id) {
        MusesMessage.error('只允许操作自己创建的主题')
        return
      }
      const action = isActive ? '启用' : '停用'
      const content = isActive ? `启用后将切换为当前主题，是否继续？` : `停用后该主题将无法继续使用，是否继续？`
      MusesMessage.confirm(`${content}`, `${action}主题`, {
        confirmButtonText: action,
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          const param = { themeId: this.row.id, version: this.row.version, status: isActive }
          return themeApi.editUserThemeStatus(param).then((res) => {
            MusesMessage.success(res.message)
            this.listTableData()
          })
        })
        .catch(() => {})
    },
    // 升级用户主题为系统主题
    upgradeTheme() {
      if (this.row === null) {
        MusesMessage.error('请选择要操作的主题')
        return
      }
      if (this.row.ownerType !== 'USER') {
        MusesMessage.error('只允许操作用户主题')
        return
      }
      MusesMessage.confirm('此操作将升级用户主题为系统主题, 是否继续?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          return themeApi.upgradeTheme({ themeId: this.row.id }).then((res) => {
            MusesMessage.success(res.message)
            this.listTableData()
          })
        })
        .catch(() => {})
    },
    // 设置系统主题状态
    setDefault() {
      this.doSetDefaultTheme(true)
    },
    cancelDefault() {
      this.doSetDefaultTheme(false)
    },
    doSetDefaultTheme(isDefault) {
      if (this.row === null) {
        MusesMessage.error('请选择要操作的主题')
        return
      }
      if (this.row.ownerType !== 'SYSTEM') {
        MusesMessage.error('只允许操作系统主题')
        return
      }
      const content = isDefault ? `是否确认将主题设置为默认主题？` : `是否确认将主题设置为普通主题？`
      MusesMessage.confirm(`${content}`, {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          const param = { themeId: this.row.id, version: this.row.version, status: isDefault }
          return themeApi.editSystemThemeStatus(param).then((res) => {
            MusesMessage.success(res.message)
            this.listTableData()
          })
        })
        .catch(() => {})
    },
    // 查看页面配置
    showPageConfig() {
      this.$router.push({
        path: `/website/theme/config/${this.row.id}`,
        query: {
          mode: 'view'
        }
      })
    },
    // 编辑页面配置
    editPageConfig() {
      this.$router.push({
        path: `/website/theme/config/${this.row.id}`,
        query: {
          mode: 'edit'
        }
      })
    },
    // 删除
    deletePage() {
      if (this.row === null) {
        MusesMessage.error('请选择要删除的主题')
        return
      }
      MusesMessage.confirmDelete('此操作将永久删除主题【' + this.row.themeName + '】, 是否继续?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
        .then(() => {
          return themeApi.deleteTheme({ themeId: this.row.id }).then((res) => {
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
.theme-grid { display: grid; grid-template-columns: repeat(auto-fill,minmax(min(260px,100%),1fr)); gap: 16px; padding: 3px; }
.theme-card { position: relative; display: grid; text-align: left; gap: 8px; border-radius: 12px; overflow: hidden; background: var(--el-bg-color); color: var(--el-text-color-regular); border: 1px solid var(--el-border-color); cursor: pointer; padding: 0 0 16px; }
.theme-card:hover, .theme-card[aria-pressed=true] { border-color: var(--el-color-primary); box-shadow: 0 0 0 2px var(--el-color-primary-light-8); }
.theme-card .el-image, .cover-placeholder { width: 100%; height: 160px; background: var(--el-fill-color); display: grid; place-items: center; }
.theme-card strong, .theme-card > span:last-of-type:not(.cover-placeholder) { padding: 0 16px; overflow-wrap: anywhere; }
.theme-card strong { margin-top: 6px; font-size: 16px; color: var(--el-text-color-primary); }
.theme-card i { display: inline-block; width: 10px; height: 10px; margin-right: 8px; border-radius: 50%; }
.theme-card b { position: absolute; top: 12px; left: 12px; padding: 4px 10px; color: white; background: #163c49db; border-radius: 16px; font-size: 12px; }

.theme-cover {
  border-radius: 4px;
}
/* PC主题 */
.pc-cover {
  width: 180px;
  height: 90px;
}
/* 移动端主题 */
.mobile-cover {
  width: 100px;
  height: 160px;
}
/* 图片适配 */
:deep(img) {
  object-fit: contain;
}
:deep(.image-slot),
.demo-image__placeholder .image-slot {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: var(--el-fill-color-light);
  color: #909399;
  font-size: 14px;
}
</style>
