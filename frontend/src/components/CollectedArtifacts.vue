<template>
  <div class="bg-underground-700/50 rounded-xl p-5 border border-underground-600/50">
    <h2 class="text-lg font-semibold text-gray-300 mb-4">
      已收集遗物
      <span class="text-sm font-normal text-gray-500">({{ gameStore.collectedArtifacts.length }})</span>
    </h2>
    
    <div v-if="gameStore.collectedArtifacts.length === 0" class="text-center py-8 text-gray-500">
      <div class="text-4xl mb-3">🏺</div>
      <p>尚未收集到任何遗物</p>
      <p class="text-sm mt-1">收集碎片来合成遗物吧！</p>
    </div>
    
    <div v-else class="grid grid-cols-1 gap-2 max-h-80 overflow-y-auto scrollbar-hidden">
      <div 
        v-for="artifact in gameStore.collectedArtifacts" 
        :key="artifact.id"
        class="group relative p-3 rounded-lg border transition-all duration-300 hover:scale-102 cursor-pointer"
        :class="gameStore.getRarityBgColor(artifact.artifactDefinition.rarity) + ' ' + getRarityBorderThinClass(artifact.artifactDefinition.rarity)"
      >
        <div class="flex items-start gap-3">
          <div 
            class="w-10 h-10 rounded-lg flex items-center justify-center text-xl flex-shrink-0"
            :class="gameStore.getRarityBgColor(artifact.artifactDefinition.rarity)"
          >
            🏺
          </div>
          
          <div class="flex-1 min-w-0">
            <div class="flex items-center justify-between">
              <span 
                class="font-medium truncate"
                :class="gameStore.getRarityColor(artifact.artifactDefinition.rarity)"
              >
                {{ artifact.artifactDefinition.name }}
              </span>
              <span class="text-xs px-2 py-0.5 rounded-full bg-underground-600/50 flex-shrink-0 ml-2">
                {{ gameStore.getRarityName(artifact.artifactDefinition.rarity) }}
              </span>
            </div>
            
            <p class="text-xs text-gray-400 mt-1 line-clamp-2">
              {{ artifact.artifactDefinition.description }}
            </p>
          </div>
        </div>
        
        <div v-if="artifact.count > 1" class="absolute top-2 right-2">
          <span class="text-xs px-1.5 py-0.5 rounded bg-amber-500/20 text-amber-400">
            x{{ artifact.count }}
          </span>
        </div>
      </div>
    </div>
    
    <div v-if="gameStore.collectedArtifacts.length > 0" class="mt-4 pt-4 border-t border-underground-600/50">
      <div class="flex items-center justify-between text-sm">
        <span class="text-gray-500">收集进度</span>
        <span class="text-gray-400">{{ gameStore.collectedArtifacts.length }} / 13 遗物</span>
      </div>
      <div class="w-full bg-underground-600 rounded-full h-2 mt-2">
        <div 
          class="h-2 rounded-full bg-gradient-to-r from-purple-500 to-purple-400 transition-all duration-500"
          :style="{ width: (gameStore.collectedArtifacts.length / 13) * 100 + '%' }"
        ></div>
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
</script>
