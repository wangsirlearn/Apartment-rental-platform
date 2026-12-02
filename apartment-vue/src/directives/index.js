/**
 * 自定义指令统一注册入口
 * 参考 mk-srs-ts/src/directives/index.ts 的 setupDirectives 写法
 * 在 main.js 中通过 app.use(directives) 或 setupDirectives(app) 调用
 */
import { debounce } from './debounce'
import { throttle } from './throttle'

export function setupDirectives(app) {
  app.directive('debounce', debounce)
  app.directive('throttle', throttle)
}

export default {
  install: setupDirectives
}
