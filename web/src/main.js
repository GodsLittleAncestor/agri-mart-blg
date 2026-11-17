import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import zhCn from 'element-plus/es/locale/lang/zh-cn'
import 'element-plus/dist/index.css'
import { createStore } from 'vuex'
import App from './App.vue'
import router from './router'
import storeConfig from './store'
import './styles/global.css'

const app = createApp(App)
app.use(ElementPlus, { locale: zhCn })
app.use(router)
app.use(createStore(storeConfig))
app.mount('#app')
