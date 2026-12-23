import 'vue'
declare module 'vue' {
  interface ComponentCustomProperties {
    $perm: typeof import('../utils/usePermission').checkPermission
  }
  interface GlobalDirectives {
    vPerm: import('vue').Directive<HTMLElement, string | string[]>
  }
}
