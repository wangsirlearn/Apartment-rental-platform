import { defineConfig, loadEnv } from 'vite'
import path from 'path'
import { createPlugins } from './build/plugins'

const resolve = (dir) => path.resolve(__dirname, dir)

// 参考 mk-srs-ts/vite.config.ts：改为函数式配置以便读取 .env，
// 插件与压缩逻辑抽到 build/ 目录，主文件只保留结构性配置
export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd())
  const isBuild = mode === 'production'

  // 按需拼装 esbuild drop 规则（由 .env 控制，生产剥离 console/debugger）
  const drop = []
  if (env.VITE_DROP_CONSOLE === 'true') drop.push('console')
  if (env.VITE_DROP_DEBUGGER === 'true') drop.push('debugger')

  return {
    plugins: createPlugins(mode),
    resolve: {
      alias: {
        '@': resolve('src') // 新增 @ 别名，后续可替换 '../../api/xxx' 相对路径
      }
    },
    server: {
      port: Number(env.VITE_APP_PORT) || 3000,
      host: '0.0.0.0',
      proxy: {
        // 代理目标由 .env 的 VITE_PROXY_TARGET 提供，切后端地址不改代码
        '/api': {
          target: env.VITE_PROXY_TARGET || 'http://localhost:8080',
          changeOrigin: true
        }
      }
    },
    // esbuild 层剥离死代码/调试语句，构建更快且无需额外 babel
    esbuild: { drop },
    build: {
      sourcemap: env.VITE_SOURCEMAP === 'true',
      // 生产关闭 sourcemap 时，chunk 体积预警阈值适度放宽
      chunkSizeWarningLimit: 1500,
      minify: isBuild ? 'esbuild' : false
    }
  }
})

/**
 * 历史备注：此前尝试过全量图标 + for 循环 app.component 的自动导入方案，
 * 会让 Tree Shaking 失效（详见 main.js 中同名注释）。
 * 现采用 unplugin-auto-import 只自动导入组合式 API（vue/vue-router/pinia），
 * 组件仍按需引入，兼顾便利与产物体积。
 */
