/**
 * v-throttle 指令：节流，绑定元素的事件在 delay 时间窗口内最多执行一次
 * 参考 mk-srs-ts/src/directives/throttle.ts 的思路（改为 JS 版，适配本项目）
 * 用法：<el-button v-throttle="submit">提交</el-button>
 *      <el-button v-throttle:[1000]="submit">1 秒内只触发一次</el-button>
 */
export const throttle = {
  mounted(el, binding) {
    const delay = Number(binding.arg) || 500
    let last = 0
    el.__throttleHandler__ = (...args) => {
      const now = Date.now()
      if (now - last >= delay) {
        last = now
        binding.value(...args)
      }
    }
    el.addEventListener('click', el.__throttleHandler__)
  },
  unmounted(el) {
    if (el.__throttleHandler__) {
      el.removeEventListener('click', el.__throttleHandler__)
      delete el.__throttleHandler__
    }
  }
}

export default throttle
