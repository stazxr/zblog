import MusesForm from './components/form'
import MusesDialog from './components/dialog'
import MusesTableToolbar from './components/table-toolbar'
import { defineAsyncComponent } from 'vue'
import { MusesMessage } from './message'
import MusesSearchForm from './components/search-form'
import MusesSearchFormItem from './components/search-form-item'
import MusesPagination from './components/pagination'
import MusesEmpty from './components/empty'
import { MusesMarkdownEditor, MusesMarkdownPreview } from './components/markdown-editor'

export { MusesMessage }

const components = {
  MusesForm,
  MusesDialog,
  MusesTableToolbar,
  MusesSearchForm,
  MusesPagination,
  MusesEmpty,
  MusesMarkdownEditor,
  MusesMarkdownPreview,
  MusesList: defineAsyncComponent(() => import('./components/list')),
  MusesImageUpload: defineAsyncComponent(() => import('./components/image-upload')),
  MusesImageCropUpload: defineAsyncComponent(() => import('./components/image-crop-upload'))
}

export default {
  ...components,
  MusesSearchFormItem,
  install(app) {
    app.use(MusesSearchFormItem)
    for (const [name, component] of Object.entries(components)) {
      app.component(name, component)
    }
    app.config.globalProperties.$musesMessage = MusesMessage
  }
}
