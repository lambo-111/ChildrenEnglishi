<template>
  <div style="max-width: 720px; margin: 0 auto; padding: 48px 16px; text-align: center;">
    <h1 style="font-size: 32px; margin-bottom: 12px;">404</h1>
    <p style="margin-bottom: 24px;">页面不存在或已被移动</p>
    <router-link to="/" style="display: inline-block; padding: 10px 16px; border-radius: 8px; background: #2b6cb0; color: #fff; text-decoration: none;">
      返回首页
    </router-link>
  </div>
</template>

<script>
export default {
  name: 'NotFound'
};
</script>
