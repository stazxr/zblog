import 'vue'

declare module 'vue' {
  interface ComponentCustomProperties {
    readonly $config: Readonly<{
      baseUrl: string
      portalUrl: string
      loginUrl: string
      docUrl: string
      druidUrl: string
    }>
  }
}

export {}
