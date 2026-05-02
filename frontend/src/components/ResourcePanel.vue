<template>
  <div class="bg-underground-700/50 rounded-xl p-5 border border-underground-600/50">
    <h2 class="text-lg font-semibold text-gray-300 mb-4">资源统计</h2>
    
    <div class="grid grid-cols-2 gap-4">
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
  </div>
</template>

<script setup>
import { useGameStore } from '@/stores/game'

const gameStore = useGameStore()
</script>
