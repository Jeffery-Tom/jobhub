/** 登录态读写集中在此，避免各页面零散操作 localStorage */

export const getToken = () => localStorage.getItem('token') || ''
export const getRole = () => localStorage.getItem('role') || ''
export const getUsername = () => localStorage.getItem('username') || ''
export const getUserId = () => Number(localStorage.getItem('userId') || 0)
export const isLoggedIn = () => !!getToken()

export function setAuth({ token, userId, username, role }) {
  localStorage.setItem('token', token)
  localStorage.setItem('userId', userId)
  localStorage.setItem('username', username)
  localStorage.setItem('role', role)
}

export function clearAuth() {
  localStorage.removeItem('token')
  localStorage.removeItem('userId')
  localStorage.removeItem('username')
  localStorage.removeItem('role')
}

/** 各角色登录后的首页 */
export function homeForRole(role) {
  return role === 'HR' ? '/my/positions' : '/jobs'
}
