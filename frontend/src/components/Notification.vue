<template>
  <div 
    class="fixed top-20 left-1/2 transform -translate-x-1/2 z-50 animate-bounce"
    :class="notificationClass"
  >
    <div class="px-6 py-3 rounded-lg shadow-2xl backdrop-blur-sm flex items-center gap-3">
      <span class="text-xl">{{ icon }}</span>
      <span class="font-medium">{{ message }}</span>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  message: {
    type: String,
    required: true
  }
})

const notificationClass = computed(() => {
  if (props.message.includes('合成成功') || props.message.includes('恭喜')) {
    return 'text-amber-400'
  }
  if (props.message.includes('矿物')) {
    return 'text-amber-300'
  }
  if (props.message.includes('碎片')) {
    return 'text-purple-300'
  }
  if (props.message.includes('升级')) {
    return 'text-green-300'
  }
  return 'text-gray-200'
})

const icon = computed(() => {
  if (props.message.includes('合成成功') || props.message.includes('恭喜')) {
    return '🎉'
  }
  if (props.message.includes('矿物')) {
    return '💎'
  }
  if (props.message.includes('碎片')) {
    return '🧩'
  }
  if (props.message.includes('升级')) {
    return '⬆️'
  }
  return '✨'
})
</script>

<style scoped>
.fixed {
  animation: slideDown 0.3s ease-out, fadeOut 0.3s ease-in 2.7s;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateX(-50%) translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(-50%) translateY(0);
  }
}

@keyframes fadeOut {
  from {
    opacity: 1;
  }
  to {
    opacity: 0;
  }
}
</style>
