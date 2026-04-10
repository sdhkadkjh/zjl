<template>
  <div class="app">
    <Sidebar />
    <div class="main-area">
      <DisclaimerBanner />
      <ChatWindow />
      <ChatInput />
    </div>
  </div>
</template>

<script setup>
import Sidebar from './components/Sidebar.vue'
import DisclaimerBanner from './components/DisclaimerBanner.vue'
import ChatWindow from './components/ChatWindow.vue'
import ChatInput from './components/ChatInput.vue'
</script>

<style>
@import './assets/styles/main.css';
</style>
