import { defineStore } from 'pinia'
import { getUserInfo } from '../api/user'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    role: localStorage.getItem('role') || '',
    userInfo: null
  }),
  getters: {
    isLoggedIn: state => !!state.token,
    isAdmin: state => state.role === 'ADMIN'
  },
  actions: {
    setToken(token, role) {
      this.token = token
      this.role = role || 'USER'
      localStorage.setItem('token', token)
      localStorage.setItem('role', role || 'USER')
    },
    async fetchUserInfo() {
      try {
        const res = await getUserInfo()
        this.userInfo = res.data
      } catch (e) {
        console.error(e)
      }
    },
    logout() {
      this.token = ''
      this.role = ''
      this.userInfo = null
      localStorage.removeItem('token')
      localStorage.removeItem('role')
    }
  }
})