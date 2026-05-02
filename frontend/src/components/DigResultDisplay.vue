<template>
  <div 
    class="bg-underground-700/70 rounded-xl p-5 border transition-all duration-500"
    :class="getResultBorderClass()"
  >
    <h3 class="text-sm text-gray-400 mb-3">最近挖掘结果</h3>
    
    <div class="flex items-center gap-4">
      <div 
        class="w-16 h-16 rounded-lg flex items-center justify-center text-3xl"
        :class="getResultIconClass()"
      >
        {{ getResultIcon() }}
      </div>
      
      <div class="flex-1">
        <div class="font-semibold text-lg" :class="getResultTextClass()">
          {{ getResultTitle() }}
        </div>
        <div class="text-gray-400 mt-1">
          {{ gameStore.lastDigResult.message }}
        </div>
        
        <div v-if="gameStore.lastDigResult.type === 'FRAGMENT' && gameStore.lastDigResult.artifactFragment" class="mt-2">
          <div class="text-sm" :class="gameStore.getRarityColor(gameStore.lastDigResult.artifactFragment.rarity)">
            品质: {{ gameStore.getRarityName(gameStore.lastDigResult.artifactFragment.rarity) }}
          </div>
          <div class="w-full bg-underground-600 rounded-full h-2 mt-2">
            <div 
              class="bg-gradient-to-r from-amber-500 to-amber-400 h-2 rounded-full transition-all duration-500"
              :style="{ width: progressPercentage + '%' }"
            ></div>
          </div>
          <div class="text-xs text-gray-500 mt-1">
            进度: {{ gameStore.lastDigResult.fragmentsCollected }} / {{ gameStore.lastDigResult.fragmentsRequired }}
          </div>
        </div>
      </div>
    </div>

    <div v-if="gameStore.lastDigResult.artifactSynthesized && gameStore.lastDigResult.synthesizedArtifact" 
         class="mt-4 p-4 bg-amber-500/10 border border-amber-500/30 rounded-lg">
      <div class="flex items-center gap-3">
        <div class="text-4xl animate-float">🎉</div>
        <div>
          <div class="text-amber-400 font-bold text-lg">遗物合成成功！</div>
          <div class="text-amber-300" :class="gameStore.getRarityColor(gameStore.lastDigResult.synthesizedArtifact.rarity)">
            「{{ gameStore.lastDigResult.synthesizedArtifact.name }}」
          </div>
          <div class="text-gray-400 text-sm mt-1">
            {{ gameStore.lastDigResult.synthesizedArtifact.description }}
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useGameStore } from '@/stores/game'

const gameStore = useGameStore()

const progressPercentage = computed(() => {
  const result = gameStore.lastDigResult
  if (result && result.fragmentsCollected && result.fragmentsRequired) {
    return (result.fragmentsCollected / result.fragmentsRequired) * 100
  }
  return 0
})

function getResultBorderClass() {
  const type = gameStore.lastDigResult?.type
  switch (type) {
    case 'MINERAL':
      return 'border-amber-500/40 border-glow-mineral'
    case 'FRAGMENT':
      const rarity = gameStore.lastDigResult.artifactFragment?.rarity
      return getRarityBorderClass(rarity)
    case 'SYNTHESIZED':
      return 'border-amber-500/60 border-glow-legendary'
    case 'EMPTY':
    default:
      return 'border-underground-600/50'
  }
}

function getRarityBorderClass(rarity) {
  const classes = {
    'COMMON': 'border-gray-500/40 border-glow-common',
    'UNCOMMON': 'border-green-500/40 border-glow-uncommon',
    'RARE': 'border-blue-500/40 border-glow-rare',
    'EPIC': 'border-purple-500/40 border-glow-epic',
    'LEGENDARY': 'border-amber-500/60 border-glow-legendary'
  }
  return classes[rarity] || 'border-gray-500/40 border-glow-common'
}

function getResultIconClass() {
  const type = gameStore.lastDigResult?.type
  switch (type) {
    case 'MINERAL':
      return 'bg-amber-500/20'
    case 'FRAGMENT':
      return 'bg-purple-500/20'
    case 'SYNTHESIZED':
      return 'bg-amber-500/30 animate-pulse'
    case 'EMPTY':
    default:
      return 'bg-underground-600/50'
  }
}

function getResultIcon() {
  const type = gameStore.lastDigResult?.type
  switch (type) {
    case 'MINERAL':
      return '💎'
    case 'FRAGMENT':
      return '🧩'
    case 'SYNTHESIZED':
      return '🏺'
    case 'EMPTY':
    default:
      return '💨'
  }
}

function getResultTitle() {
  const type = gameStore.lastDigResult?.type
  switch (type) {
    case 'MINERAL':
      return `获得 ${gameStore.lastDigResult.minerals} 个矿物！`
    case 'FRAGMENT':
      return `获得「${gameStore.lastDigResult.artifactFragment?.name}」碎片`
    case 'SYNTHESIZED':
      return '合成成功！'
    case 'EMPTY':
    default:
      return '空手而归'
  }
}

function getResultTextClass() {
  const type = gameStore.lastDigResult?.type
  switch (type) {
    case 'MINERAL':
      return 'text-amber-400'
    case 'FRAGMENT':
      return gameStore.getRarityColor(gameStore.lastDigResult.artifactFragment?.rarity)
    case 'SYNTHESIZED':
      return 'text-amber-400 animate-sparkle'
    case 'EMPTY':
    default:
      return 'text-gray-500'
  }
}
</script>
