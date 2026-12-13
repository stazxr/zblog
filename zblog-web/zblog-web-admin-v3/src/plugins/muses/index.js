import { MusesMessage } from './message'
import { defineAsyncComponent } from 'vue'
export { MusesMessage }
import MusesSearchForm from './MusesSearchForm.vue'
import MusesSearchFormItem from './MusesSearchFormItem.vue'
import MusesPagination from './MusesPagination.vue'
import MusesEmpty from './MusesEmpty.vue'

export default {
  MusesSearchForm,
  MusesSearchFormItem,
  MusesPagination,
  MusesEmpty,
  install(app) {
    app.component('MusesImageCropUpload', defineAsyncComponent(() => import('./MusesImageCropUpload.vue')))
    app.component('MusesList', defineAsyncComponent(() => import('./MusesList.vue')))
    app.config.globalProperties.$musesMessage = MusesMessage
    app.component('MusesPagination', MusesPagination)
    app.component('MusesEmpty', MusesEmpty)
    app.component('MusesSearchForm', MusesSearchForm)
    app.component('MusesSearchFormItem', MusesSearchFormItem)
  }
}
