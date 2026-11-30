<template>
  <div class="page-403">
    <el-result icon="warning" title="403" sub-title="抱歉，您没有权限访问该页面">
      <template #extra>
        <el-button type="primary" @click="$router.push('/home')">返回首页</el-button>
      </template>
    </el-result>
  </div>
</template>

<style scoped>
.page-403 {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 60vh;
}
</style>
