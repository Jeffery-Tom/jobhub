/**
 * 登录态集中管理。
 * 关键点：state 用 reactive 包一层，App.vue 里 computed 依赖它才能真正刷新。
 * 直接 computed(() => localStorage.getItem(...)) 是不可响应的——computed 只会算一次然后缓存。
 */
import { reactive } from 'vue'

const storedToken = localStorage.getItem('token')
const storedRole = localStorage.getItem('role')
// 旧版登录页只存了 token + username，没有 role，属于无效登录态，直接清掉
const valid = !!storedToken && !!storedRole
if (storedToken && !storedRole) {
  localStorage.removeItem('token')
  localStorage.removeItem('username')
}

export const auth = reactive({
  token: valid ? storedToken : '',
  userId: valid ? Number(localStorage.getItem('userId') || 0) : 0,
  username: valid ? localStorage.getItem('username') || '' : '',
  role: valid ? storedRole : '',
  avatar: ''
})

export const getToken = () => auth.token
export const getRole = () => auth.role
export const getUsername = () => auth.username
export const getUserId = () => auth.userId
export const isLoggedIn = () => !!auth.token

export function setAuth({ token, userId, username, role }) {
  auth.token = token
  auth.userId = Number(userId)
  auth.username = username
  auth.role = role
  localStorage.setItem('token', token)
  localStorage.setItem('userId', userId)
  localStorage.setItem('username', username)
  localStorage.setItem('role', role)
}

export function clearAuth() {
  auth.token = ''
  auth.userId = 0
  auth.username = ''
  auth.role = ''
  localStorage.removeItem('token')
  localStorage.removeItem('userId')
  localStorage.removeItem('username')
  localStorage.removeItem('role')
}

/** 各角色登录后的首页 */
export function homeForRole(role) {
  return role === 'HR' ? '/my/positions' : '/jobs'
}
