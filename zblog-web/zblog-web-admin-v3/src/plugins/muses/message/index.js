import { ElMessage, ElMessageBox } from 'element-plus'
import 'element-plus/es/components/message/style/css'
import 'element-plus/es/components/message-box/style/css'
import './message.css'

function notify(type, message) {
  return ElMessage({
    type, message, grouping: true, showClose: true,
    duration: type === 'error' ? 5500 : 3000,
    customClass: 'muses-message'
  })
}

export const MusesMessage = {
  success: message => notify('success', message),
  error: message => notify('error', message),
  warning: message => notify('warning', message),
  info: message => notify('info', message),
  confirm(message, title) {
    return ElMessageBox.confirm(message, title, {
      customClass: 'muses-confirm', confirmButtonText: '确定', cancelButtonText: '取消'
    })
  }
}
