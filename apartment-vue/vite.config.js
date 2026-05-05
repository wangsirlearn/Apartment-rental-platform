import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [
    vue()
    //图片压缩
  //   ,  viteImagemin({
  //   gifsicle: { optimizationLevel: 7 },
  //   optipng: { optimizationLevel: 7 },
  //   pngquant: { quality: [0.8, 0.9] },
  //   svgo: { removeViewBox: false }
  // })
  ],
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})

/**
 *  这是自动导入，
    因为
    1，import * as 引用了模块的整个命名空间对象
    这一行就等同于你告诉打包工具：“我需要这个包里所有导出的东西。”
    即使你没有显式地写 Edit、Share，但实际上通过 Object.entries(...) 你遍历并使用了每一个导出的组件。
    对打包工具而言，Edit 被 Object.entries 访问了，Share 也被访问了……所有图标都已经“被引用”了，没有哪个是无用的，所以一个都摇不掉。

    2，for 循环和 app.component 是“副作用”
    打包工具无法预测运行时的 key 是哪些，它只看到你遍历了整个对象，然后调用了 app.component。
    这种动态注册方式被视作使用了所有组件，Tree Shaking 只能保守处理，保留全部。
    所以全量全局注册会让 Tree Shaking 失效

 *   plugins: [
    vue(),
    // 自动导入组件（包括图标）
    Components({
      resolvers: [
        // 处理图标组件，例如 i-ep-edit
        IconsResolver({
          prefix: 'i'  // 默认前缀可自定义
        })
      ]
    }),
    // 自动导入 API（不需要）
    AutoImport({
      imports: ['vue', 'vue-router'] // 按需配置
    }),
    // 图标插件
    Icons({
      autoInstall: true,
      compiler: 'vue3',
    })
  ]
 */