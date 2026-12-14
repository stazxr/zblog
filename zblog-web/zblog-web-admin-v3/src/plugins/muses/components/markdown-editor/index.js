import { defineAsyncComponent } from 'vue'

export const MusesMarkdownEditor = defineAsyncComponent(() => import('./MusesMarkdownEditor.vue'))
export const MusesMarkdownPreview = defineAsyncComponent(() => import('./MusesMarkdownPreview.vue'))
