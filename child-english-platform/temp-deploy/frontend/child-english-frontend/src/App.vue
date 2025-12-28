<template>
  <div id="app">
    <router-view />
    <FilePreviewModal />
    <GlobalDialogHost />
  </div>
</template>

<script>
import FilePreviewModal from '@/components/FilePreviewModal.vue';
import GlobalDialogHost from '@/components/GlobalDialogHost.vue';

export default {
  name: 'App',
  components: {
    FilePreviewModal,
    GlobalDialogHost
  }
}
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Arial', sans-serif;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  min-height: 100vh;
  line-height: 1.6;
}

#app {
  min-height: 100vh;
}

/* 全局滚动条样式 */
::-webkit-scrollbar {
  width: 8px;
}

::-webkit-scrollbar-track {
  background: #f1f1f1;
}

::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 4px;
}

::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}
</style>
