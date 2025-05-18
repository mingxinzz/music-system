import { createApp } from 'vue'
import App from './App.vue'
import { createPinia } from 'pinia'
import router from './router'
import 'element-plus/dist/index.css'
import ElementPlus from 'element-plus'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import './assets/global.css'
import setupPermissionDirective from './directives/permission'
import PermissionWrapper from './components/common/PermissionWrapper.vue'

const app = createApp(App)
app.component('PermissionWrapper', PermissionWrapper)
app.use(createPinia())
app.use(router)
app.use(ElementPlus)
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}
setupPermissionDirective(app)
app.mount('#app')