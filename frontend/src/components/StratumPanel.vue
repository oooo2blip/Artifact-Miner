<template>
  <div class="bg-underground-700/50 rounded-xl p-5 border border-underground-600/50">
    <h2 class="text-lg font-semibold text-gray-300 mb-4 flex items-center gap-2">
      <span class="text-xl">🗺️</span>
      <span>地层探测仪</span>
    </h2>
    
    <div class="space-y-3">
      <div 
        v-for="(stratum, index) in gameStore.strata" 
        :key="stratum.id"
        class="relative"
      >
        <div 
          class="relative p-4 rounded-lg border transition-all duration-300 cursor-pointer"
          :class="getStratumClass(stratum)"
          @click="handleStratumClick(stratum)"
        >
          <div class="flex items-center justify-between">
            <div class="flex items-center gap-3">
              <div 
                class="w-10 h-10 rounded-lg flex items-center justify-center text-lg"
                :class="stratum.isLocked ? 'bg-gray-700/50' : gameStore.getStratumBgColor(stratum.code)"
              >
                <span v-if="stratum.isLocked">🔒</span>
                <span v-else>{{ getStratumIcon(stratum.code) }}</span>
              </div>
              
              <div>
                <div 
                  class="font-semibold"
                  :class="stratum.isLocked ? 'text-gray-500' : gameStore.getStratumColor(stratum.code)"
                >
                  {{ stratum.name }}
                  <span v-if="isCurrentStratum(stratum.code)" class="ml-2 text-xs bg-amber-500/80 text-white px-1.5 py-0.5 rounded">● 已选择</span>
                </div>
                <div class="text-xs text-gray-500 mt-0.5">
                  {{ stratum.description }}
                </div>
              </div>
            </div>
            
            <div class="text-right">
              <div v-if="stratum.isLocked" class="flex flex-col items-end">
                <div class="text-sm text-gray-400">解锁费用</div>
                <div 
                  class="font-bold"
                  :class="canAffordUnlock(stratum.unlockCost) ? 'text-amber-400' : 'text-red-400'"
                >
                  {{ stratum.unlockCost }} 💎
                </div>
                <button
                  v-if="canAffordUnlock(stratum.unlockCost)"
                  @click.stop="handleUnlock(stratum.code)"
                  :disabled="gameStore.isUnlocking"
                  class="mt-1 px-3 py-1 text-xs rounded-md bg-amber-600 hover:bg-amber-500 text-white transition-all disabled:opacity-50"
                >
                  解锁
                </button>
              </div>
              
              <div v-else class="flex flex-col items-end">
                <div class="text-xs text-gray-400">
                  矿物范围: {{ stratum.mineralMin }}-{{ stratum.mineralMax }}
                </div>
                <div class="text-xs text-gray-500">
                  碎片概率: {{ (stratum.fragmentProb * 100).toFixed(0) }}%
                </div>
                <div v-if="stratum.rarityBonus > 0" class="text-xs text-cyan-400">
                  稀有加成: +{{ (stratum.rarityBonus * 100).toFixed(0) }}%
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div 
          v-if="index < gameStore.strata.length - 1"
          class="absolute left-5 w-0.5 h-3 bg-underground-600/50 mx-auto"
        ></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useGameStore } from '@/stores/game'

const gameStore = useGameStore()

function isCurrentStratum(code) {
  return gameStore.gameState.currentStratum === code
}

function canAffordUnlock(cost) {
  return gameStore.gameState.mineralCount >= cost
}

function getStratumIcon(code) {
  const icons = {
    'SURFACE': '🌿',
    'NORMAL': '⛏️',
    'ANCIENT': '🏛️',
    'ABYSS': '🌀'
  }
  return icons[code] || '❓'
}

function getStratumClass(stratum) {
  if (stratum.isLocked) {
    return 'bg-underground-800/50 border-gray-700/50 opacity-60'
  }
  if (isCurrentStratum(stratum.code)) {
    return [
      gameStore.getStratumBgColor(stratum.code),
      gameStore.getStratumBorderClass(stratum.code),
      'ring-2 ring-amber-500/30'
    ].join(' ')
  }
  return 'bg-underground-800/50 border-underground-600/50 hover:border-underground-500/70'
}

function handleStratumClick(stratum) {
  if (stratum.isLocked) {
    if (canAffordUnlock(stratum.unlockCost)) {
      handleUnlock(stratum.code)
    }
    return
  }
  gameStore.selectStratum(stratum.code)
}

async function handleUnlock(code) {
  await gameStore.unlockStratum(code)
}
</script>
