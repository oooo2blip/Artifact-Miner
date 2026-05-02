<template>
  <div class="bg-underground-700/50 rounded-xl p-5 border border-underground-600/50">
    <h2 class="text-lg font-semibold text-gray-300 mb-4">资源状态</h2>
    
    <div class="grid grid-cols-2 gap-4 mb-4">
      <div class="bg-underground-600/30 rounded-lg p-4 border border-amber-500/20 border-glow-mineral">
        <div class="flex items-center gap-3">
          <div class="w-12 h-12 rounded-full bg-amber-500/20 flex items-center justify-center text-2xl">
            💎
          </div>
          <div>
            <div class="text-sm text-gray-400">矿物</div>
            <div class="text-2xl font-bold text-amber-400">
              {{ gameStore.gameState.mineralCount.toLocaleString() }}
            </div>
          </div>
        </div>
      </div>

      <div class="bg-underground-600/30 rounded-lg p-4 border border-purple-500/20">
        <div class="flex items-center gap-3">
          <div class="w-12 h-12 rounded-full bg-purple-500/20 flex items-center justify-center text-2xl">
            🏺
          </div>
          <div>
            <div class="text-sm text-gray-400">遗物</div>
            <div class="text-2xl font-bold text-purple-400">
              {{ gameStore.gameState.artifactsCollected }}
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div class="bg-underground-600/20 rounded-lg p-3 border border-underground-600/30">
      <h3 class="text-sm text-gray-400 mb-2">装备等级</h3>
      <div class="grid grid-cols-3 gap-2">
        <div 
          class="text-center p-2 rounded-md"
          :class="gameStore.getRarityBgColor('RARE')"
        >
          <div class="text-yellow-400 text-xs">⚡ 效率</div>
          <div class="text-yellow-300 font-bold">Lv.{{ gameStore.gameState.efficiencyLevel }}</div>
        </div>
        <div 
          class="text-center p-2 rounded-md"
          :class="gameStore.getRarityBgColor('EPIC')"
        >
          <div class="text-blue-400 text-xs">⭐ 稀有</div>
          <div class="text-blue-300 font-bold">Lv.{{ gameStore.gameState.rarityLevel }}</div>
        </div>
        <div 
          class="text-center p-2 rounded-md"
          :class="gameStore.getRarityBgColor('UNCOMMON')"
        >
          <div class="text-green-400 text-xs">🛡️ 稳定</div>
          <div class="text-green-300 font-bold">Lv.{{ gameStore.gameState.stabilityLevel }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useGameStore } from '@/stores/game'

const gameStore = useGameStore()
</script>
