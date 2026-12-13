import { request } from '@/utils/request'

export const getSession = () => request({ url: 'auth/loginId' })
export const logoutSession = () => request({ method: 'post', url: 'logout' })
