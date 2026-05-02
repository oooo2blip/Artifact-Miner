<template>
  <div class="fixed inset-0 z-50 flex items-center justify-center p-4">
    <div class="absolute inset-0 bg-black/80 backdrop-blur-sm" @click="closeCodex"></div>
    
    <div class="relative w-full max-w-4xl max-h-[90vh] bg-underground-800/95 rounded-2xl border border-underground-600/50 shadow-2xl overflow-hidden">
      <div class="bg-gradient-to-r from-amber-900/50 to-amber-800/30 p-6 border-b border-amber-600/30">
        <div class="flex items-center justify-between">
          <div class="flex items-center gap-3">
            <span class="text-3xl">📚</span>
            <div>
              <h2 class="text-2xl font-bold text-amber-400">遗物图鉴</h2>
              <div class="text-sm text-gray-400 mt-1">
                收集进度: <span class="text-amber-300">{{ gameStore.codexData.collectedCount }}</span> / <span class="text-gray-300">{{ gameStore.codexData.totalCount }}</span>
              </div>
            </div>
          </div>
          
          <button 
            @click="closeCodex"
            class="w-10 h-10 rounded-full bg-underground-700/50 hover:bg-underground-600/50 flex items-center justify-center text-gray-400 hover:text-white transition-all"
          >
            ✕
          </button>
        </div>
        
        <div class="mt-4">
          <div class="flex items-center justify-between text-sm mb-1">
            <span class="text-gray-400">图鉴完成度</span>
            <span class="text-amber-400">{{ completionPercent }}%</span>
          </div>
          <div class="w-full bg-underground-700 rounded-full h-3 overflow-hidden">
            <div 
              class="h-full rounded-full bg-gradient-to-r from-amber-600 to-amber-400 transition-all duration-500"
              :style="{ width: completionPercent + '%' }"
            ></div>
          </div>
        </div>
      </div>
      
      <div class="p-6 overflow-y-auto max-h-[calc(90vh-200px)]">
        <div v-if="gameStore.codexData.allArtifacts.length === 0" class="text-center py-12">
          <div class="text-4xl mb-4">🔍</div>
          <div class="text-gray-400">正在加载图鉴数据...</div>
        </div>
        
        <div v-else class="grid grid-cols-2 md:grid-cols-3 gap-4">
          <div 
            v-for="artifact in gameStore.codexData.allArtifacts" 
            :key="artifact.id"
            class="relative group"
          >
            <div 
              class="p-4 rounded-xl border transition-all duration-300"
              :class="getArtifactCardClass(artifact.id, artifact.rarity)"
            >
              <div class="absolute top-2 right-2">
                <span 
                  class="text-xs px-2 py-0.5 rounded-full"
                  :class="gameStore.getRarityBgColor(artifact.rarity)"
                >
                  <span :class="gameStore.getRarityColor(artifact.rarity)">{{ gameStore.getRarityName(artifact.rarity) }}</span>
                </span>
              </div>
              
              <div 
                class="w-16 h-16 mx-auto mb-3 rounded-lg flex items-center justify-center text-3xl transition-all duration-300"
                :class="isCollected(artifact.id) ? gameStore.getRarityBgColor(artifact.rarity) : 'bg-gray-700/30'"
              >
                <span :class="isCollected(artifact.id) ? '' : 'grayscale opacity-30'">🏺</span>
              </div>
              
              <div class="text-center">
                <div 
                  class="font-semibold text-sm"
                  :class="isCollected(artifact.id) ? gameStore.getRarityColor(artifact.rarity) : 'text-gray-500'"
                >
                  {{ isCollected(artifact.id) ? artifact.name : '???' }}
                </div>
                <div class="text-xs text-gray-500 mt-1">
                  需要 {{ artifact.fragmentsRequired }} 碎片
                </div>
              </div>
              
              <div v-if="isCollected(artifact.id)" class="mt-3 pt-3 border-t border-underground-600/30">
                <div class="text-xs text-gray-400 line-clamp-2">
                  {{ artifact.description }}
                </div>
              </div>
              
              <div v-else class="mt-3 pt-3 border-t border-underground-600/30">
                <div class="text-xs text-gray-600 text-center">
                  尚未发现此遗物
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <div class="p-4 bg-underground-900/50 border-t border-underground-600/30">
        <div class="flex items-center justify-center gap-6 text-sm">
          <div class="flex items-center gap-2">
            <span class="w-3 h-3 rounded-full bg-gray-400"></span>
            <span class="text-gray-400">普通</span>
          </div>
          <div class="flex items-center gap-2">
            <span class="w-3 h-3 rounded-full bg-green-400"></span>
            <span class="text-gray-400">稀有</span>
          </div>
          <div class="flex items-center gap-2">
            <span class="w-3 h-3 rounded-full bg-blue-400"></span>
            <span class="text-gray-400">珍贵</span>
          </div>
          <div class="flex items-center gap-2">
            <span class="w-3 h-3 rounded-full bg-purple-400"></span>
            <span class="text-gray-400">史诗</span>
          </div>
          <div class="flex items-center gap-2">
            <span class="w-3 h-3 rounded-full bg-amber-400"></span>
            <span class="text-gray-400">传说</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useGameStore } from '@/stores/game'
import { computed } from 'vue'

const gameStore = useGameStore()

const emit = defineEmits(['close'])

const completionPercent = computed(() => {
  if (gameStore.codexData.totalCount === 0) return 0
  return Math.round((gameStore.codexData.collectedCount / gameStore.codexData.totalCount) * 100)
})

function isCollected(artifactId) {
  return gameStore.codexData.collectedIds.includes(artifactId.toString())
}

function getArtifactCardClass(artifactId, rarity) {
  const collected = isCollected(artifactId)
  const classes = []
  
  if (collected) {
    classes.push('bg-underground-700/50')
    classes.push(gameStore.getRarityBorderClass(rarity))
  } else {
    classes.push('bg-underground-800/30')
    classes.push('border-gray-700/30')
    classes.push('opacity-60')
  }
  
  return classes.join(' ')
}

function closeCodex() {
  emit('close')
}
</script>
