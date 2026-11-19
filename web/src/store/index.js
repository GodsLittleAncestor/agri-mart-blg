import { get } from '../api'

function safeParseUser() {
  try {
    const raw = localStorage.getItem('user')
    if (!raw || raw === 'undefined') {
      localStorage.removeItem('user')
      return null
    }
    return JSON.parse(raw)
  } catch (e) {
    localStorage.removeItem('user')
    return null
  }
}

export default {
  state: () => ({
    token: localStorage.getItem('token') || '',
    user: safeParseUser(),
    cartCount: 0
  }),
  getters: {
    isLogin: (state) => !!state.token,
    isFarmer: (state) => !!state.user?.farmer,
    isAdmin: (state) => state.user?.role === 'admin'
  },
  mutations: {
    setToken(state, token) {
      state.token = token || ''
      if (token) {
        localStorage.setItem('token', token)
      } else {
        localStorage.removeItem('token')
      }
    },
    setUser(state, user) {
      state.user = user
      if (user) {
        localStorage.setItem('user', JSON.stringify(user))
      } else {
        localStorage.removeItem('user')
      }
    },
    setCartCount(state, n) {
      state.cartCount = Number(n) || 0
    }
  },
  actions: {
    async refreshCart({ state, commit }) {
      if (!state.token) {
        commit('setCartCount', 0)
        return
      }
      try {
        const res = await get('/api/cart/list')
        const items = res.data || []
        commit('setCartCount', items.reduce((s, r) => s + Number(r.count || 1), 0))
      } catch (e) {
        /* 未登录或接口异常时忽略 */
      }
    },
    logout({ commit }) {
      commit('setToken', '')
      commit('setUser', null)
      commit('setCartCount', 0)
    }
  }
}
