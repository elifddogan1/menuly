<script setup>
</script>

<template>
  <div class="dashboard-layout">
    <aside class="sidebar">
      <!-- Navigation Links -->
    </aside>
    <div class="main-content">
      <header class="header">Header</header>
      <main class="content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<style scoped>
.dashboard-layout {
  display: flex;
  min-height: 100vh;
}
.sidebar {
  width: 250px;
  background-color: #1e293b;
  color: white;
}
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
}
.header {
  height: 60px;
  border-bottom: 1px solid var(--border-color);
}
.content {
  padding: 20px;
  background-color: var(--surface-color);
  flex: 1;
}
</style>
