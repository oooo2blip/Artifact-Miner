<template>
  <div class="min-h-screen bg-gradient-underground flex flex-col">
    <header class="py-4 px-6 border-b border-underground-600/50 bg-underground-900/50">
      <div class="max-w-7xl mx-auto flex items-center justify-between">
        <div class="flex items-center gap-4">
          <h1 class="text-2xl font-bold text-amber-400 text-shadow-glow font-game flex items-center gap-2">
            <span class="text-3xl">⛏️</span>
            <span>遗物挖掘者</span>
          </h1>
          
          <div class="hidden md:flex items-center gap-4 text-sm">
            <div class="flex items-center gap-1 px-3 py-1.5 rounded-lg bg-underground-700/50 border border-underground-600/50">
              <span class="text-gray-400">📍</span>
              <span :class="gameStore.getStratumColor(gameStore.gameState.currentStratum)">
                {{ gameStore.currentStratumInfo?.name || '未知地层' }}
              </span>
            </div>
            <div class="flex items-center gap-1 px-3 py-1.5 rounded-lg bg-underground-700/50 border border-underground-600/50">
              <span class="text-gray-400">Seed:</span>
              <span class="text-amber-400 font-mono">
                {{ gameStore.gameState.worldSeed || '---' }}
              </span>
            </div>
          </div>
        </div>
        
        <div class="flex items-center gap-4">
          <div class="flex items-center gap-2 bg-underground-700/50 rounded-lg p-1">
            <button
              @click="currentView = 'dig'"
              class="px-4 py-2 rounded-md text-sm font-medium transition-all"
              :class="currentView === 'dig' ? 'bg-amber-600/40 text-amber-300' : 'text-gray-400 hover:text-gray-300'"
            >
              ⛏️ 挖掘
            </button>
            <button
              @click="currentView = 'explore'"
              class="px-4 py-2 rounded-md text-sm font-medium transition-all"
              :class="currentView === 'explore' ? 'bg-cyan-600/40 text-cyan-300' : 'text-gray-400 hover:text-gray-300'"
            >
              🗺️ 探索
            </button>
          </div>
          
          <button
            @click="showCodex = true"
            class="flex items-center gap-2 px-4 py-2 rounded-lg bg-amber-600/20 hover:bg-amber-600/30 border border-amber-600/30 text-amber-400 transition-all"
          >
            <span>📚</span>
            <span class="hidden sm:inline">遗物图鉴</span>
            <span v-if="gameStore.codexData.totalCount > 0" class="text-xs bg-amber-600/50 px-1.5 py-0.5 rounded">
              {{ gameStore.codexData.collectedCount }}/{{ gameStore.codexData.totalCount }}
            </span>
          </button>
          
          <div class="hidden lg:flex items-center gap-3 text-sm">
            <div class="text-gray-400">
              总挖掘: <span class="text-amber-400 font-semibold">{{ gameStore.gameState.totalDigs }}</span>
            </div>
            <div class="w-px h-6 bg-underground-600/50"></div>
            <div class="text-gray-400">
              已收集: <span class="text-purple-400 font-semibold">{{ gameStore.gameState.artifactsCollected }}</span> 件遗物
            </div>
          </div>
        </div>
      </div>
    </header>

    <main class="flex-1 p-4 md:p-6">
      <div class="max-w-7xl mx-auto grid grid-cols-1 lg:grid-cols-4 gap-4 md:gap-6">
        
        <div v-if="currentView === 'dig'" class="lg:col-span-3 space-y-4 md:space-y-6">
          <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
            <DepthSelector />
            <StratumPanel />
          </div>
          
          <DigArea />
          
          <DigResultDisplay v-if="gameStore.lastDigResult" />
        </div>

        <div v-else-if="currentView === 'explore'" class="lg:col-span-3 space-y-4 md:space-y-6">
          <UndergroundMap />
        </div>

        <div class="space-y-4 md:space-y-6">
          <ResourcePanel />
          
          <ToolBar />
          
          <UpgradePanel />
          
          <CivilizationClues />
          
          <OngoingCollections />
          
          <CollectedArtifacts />
        </div>
      </div>
    </main>

    <Notification 
      v-if="gameStore.showNotification" 
      :message="gameStore.notificationMessage"
    />

    <ArtifactCodex 
      v-if="showCodex" 
      @close="showCodex = false"
    />

    <div v-if="gameStore.error" class="fixed bottom-4 left-1/2 transform -translate-x-1/2 bg-red-900/90 border border-red-500 rounded-lg px-6 py-3 text-red-200 z-50">
      {{ gameStore.error }}
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useGameStore } from '@/stores/game'
import ResourcePanel from '@/components/ResourcePanel.vue'
import DigArea from '@/components/DigArea.vue'
import DigResultDisplay from '@/components/DigResultDisplay.vue'
import UpgradePanel from '@/components/UpgradePanel.vue'
import OngoingCollections from '@/components/OngoingCollections.vue'
import CollectedArtifacts from '@/components/CollectedArtifacts.vue'
import Notification from '@/components/Notification.vue'
import StratumPanel from '@/components/StratumPanel.vue'
import DepthSelector from '@/components/DepthSelector.vue'
import ArtifactCodex from '@/components/ArtifactCodex.vue'
import UndergroundMap from '@/components/UndergroundMap.vue'
import ToolBar from '@/components/ToolBar.vue'
import CivilizationClues from '@/components/CivilizationClues.vue'

const gameStore = useGameStore()
const showCodex = ref(false)
const currentView = ref('dig')

onMounted(() => {
  gameStore.loadGameState()
  gameStore.loadCodex()
  gameStore.loadClues()
  gameStore.loadExploredTiles(1)
})
</script>
