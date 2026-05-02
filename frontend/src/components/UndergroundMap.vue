<template>
  <div class="bg-underground-700/50 rounded-xl p-6 border border-underground-600/50">
    <div class="flex items-center justify-between mb-4">
      <h2 class="text-lg font-semibold text-gray-300 flex items-center gap-2">
        <span>🗺️</span>
        <span>地下结构视图</span>
      </h2>
      <div class="flex items-center gap-2 text-sm">
        <span class="text-gray-400">Seed:</span>
        <span class="text-amber-400 font-mono">{{ gameStore.gameState.worldSeed }}</span>
      </div>
    </div>

    <div class="flex items-center gap-2 mb-4">
      <div 
        v-for="depth in depthLevels" 
        :key="depth.level"
        @click="selectDepth(depth.level)"
        class="px-3 py-1.5 rounded-lg text-sm cursor-pointer transition-all"
        :class="currentDepth === depth.level ? 'bg-amber-600/40 text-amber-300 border border-amber-500/50' : 'bg-underground-600/30 text-gray-400 hover:text-gray-300 border border-underground-500/30'"
      >
        <span class="mr-1">{{ depth.icon }}</span>
        {{ depth.name }}
      </div>
    </div>

    <div class="relative">
      <div 
        class="grid gap-1 p-4 rounded-lg bg-underground-800/50 border border-underground-600/30 overflow-auto"
        :style="{
          gridTemplateColumns: `repeat(${mapSize}, minmax(0, 1fr))`
        }"
      >
        <div
          v-for="x in mapSize"
          :key="'row-' + x"
          class="contents"
        >
          <div
            v-for="y in mapSize"
            :key="'tile-' + x + '-' + y"
            @click="handleTileClick(x - 1, y - 1)"
            class="aspect-square rounded cursor-pointer transition-all duration-300"
            :class="[
              getTileClass(x - 1, y - 1),
              {
                'ring-2 ring-amber-400/50': isCurrentPosition(x - 1, y - 1),
                'animate-tile-reveal': isNewlyExplored(x - 1, y - 1)
              }
            ]"
            :title="getTileTitle(x - 1, y - 1)"
          >
            <div class="w-full h-full flex items-center justify-center text-xs">
              <span v-if="isCurrentPosition(x - 1, y - 1)" class="text-lg">📍</span>
              <span v-else-if="getTileIcon(x - 1, y - 1)">{{ getTileIcon(x - 1, y - 1) }}</span>
            </div>
          </div>
        </div>
      </div>

      <div 
        v-if="gameStore.isExploring || gameStore.isMining"
        class="absolute inset-0 bg-black/50 rounded-lg flex items-center justify-center"
      >
        <div class="text-center">
          <div class="text-4xl animate-bounce mb-2">
            {{ gameStore.isExploring ? '🔍' : '⛏️' }}
          </div>
          <div class="text-gray-300">
            {{ gameStore.isExploring ? '探索中...' : '挖掘中...' }}
          </div>
        </div>
      </div>
    </div>

    <div class="mt-4">
      <h3 class="text-sm text-gray-400 mb-2">图例</h3>
      <div class="flex flex-wrap gap-3 text-xs">
        <div class="flex items-center gap-1.5">
          <div class="w-4 h-4 rounded bg-gray-700/50 border border-gray-600/30"></div>
          <span class="text-gray-400">迷雾区域</span>
        </div>
        <div class="flex items-center gap-1.5">
          <div class="w-4 h-4 rounded bg-amber-600/30 border border-amber-500/30"></div>
          <span class="text-gray-400">主干通道</span>
        </div>
        <div class="flex items-center gap-1.5">
          <div class="w-4 h-4 rounded bg-green-600/30 border border-green-500/30"></div>
          <span class="text-gray-400">支路区域</span>
        </div>
        <div class="flex items-center gap-1.5">
          <div class="w-4 h-4 rounded bg-purple-600/30 border border-purple-500/30"></div>
          <span class="text-gray-400">遗迹室</span>
        </div>
        <div class="flex items-center gap-1.5">
          <div class="w-4 h-4 rounded bg-blue-600/30 border border-blue-500/30"></div>
          <span class="text-gray-400">矿脉区</span>
        </div>
        <div class="flex items-center gap-1.5">
          <div class="w-4 h-4 rounded bg-pink-600/30 border border-pink-500/30"></div>
          <span class="text-gray-400">碎片储藏</span>
        </div>
      </div>
    </div>

    <div class="mt-4 grid grid-cols-2 gap-3">
      <button
        @click="exploreCurrentArea"
        :disabled="gameStore.isExploring"
        class="px-4 py-3 rounded-lg transition-all disabled:opacity-50 disabled:cursor-not-allowed"
        :class="[
          gameStore.isExploring 
            ? 'bg-underground-600 text-gray-400' 
            : 'bg-cyan-600/30 hover:bg-cyan-600/40 text-cyan-300 border border-cyan-500/30'
        ]"
      >
        <span class="text-lg">🔍</span>
        <span class="ml-2">探索周围区域</span>
      </button>
      <button
        @click="mineCurrentPosition"
        :disabled="gameStore.isMining"
        class="px-4 py-3 rounded-lg transition-all disabled:opacity-50 disabled:cursor-not-allowed"
        :class="[
          gameStore.isMining 
            ? 'bg-underground-600 text-gray-400' 
            : 'bg-amber-600/30 hover:bg-amber-600/40 text-amber-300 border border-amber-500/30'
        ]"
      >
        <span class="text-lg">⛏️</span>
        <span class="ml-2">挖掘当前位置</span>
      </button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useGameStore } from '@/stores/game'

const gameStore = useGameStore()
const currentDepth = ref(1)
const newlyExploredTiles = ref(new Set())

const mapSize = 15

const depthLevels = [
  { level: 1, name: '浅层', icon: '🌿' },
  { level: 2, name: '中层', icon: '⛏️' },
  { level: 3, name: '深层', icon: '🌀' }
]

const exploredTilesMap = computed(() => {
  const map = new Map()
  gameStore.exploredTiles.forEach(tile => {
    const key = `${tile.x},${tile.y}`
    map.set(key, tile)
  })
  return map
})

function getTileClass(x, y) {
  const key = `${x},${y}`
  const tile = exploredTilesMap.value.get(key)
  
  if (tile && tile.isExplored) {
    if (tile.structureType) {
      return gameStore.getStructureTypeColor(tile.structureType) + ' border border-white/10'
    }
    return 'bg-gray-600/40 border border-gray-500/30'
  }
  
  return 'bg-gray-700/30 border border-gray-600/20 hover:bg-gray-600/30'
}

function getTileTitle(x, y) {
  const key = `${x},${y}`
  const tile = exploredTilesMap.value.get(key)
  
  if (isCurrentPosition(x, y)) {
    return '当前位置'
  }
  
  if (tile && tile.isExplored) {
    const typeNames = {
      'MAIN_CORRIDOR': '主干通道',
      'BRANCH_PASSAGE': '支路区域',
      'ENCLOSED_CHAMBER': '封闭遗迹室',
      'MINERAL_VEIN': '矿脉区',
      'FRAGMENT_CACHE': '碎片储藏区',
      'NATURAL_CAVE': '天然洞穴',
      'ANCIENT_RUINS': '古代遗迹',
      'ABYSSAL_PIT': '深渊裂隙'
    }
    
    let title = typeNames[tile.structureType] || '已探索区域'
    if (tile.mineralCount && tile.mineralCount > 0) {
      title += ` (矿物: ${tile.mineralCount})`
    }
    if (tile.hasFragment) {
      title += ' (有遗物碎片)'
    }
    return title
  }
  
  return '未探索区域 - 点击探索'
}

function getTileIcon(x, y) {
  const key = `${x},${y}`
  const tile = exploredTilesMap.value.get(key)
  
  if (!tile || !tile.isExplored) {
    return null
  }
  
  if (tile.isMined) {
    return '✓'
  }
  
  if (tile.hasFragment) {
    return '✨'
  }
  
  if (tile.mineralCount && tile.mineralCount > 0) {
    return '💎'
  }
  
  return null
}

function isCurrentPosition(x, y) {
  return x === gameStore.gameState.currentExplorationX && 
         y === gameStore.gameState.currentExplorationY
}

function isNewlyExplored(x, y) {
  const key = `${x},${y}`
  return newlyExploredTiles.value.has(key)
}

function selectDepth(level) {
  currentDepth.value = level
  gameStore.loadExploredTiles(level)
}

async function handleTileClick(x, y) {
  const key = `${x},${y}`
  const tile = exploredTilesMap.value.get(key)
  
  if (tile && tile.isExplored) {
    gameStore.gameState.currentExplorationX = x
    gameStore.gameState.currentExplorationY = y
    
    if (!tile.isMined) {
      await mineCurrentPosition()
    }
  } else {
    await gameStore.explore(x, y, currentDepth.value)
    
    newlyExploredTiles.value.add(key)
    setTimeout(() => {
      newlyExploredTiles.value.delete(key)
    }, 1000)
  }
}

async function exploreCurrentArea() {
  const cx = gameStore.gameState.currentExplorationX
  const cy = gameStore.gameState.currentExplorationY
  
  for (let dx = -1; dx <= 1; dx++) {
    for (let dy = -1; dy <= 1; dy++) {
      const nx = cx + dx
      const ny = cy + dy
      if (nx >= 0 && nx < mapSize && ny >= 0 && ny < mapSize) {
        await gameStore.explore(nx, ny, currentDepth.value)
      }
    }
  }
}

async function mineCurrentPosition() {
  const x = gameStore.gameState.currentExplorationX
  const y = gameStore.gameState.currentExplorationY
  
  await gameStore.minePosition(x, y, currentDepth.value)
}
</script>

<style>
@keyframes tile-reveal {
  0% {
    transform: scale(0.8);
    opacity: 0;
  }
  50% {
    transform: scale(1.1);
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}

.animate-tile-reveal {
  animation: tile-reveal 0.5s ease-out;
}
</style>
