<template>
  <div class="bg-underground-700/50 rounded-xl p-5 border border-underground-600/50">
    <h2 class="text-lg font-semibold text-gray-300 mb-4 flex items-center gap-2">
      <span class="text-xl">⚙️</span>
      <span>装备升级</span>
    </h2>
    
    <div class="space-y-4">
      <div 
        v-for="branch in gameStore.upgradeBranches" 
        :key="branch.type"
        class="relative"
      >
        <div class="p-4 rounded-lg border border-underground-600/50 bg-underground-800/50">
          <div class="flex items-center justify-between mb-3">
            <div class="flex items-center gap-3">
              <div class="w-10 h-10 rounded-lg bg-underground-700/50 flex items-center justify-center text-xl">
                {{ branch.icon }}
              </div>
              <div>
                <div class="font-semibold text-gray-200">{{ branch.name }}</div>
                <div class="text-xs text-gray-500">{{ branch.description }}</div>
              </div>
            </div>
            <div class="text-right">
              <div class="text-sm text-gray-400">等级</div>
              <div class="font-bold text-amber-400">
                Lv.{{ branch.currentLevel }}
                <span class="text-gray-600">/</span>
                <span class="text-gray-500">{{ branch.maxLevel }}</span>
              </div>
            </div>
          </div>
          
          <div class="mb-3">
            <div class="flex items-center justify-between text-xs mb-1">
              <span class="text-gray-500">升级进度</span>
              <span class="text-gray-400">
                {{ branch.currentLevel }} / {{ branch.maxLevel }}
              </span>
            </div>
            <div class="w-full bg-underground-700 rounded-full h-2 overflow-hidden">
              <div 
                class="h-full rounded-full bg-gradient-to-r from-amber-600 to-amber-400 transition-all duration-500"
                :style="{ width: levelProgress(branch) + '%' }"
              ></div>
            </div>
          </div>
          
          <div class="flex items-center justify-between">
            <div class="text-xs text-gray-500">
              <span v-if="branch.currentLevel < branch.maxLevel" class="text-amber-400/80">
                升级费用: {{ branch.upgradeCost }} 💎
              </span>
              <span v-else class="text-green-400">
                ✓ 已满级
              </span>
            </div>
            
            <button
              v-if="branch.currentLevel < branch.maxLevel"
              @click="handleUpgrade(branch.type)"
              :disabled="!canAffordUpgrade(branch.upgradeCost) || gameStore.isUpgrading"
              class="px-4 py-1.5 text-sm rounded-lg font-semibold transition-all duration-300"
              :class="getUpgradeButtonClass(branch.upgradeCost)"
            >
              <span v-if="gameStore.isUpgrading">升级中...</span>
              <span v-else>升级</span>
            </button>
          </div>
        </div>
      </div>
    </div>
    
    <div class="mt-4 p-3 bg-underground-800/50 rounded-lg border border-underground-600/30">
      <div class="text-xs text-gray-400">
        <div class="flex items-center gap-2 mb-1">
          <span class="text-yellow-400">⚡</span>
          <span><strong class="text-gray-300">挖掘效率</strong>：每次挖掘获得更多矿物</span>
        </div>
        <div class="flex items-center gap-2 mb-1">
          <span class="text-blue-400">⭐</span>
          <span><strong class="text-gray-300">稀有率</strong>：更高概率获得稀有遗物碎片</span>
        </div>
        <div class="flex items-center gap-2">
          <span class="text-green-400">🛡️</span>
          <span><strong class="text-gray-300">稳定性</strong>：降低负面事件风险，减少空挖</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useGameStore } from '@/stores/game'

const gameStore = useGameStore()

function levelProgress(branch) {
  return (branch.currentLevel / branch.maxLevel) * 100
}

function canAffordUpgrade(cost) {
  return gameStore.gameState.mineralCount >= cost
}

function getUpgradeButtonClass(cost) {
  if (canAffordUpgrade(cost) && !gameStore.isUpgrading) {
    return 'bg-gradient-button text-white hover:scale-105 shadow-lg hover:shadow-amber-500/20'
  }
  return 'bg-underground-600 text-gray-500 cursor-not-allowed'
}

async function handleUpgrade(type) {
  await gameStore.upgrade(type)
}
</script>
