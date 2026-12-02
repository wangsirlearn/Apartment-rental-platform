import { createApp } from 'vue'
import { createPinia } from 'pinia'
import router from './router'
import App from './App.vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
// 自定义指令（v-debounce / v-throttle），参考 mk-srs-ts/src/directives 的组织方式
import directives from './directives'

const app = createApp(App)

const pinia = createPinia()

// 全局注册 Element Plus 图标组件 ，不支持 Tree Shaking
/**
  import * as 引用了模块的整个命名空间对象
  这一行就等同于你告诉打包工具：“我需要这个包里所有导出的东西。”
  即使你没有显式地写 Edit、Share，但实际上通过 Object.entries(...) 你遍历并使用了每一个导出的组件。
  对打包工具而言，Edit 被 Object.entries 访问了，Share 也被访问了……所有图标都已经“被引用”了，没有哪个是无用的，所以一个都摇不掉。

  for 循环和 app.component 是“副作用”
  打包工具无法预测运行时的 key 是哪些，它只看到你遍历了整个对象，然后调用了 app.component。
  这种动态注册方式被视作使用了所有组件，Tree Shaking 只能保守处理，保留全部。
 */
//Tree Shaking 只能去掉没被引用的代码，而你那段 for 循环已经引用了全部图标，所以摇树优化完全无效
for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.use(pinia)
app.use(router)
app.use(ElementPlus)
app.use(directives)

app.mount('#app')