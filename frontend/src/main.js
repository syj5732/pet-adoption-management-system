// src/main.js
import { createApp } from 'vue'
import App from './App.vue'
import router from './router' // 🌟 引入我们刚建好的路由

// 1. 引入 Element Plus 组件库和它的全局样式
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'

// 2. 引入 Element Plus 的精美小图标
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

const app = createApp(App)

// 3. 注册所有的图标组件
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

// 4. 使用组件库、路由插件并挂载项目
app.use(ElementPlus)
app.use(router) // 🌟 挂载路由组件（组长红字指引处！）
app.mount('#app')
