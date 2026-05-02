<template>
  <div class="bg-underground-700/50 rounded-xl p-5 border border-underground-600/50">
    <div class="flex items-center justify-between mb-4">
      <h2 class="text-lg font-semibold text-gray-300 flex items-center gap-2">
        <span>📖</span>
        <span>文明线索</span>
      </h2>
      <button
        @click="checkClues"
        :disabled="gameStore.isCheckingClues"
        class="px-3 py-1.5 text-sm rounded-lg bg-purple-600/30 hover:bg-purple-600/40 text-purple-300 transition-all disabled:opacity-50"
      >
        {{ gameStore.isCheckingClues ? '检查中...' : '检查线索' }}
      </button>
    </div>

    <div 
      v-if="gameStore.clueSummary"
      class="mb-4 p-3 rounded-lg bg-purple-500/10 border border-purple-500/20"
    >
      <div class="flex items-center justify-between mb-2">
        <span class="text-sm text-gray-400">文明重建进度</span>
        <span class="text-sm text-purple-300">
          {{ gameStore.clueSummary.unlockedCount }} / {{ gameStore.clueSummary.totalCount }}
        </span>
      </div>
      <div class="h-3 bg-underground-600/50 rounded-full overflow-hidden">
        <div 
          class="h-full bg-gradient-to-r from-purple-500 to-pink-500 rounded-full transition-all duration-500"
          :style="{ width: (gameStore.clueSummary.progressPercentage || 0) + '%' }"
        ></div>
      </div>
      <div class="text-xs text-gray-500 mt-1">
        {{ gameStore.clueSummary.progressPercentage || 0 }}% 完成
      </div>
    </div>

    <div 
      v-if="gameStore.clues.length === 0"
      class="text-center py-6 text-gray-500"
    >
      <div class="text-3xl mb-2">📚</div>
      <div>暂无已解锁的文明线索</div>
      <div class="text-sm mt-1">收集遗物来解锁更多故事</div>
    </div>

    <div 
      v-else
      class="space-y-3 max-h-96 overflow-y-auto pr-2"
    >
      <div
        v-for="(clue, index) in gameStore.clues"
        :key="clue.id || index"
        class="rounded-lg p-4 border transition-all"
        :class="[
          clue.isUnlocked 
            ? 'bg-purple-600/20 border-purple-500/30' 
            : 'bg-underground-600/20 border-underground-500/20'
        ]"
      >
        <div class="flex items-start justify-between mb-2">
          <div class="flex items-center gap-2">
            <div 
              class="w-8 h-8 rounded-full flex items-center justify-center text-sm"
              :class="clue.isUnlocked ? 'bg-purple-500/30 text-purple-300' : 'bg-gray-600/30 text-gray-500'"
            >
              {{ clue.isUnlocked ? '📜' : '🔒' }}
            </div>
            <div>
              <div 
                class="font-semibold"
                :class="clue.isUnlocked ? 'text-purple-200' : 'text-gray-500'"
              >
                {{ clue.isUnlocked ? clue.clueName : '???' }}
              </div>
              <div class="text-xs text-gray-500">
                {{ getEraName(clue.civilizationEra) }}
              </div>
            </div>
          </div>
          <div 
            v-if="clue.isUnlocked"
            class="text-xs px-2 py-1 rounded bg-green-500/20 text-green-400"
          >
            已解锁
          </div>
        </div>

        <div 
          v-if="clue.isUnlocked && clue.description"
          class="text-sm text-gray-300 mb-2"
        >
          {{ clue.description }}
        </div>

        <div 
          v-if="clue.isUnlocked && clue.storyFragment"
          class="text-sm text-gray-400 italic p-3 rounded bg-purple-500/5 border border-purple-500/10"
        >
          "{{ clue.storyFragment }}"
        </div>

        <div 
          v-if="!clue.isUnlocked"
          class="mt-2"
        >
          <div class="flex items-center justify-between text-xs mb-1">
            <span class="text-gray-500">收集进度</span>
            <span class="text-gray-400">
              {{ clue.collectedArtifactsCount || 0 }} / {{ clue.totalRequirementsCount || 0 }}
            </span>
          </div>
          <div class="h-2 bg-underground-600/50 rounded-full overflow-hidden">
            <div 
              class="h-full bg-gray-500 rounded-full transition-all duration-300"
              :style="{ width: ((clue.collectedArtifactsCount || 0) / (clue.totalRequirementsCount || 1) * 100) + '%' }"
            ></div>
          </div>
        </div>

        <div 
          v-if="clue.theme"
          class="mt-2 flex flex-wrap gap-1"
        >
          <span 
            v-for="(tag, tagIndex) in clue.theme.split(',').map(t => t.trim()).filter(t => t)"
            :key="tagIndex"
            class="text-xs px-2 py-0.5 rounded"
            :class="clue.isUnlocked ? 'bg-purple-500/20 text-purple-300' : 'bg-gray-600/20 text-gray-500'"
          >
            {{ tag }}
          </span>
        </div>
      </div>
    </div>

    <div 
      v-if="gameStore.clues.length > 0"
      class="mt-4 pt-4 border-t border-underground-600/30"
    >
      <div class="text-xs text-gray-500 flex items-center gap-2">
        <span>💡</span>
        <span>提示：收集特定的遗物组合可以解锁新的文明线索</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useGameStore } from '@/stores/game'

const gameStore = useGameStore()

function getEraName(era) {
  const eras = {
    'ANCIENT': '远古时代',
    'CLASSICAL': '古典时代',
    'MEDIEVAL': '中古时代',
    'INDUSTRIAL': '工业时代',
    'MODERN': '现代',
    'FUTURE': '未来时代',
    'MYTHICAL': '神话时代',
    'VOID': '虚空纪元'
  }
  return eras[era] || '未知时代'
}

async function checkClues() {
  await gameStore.checkClues()
}
</script>
