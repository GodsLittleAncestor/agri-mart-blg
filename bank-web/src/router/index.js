import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  { path: '/', redirect: '/applications' },
  { path: '/login', component: () => import('../views/Login.vue') },
  { path: '/applications', component: () => import('../views/Applications.vue'), meta: { auth: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = '融销通 · 银行端'
  if (to.meta.auth && !localStorage.getItem('bank_token')) {
    next('/login')
    return
  }
  next()
})

export default router
