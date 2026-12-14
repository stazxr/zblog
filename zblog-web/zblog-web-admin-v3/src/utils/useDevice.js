import { ref, onBeforeUnmount } from 'vue'

export function useDevice() {
  const viewport = matchMedia('(max-width:760px)')
  const device = ref()
  function update() {
    device.value = viewport.matches ? 'mobile' : 'desktop'
  }
  update()
  viewport.addEventListener('change', update)
  onBeforeUnmount(() => viewport.removeEventListener('change', update))
  return device
}
