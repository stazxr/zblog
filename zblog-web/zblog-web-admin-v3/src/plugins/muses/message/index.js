import { ElMessage, ElMessageBox } from 'element-plus'
import './message.css'

function notify(type, message) {
  return ElMessage({
    placement: window.matchMedia('(max-width:760px)').matches ? 'bottom' : 'top',
    type,
    message,
    grouping: true,
    showClose: true,
    duration: type === 'error' ? 5500 : 3000,
    customClass: 'muses-message'
  })
}

export const MusesMessage = {
  success: (message) => notify('success', message),
  error: (message) => notify('error', message),
  warning: (message) => notify('warning', message),
  info: (message) => notify('info', message),
  confirmDelete(message, title) {
    return ElMessageBox.confirm(message, !title || title === '提示' ? '确认删除' : title, {
      customClass: 'muses-confirm muses-delete',
      type: 'warning',
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      confirmButtonType: 'danger',
      closeOnClickModal: false,
      autofocus: false
    })
  },
  confirm(message, title) {
    return ElMessageBox.confirm(message, title, {
      customClass: 'muses-confirm',
      confirmButtonText: '确定',
      cancelButtonText: '取消'
    })
  }
}
