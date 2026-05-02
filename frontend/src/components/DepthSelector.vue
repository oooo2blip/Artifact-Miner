<template>
  <div class="bg-underground-700/50 rounded-xl p-5 border border-underground-600/50">
    <h2 class="text-lg font-semibold text-gray-300 mb-4 flex items-center gap-2">
      <span class="text-xl">📏</span>
      <span>挖掘深度</span>
    </h2>
    
    <div class="grid grid-cols-3 gap-3">
      <button
        v-for="depth in gameStore.digDepths"
        :key="depth.code"
        class="relative p-4 rounded-lg border transition-all duration-300 text-center"
        :class="getDepthClass(depth.code)"
        @click="selectDepth(depth.code)"
      >
        <div class="text-2xl mb-2">{{ depth.icon }}</div>
        <div class="font-semibold text-sm" :class="isSelected(depth.code) ? 'text-amber-400' : 'text-gray-300'">
          {{ depth.name }}
        </div>
        <div class="text-xs text-gray-500 mt-1">{{ depth.description }}</div>
        
        <div class="mt-2 flex justify-between text-xs">
          <div 
            class="flex items-center gap-1"
            :class="getRiskColor(depth.risk)"
          >
            <span>⚠️</span>
            <span>{{ depth.risk }}</span>
          </div>
          <div class="text-green-400">
            <span>🎁</span>
            <span>{{ depth.reward }}</span>
          </div>
        </div>
        
        <div 
          v-if="isSelected(depth.code)"
          class="absolute -top-1 -right-1 w-3 h-3 bg-amber-500 rounded-full animate-pulse"
        ></div>
      </button>
    </div>
    
    <div class="mt-4 p-3 bg-underground-800/50 rounded-lg border border-underground-600/30">
      <div class="text-xs text-gray-400 flex items-center gap-2">
        <span class="text-amber-400">💡</span>
        <span>深度越深，稀有遗物出现概率越高，但负面事件风险也会增加</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useGameStore } from '@/stores/game'

const gameStore = useGameStore()

function isSelected(code) {
  return gameStore.selectedDepth === code
}

function selectDepth(code) {
  gameStore.setDepth(code)
}

function getDepthClass(code) {
  const baseClass = 'bg-underground-800/50'
  const selectedClass = isSelected(code) 
    ? 'border-amber-500/50 ring-2 ring-amber-500/20 bg-amber-500/10' 
    : 'border-underground-600/50 hover:border-underground-500/70'
  return baseClass + ' ' + selectedClass
}

function getRiskColor(risk) {
  const colors = {
    '低': 'text-green-400',
    '中': 'text-yellow-400',
    '高': 'text-red-400'
  }
  return colors[risk] || 'text-gray-400'
}
</script>
