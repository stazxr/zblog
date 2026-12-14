<script setup>
import { MdPreview } from 'md-editor-v3'
import { sanitize } from './markdown'
defineProps({ markdown:String, html:String })
</script>
<template>
  <MdPreview v-if="markdown" :model-value="markdown" :sanitize="sanitize" />
  <div v-else class="md-editor-preview" v-html="sanitize(html || '')" />
</template>
