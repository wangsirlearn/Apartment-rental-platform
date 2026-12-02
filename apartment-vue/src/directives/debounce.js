/**
 * v-debounce 指令：防抖，绑定元素的 click 等事件在停止触发 delay 后才执行回调
 * 参考 mk-srs-ts/src/directives/debounce.ts 的思路（改为 JS 版，适配本项目）
 * 用法：<el-button v-debounce="handleSearch">搜索</el-button>
 *      <el-button v-debounce:[300]="handleSearch">自定义间隔</el-button>
 */
export const debounce = {
  mounted(el, binding) {
    const delay = Number(binding.arg) || 300
    let timer = null
    // 默认防抖 click，可通过 binding.value 传入具体处理函数
    el.__debounceHandler__ = (...args) => {
      if (timer) clearTimeout(timer)
      timer = setTimeout(() => {
        binding.value(...args)
      }, delay)
    }
    el.addEventListener('click', el.__debounceHandler__)
  },
  unmounted(el) {
    if (el.__debounceHandler__) {
      el.removeEventListener('click', el.__debounceHandler__)
      delete el.__debounceHandler__
    }
  }
}

export default debounce
