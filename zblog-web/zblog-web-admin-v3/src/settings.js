export default {
  icp: '陕ICP备2026001026号-1',
  portalUrl: import.meta.env.VITE_PORTAL_URL || (import.meta.env.DEV ? 'http://localhost:31943/' : '/'),
  timeout: 120000,
  title: '一隅藏记',
  loginUrl: import.meta.env.VITE_LOGIN_URL || (import.meta.env.DEV ? 'http://localhost:31945/' : '/login/')
}
