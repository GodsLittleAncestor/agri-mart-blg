import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    component: () => import('../layout/PcLayout.vue'),
    children: [
      { path: '', redirect: '/home' },
      { path: 'home', name: 'home', component: () => import('../views/Home.vue'), meta: { title: '时令' } },
      { path: 'calendar', name: 'calendar', component: () => import('../views/SeasonCalendar.vue'), meta: { title: '时令商城' } },
      { path: 'shop', name: 'shop', component: () => import('../views/Shop.vue'), meta: { title: '商城' } },
      { path: 'product/:id', name: 'product', component: () => import('../views/ProductDetail.vue') },
      { path: 'trace', name: 'traceQuery', component: () => import('../views/TraceQuery.vue'), meta: { title: '溯源认证' } },
      { path: 'trace/:batchNo', name: 'trace', component: () => import('../views/Trace.vue') },
      { path: 'feed', name: 'feed', component: () => import('../views/Feed.vue'), meta: { title: '内容' } },
      { path: 'feed/:id', name: 'feedDetail', component: () => import('../views/FeedDetail.vue') },
      { path: 'farmer/:name', name: 'farmerHome', component: () => import('../views/FarmerHome.vue') },
      { path: 'mine', name: 'mine', component: () => import('../views/Mine.vue'), meta: { auth: true } },
      { path: 'workbench', name: 'workbench', component: () => import('../views/Workbench.vue'), meta: { auth: true } },
      { path: 'finance', name: 'finance', component: () => import('../views/Finance.vue') },
      { path: 'qualification', name: 'qualification', component: () => import('../views/Qualification.vue'), meta: { title: '农户资质中心', auth: true } },
      { path: 'nutrition', name: 'nutrition', component: () => import('../views/Nutrition.vue'), meta: { title: '小融与专家' } },
      { path: 'market', name: 'market', component: () => import('../views/Market.vue'), meta: { title: '行情' } },
      { path: 'cart', name: 'cart', component: () => import('../views/Cart.vue'), meta: { auth: true } },
      { path: 'checkout', name: 'checkout', component: () => import('../views/Checkout.vue'), meta: { auth: true } },
      { path: 'qa', name: 'qa', component: () => import('../views/Qa.vue'), meta: { title: '问答' } },
      { path: 'order/:id', name: 'orderDetail', component: () => import('../views/OrderDetail.vue'), meta: { auth: true } },
      { path: 'about', name: 'about', component: () => import('../views/About.vue'), meta: { title: '关于' } }
    ]
  },
  { path: '/portal', name: 'portal', component: () => import('../views/Portal.vue'), meta: { title: '首页' } },
  { path: '/login', name: 'login', component: () => import('../views/Login.vue') },
  { path: '/register', name: 'register', component: () => import('../views/Register.vue') },
  { path: '/bank', name: 'bank', component: () => import('../views/bank/Applications.vue'), meta: { title: '银行端', bankAuth: true } },
  {
    path: '/admin',
    component: () => import('../layout/AdminLayout.vue'),
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', component: () => import('../views/admin/Dashboard.vue') },
      { path: 'todo', component: () => import('../views/admin/Todo.vue') },
      { path: 'users', component: () => import('../views/admin/Users.vue') },
      { path: 'products', component: () => import('../views/admin/Products.vue') },
      { path: 'feeds', component: () => import('../views/admin/Feeds.vue') },
      { path: 'orders', component: () => import('../views/admin/Orders.vue') },
      { path: 'slots', component: () => import('../views/admin/Slots.vue') },
      { path: 'traces', component: () => import('../views/admin/Traces.vue') },
      { path: 'questions', component: () => import('../views/admin/Questions.vue') },
      { path: 'loans', component: () => import('../views/admin/Loans.vue') }
    ]
  },
  { path: '/:pathMatch(.*)*', component: () => import('../views/NotFound.vue') }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to, from, next) => {
  document.title = (to.meta.title ? to.meta.title + ' · ' : '') + '融销通 · 助农销售平台'
  if (to.meta.auth && !localStorage.getItem('token')) {
    next({ path: '/login', query: { redirect: to.fullPath } })
    return
  }
  if (to.meta.bankAuth && !localStorage.getItem('bank_token')) {
    next({ path: '/login', query: { role: 'bank' } })
    return
  }
  next()
})

export default router
