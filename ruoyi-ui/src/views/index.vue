<template>
  <div class="welcome-container">
    <!-- <h1>欢迎使用绩效管理信息系统</h1> -->
  </div>
</template>

<script>
export default {
  name: "NavigationPage"
}
</script>

<style scoped>
@font-face {
  font-family: 'CustomFont';
  /*src: url('~@/assets/fonts/segoeui.woff2') format('woff2'),*/
  /*url('~@/assets/fonts/segoeui.woff') format('woff');*/
  font-weight: normal;
  font-style: normal;
}

.welcome-container {
  width: 100%;
  height: 88vh;
  background-image: url('../assets/images/background.jpg');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  display: flex;
  justify-content: center;
  align-items: center;
}

/* 文本样式 */
h1 {
  font-family: 'CustomFont', 'Segoe UI', Arial, sans-serif;
  font-size: 3.5rem;
  font-weight: 700;
  color: #ffffff;
  text-shadow: 3px 3px 12px rgba(0, 0, 0, 0.8);
  text-align: center;
  padding: 20px;
  letter-spacing: 2px;
  text-transform: uppercase;
}

</style>
