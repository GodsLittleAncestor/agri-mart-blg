export default {
  state: () => ({
    token: localStorage.getItem('token') || '',
    user: JSON.parse(localStorage.getItem('user') || 'null')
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
    }
  },
  actions: {
    logout({ commit }) {
      commit('setToken', '')
      commit('setUser', null)
    }
  }
}
