<template>
  <div class="bg-underground-700/50 rounded-xl p-5 border border-underground-600/50">
    <h2 class="text-lg font-semibold text-gray-300 mb-4">挖掘升级</h2>
    
    <div class="space-y-4">
      <div class="flex items-center justify-between">
        <span class="text-gray-400">当前等级</span>
        <span class="text-xl font-bold text-amber-400">Lv.{{ gameStore.gameState.upgradeLevel }}</span>
      </div>

      <div class="space-y-2">
        <div class="flex items-center justify-between text-sm">
          <span class="text-gray-400">升级进度</span>
          <span class="text-amber-400">
            {{ gameStore.gameState.mineralCount }} / {{ gameStore.gameState.upgradeCost }} 💎
          </span>
        </div>
        
        <div class="w-full bg-underground-600 rounded-full h-3 overflow-hidden">
          <div 
            class="h-full rounded-full transition-all duration-500"
            :class="gameStore.canUpgrade ? 'bg-gradient-to-r from-amber-500 to-amber-400' : 'bg-gradient-to-r from-amber-700 to-amber-600'"
            :style="{ width: gameStore.progressPercentage + '%' }"
          ></div>
        </div>
      </div>

      <div class="text-sm text-gray-500">
        <div class="flex items-center gap-2">
          <span class="text-green-400">✓</span>
          <span>升级后提升稀有碎片出现概率</span>
        </div>
        <div class="flex items-center gap-2 mt-1">
          <span class="text-green-400">✓</span>
          <span>同时增加矿物获取数量</span>
        </div>
      </div>

      <button
        @click="handleUpgrade"
        :disabled="!gameStore.canUpgrade || gameStore.isUpgrading"
        class="w-full py-3 rounded-lg font-semibold transition-all duration-300"
        :class="[
          gameStore.canUpgrade && !gameStore.isUpgrading
            ? 'bg-gradient-button text-white hover:scale-102 shadow-lg hover:shadow-amber-500/20'
            : 'bg-underground-600 text-gray-500 cursor-not-allowed'
        ]"
      >
        {{ gameStore.isUpgrading ? '升级中...' : `升级 (${gameStore.gameState.upgradeCost} 💎)` }}
      </button>
    </div>
  </div>
</template>

<script setup>
import { useGameStore } from '@/stores/game'

const gameStore = useGameStore()

async function handleUpgrade() {
  if (!gameStore.canUpgrade || gameStore.isUpgrading) return
  
  await gameStore.upgrade()
}
</script>
