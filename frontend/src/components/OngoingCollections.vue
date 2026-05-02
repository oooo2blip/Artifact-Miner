<template>
  <div class="bg-underground-700/50 rounded-xl p-5 border border-underground-600/50">
    <h2 class="text-lg font-semibold text-gray-300 mb-4">
      碎片收集中
      <span class="text-sm font-normal text-gray-500">({{ gameStore.ongoingCollections.length }})</span>
    </h2>
    
    <div v-if="gameStore.ongoingCollections.length === 0" class="text-center py-6 text-gray-500">
      <div class="text-3xl mb-2">🧩</div>
      <p>暂无正在收集的碎片</p>
      <p class="text-sm mt-1">继续挖掘来获取遗物碎片吧！</p>
    </div>
    
    <div v-else class="space-y-3 max-h-60 overflow-y-auto scrollbar-hidden">
      <div 
        v-for="collection in gameStore.ongoingCollections" 
        :key="collection.id"
        class="p-3 rounded-lg border transition-all duration-300 hover:scale-102"
        :class="gameStore.getRarityBgColor(collection.artifactDefinition.rarity) + ' ' + getRarityBorderThinClass(collection.artifactDefinition.rarity)"
      >
        <div class="flex items-center justify-between mb-2">
          <span 
            class="font-medium"
            :class="gameStore.getRarityColor(collection.artifactDefinition.rarity)"
          >
            {{ collection.artifactDefinition.name }}
          </span>
          <span class="text-xs px-2 py-0.5 rounded-full bg-underground-600/50">
            {{ gameStore.getRarityName(collection.artifactDefinition.rarity) }}
          </span>
        </div>
        
        <div class="w-full bg-underground-600 rounded-full h-2">
          <div 
            class="h-2 rounded-full transition-all duration-500"
            :class="getProgressBarClass(collection.artifactDefinition.rarity)"
            :style="{ width: (collection.fragmentsCollected / collection.artifactDefinition.fragmentsRequired) * 100 + '%' }"
          ></div>
        </div>
        
        <div class="flex items-center justify-between mt-1">
          <span class="text-xs text-gray-500">
            {{ collection.fragmentsCollected }} / {{ collection.artifactDefinition.fragmentsRequired }} 碎片
          </span>
          <span 
            class="text-xs"
            :class="gameStore.getRarityColor(collection.artifactDefinition.rarity)"
          >
            还需 {{ collection.artifactDefinition.fragmentsRequired - collection.fragmentsCollected }} 个
          </span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useGameStore } from '@/stores/game'

const gameStore = useGameStore()

function getRarityBorderThinClass(rarity) {
  const classes = {
    'COMMON': 'border-gray-500/30',
    'UNCOMMON': 'border-green-500/30',
    'RARE': 'border-blue-500/30',
    'EPIC': 'border-purple-500/30',
    'LEGENDARY': 'border-amber-500/40'
  }
  return classes[rarity] || 'border-gray-500/30'
}

function getProgressBarClass(rarity) {
  const classes = {
    'COMMON': 'bg-gradient-to-r from-gray-500 to-gray-400',
    'UNCOMMON': 'bg-gradient-to-r from-green-500 to-green-400',
    'RARE': 'bg-gradient-to-r from-blue-500 to-blue-400',
    'EPIC': 'bg-gradient-to-r from-purple-500 to-purple-400',
    'LEGENDARY': 'bg-gradient-to-r from-amber-500 to-amber-400'
  }
  return classes[rarity] || 'bg-gradient-to-r from-gray-500 to-gray-400'
}
</script>
