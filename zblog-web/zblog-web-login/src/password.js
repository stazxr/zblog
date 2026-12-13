export function validatePassword({ username, oldPass, newPass, confirmPass }) {
  if (!username.trim() || !oldPass.trim()) return '请填写账号和原密码'
  if (oldPass === newPass) return '新密码不能与原密码相同'
  return validateNewPassword(username, newPass, confirmPass)
}

export function validateNewPassword(username, newPass, confirmPass) {
  if (newPass !== confirmPass) return '两次输入的新密码不一致'
  if (username && newPass.toLowerCase().includes(username.toLowerCase())) return '新密码不能包含账号'
  const classes = [/[a-z]/, /[A-Z]/, /[0-9]/, /[^a-zA-Z0-9]/]
  if (newPass.length < 6 || newPass.length > 20 || classes.filter(re => re.test(newPass)).length < 2) {
    return '请输入 6～20 位密码，至少包含两类字符'
  }
  return ''
}
