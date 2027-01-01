import 'vue'

// 与 plugins/muses/index.js 的全局注册保持一致，直接引用组件源码以支持编辑器跳转。
declare module 'vue' {
  export interface GlobalComponents {
    MusesForm: typeof import('../plugins/muses/components/form/MusesForm.vue')['default']
    MusesDialog: typeof import('../plugins/muses/components/dialog/MusesDialog.vue')['default']
    MusesTableToolbar: typeof import('../plugins/muses/components/table-toolbar/MusesTableToolbar.vue')['default']
    MusesSearchForm: typeof import('../plugins/muses/components/search-form/MusesSearchForm.vue')['default']
    MusesSearchFormItem: typeof import('../plugins/muses/components/search-form-item/MusesSearchFormItem.vue')['default']
    MusesPagination: typeof import('../plugins/muses/components/pagination/MusesPagination.vue')['default']
    MusesEmpty: typeof import('../plugins/muses/components/empty/MusesEmpty.vue')['default']
    MusesMarkdownEditor: typeof import('../plugins/muses/components/markdown-editor/MusesMarkdownEditor.vue')['default']
    MusesMarkdownPreview: typeof import('../plugins/muses/components/markdown-editor/MusesMarkdownPreview.vue')['default']
    MusesList: typeof import('../plugins/muses/components/list/MusesList.vue')['default']
    MusesImageUpload: typeof import('../plugins/muses/components/image-upload/MusesImageUpload.vue')['default']
    MusesImageCropUpload: typeof import('../plugins/muses/components/image-crop-upload/MusesImageCropUpload.vue')['default']
  }
}

export {}
