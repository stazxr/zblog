<template>
  <Barrage />
  <div id="letters" class="page-shell" style="scroll-margin-top: 90px"><DiscussionPanel :type="2" object-id="0" /></div>
</template>
<script setup>
import Barrage from './Barrage.vue'
import DiscussionPanel from '@/components/DiscussionPanel.vue'
defineOptions({ name: 'PortalGuestbook' })
</script>
