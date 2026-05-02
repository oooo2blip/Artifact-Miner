<template>
  <div class="min-h-screen bg-gradient-underground flex flex-col">
    <header class="py-4 px-6 border-b border-underground-600/50">
      <div class="max-w-6xl mx-auto flex items-center justify-between">
        <h1 class="text-2xl font-bold text-amber-400 text-shadow-glow font-game">
          ⛏️ 遗物挖掘者
        </h1>
        <div class="flex items-center gap-4 text-sm text-gray-400">
          <span>总挖掘次数: {{ gameStore.gameState.totalDigs }}</span>
        </div>
      </div>
    </header>

    <main class="flex-1 p-6">
      <div class="max-w-6xl mx-auto grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div class="lg:col-span-2 space-y-6">
          <ResourcePanel />
          
          <DigArea />
          
          <DigResultDisplay v-if="gameStore.lastDigResult" />
        </div>

        <div class="space-y-6">
          <UpgradePanel />
          
          <OngoingCollections />
          
          <CollectedArtifacts />
        </div>
      </div>
    </main>

    <Notification 
      v-if="gameStore.showNotification" 
      :message="gameStore.notificationMessage"
    />

    <div v-if="gameStore.error" class="fixed bottom-4 left-1/2 transform -translate-x-1/2 bg-red-900/90 border border-red-500 rounded-lg px-6 py-3 text-red-200">
      {{ gameStore.error }}
    </div>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useGameStore } from '@/stores/game'
import ResourcePanel from '@/components/ResourcePanel.vue'
import DigArea from '@/components/DigArea.vue'
import DigResultDisplay from '@/components/DigResultDisplay.vue'
import UpgradePanel from '@/components/UpgradePanel.vue'
import OngoingCollections from '@/components/OngoingCollections.vue'
import CollectedArtifacts from '@/components/CollectedArtifacts.vue'
import Notification from '@/components/Notification.vue'

const gameStore = useGameStore()

onMounted(() => {
  gameStore.loadGameState()
})
</script>
