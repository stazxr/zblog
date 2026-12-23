import { defineStore } from 'pinia'

export const useSession = defineStore('session', {
  state: () => ({
    user: null,
    menus: [],
    perms: [],
    error: ''
  })
})
