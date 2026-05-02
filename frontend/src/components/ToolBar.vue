<template>
  <div class="bg-underground-700/50 rounded-xl p-5 border border-underground-600/50">
    <h2 class="text-lg font-semibold text-gray-300 mb-4 flex items-center gap-2">
      <span>🔧</span>
      <span>探测工具</span>
    </h2>

    <div 
      v-if="gameStore.tools.length === 0"
      class="text-center py-8 text-gray-500"
    >
      <div class="text-4xl mb-2">🔒</div>
      <div>暂无可用工具</div>
      <div class="text-sm mt-1">继续挖掘解锁更多工具</div>
    </div>

    <div 
      v-else
      class="space-y-3"
    >
      <div
        v-for="tool in gameStore.tools"
        :key="tool.toolType"
        class="rounded-lg p-4 border transition-all cursor-pointer"
        :class="[
          tool.isEquipped 
            ? 'bg-amber-600/20 border-amber-500/40' 
            : 'bg-underground-600/30 border-underground-500/30 hover:bg-underground-600/40'
        ]"
        @click="handleToolClick(tool)"
      >
        <div class="flex items-center justify-between mb-3">
          <div class="flex items-center gap-3">
            <div 
              class="w-10 h-10 rounded-full flex items-center justify-center text-xl"
              :class="[
                tool.isEquipped ? 'bg-amber-500/30' : 'bg-underground-600/50',
                gameStore.getToolColor(tool.toolType)
              ]"
            >
              {{ getToolIcon(tool.toolType) }}
            </div>
            <div>
              <div class="flex items-center gap-2">
                <span class="font-semibold text-gray-200">
                  {{ getToolName(tool.toolType) }}
                </span>
                <span 
                  class="text-xs px-2 py-0.5 rounded"
                  :class="tool.isEquipped ? 'bg-amber-500/30 text-amber-300' : 'bg-gray-600/30 text-gray-400'"
                >
                  {{ tool.isEquipped ? '已装备' : '未装备' }}
                </span>
              </div>
              <div class="text-xs text-gray-500">
                Lv.{{ tool.level }} / 5
              </div>
            </div>
          </div>
          
          <div 
            v-if="tool.isEquipped"
            class="text-amber-400"
          >
            ✓
          </div>
        </div>

        <div class="mb-3">
          <div class="flex items-center justify-between text-xs mb-1">
            <span class="text-gray-400">耐久度</span>
            <span :class="tool.currentDurability < tool.maxDurability * 0.3 ? 'text-red-400' : 'text-gray-300'">
              {{ tool.currentDurability }} / {{ tool.maxDurability }}
            </span>
          </div>
          <div class="h-2 bg-underground-600/50 rounded-full overflow-hidden">
            <div 
              class="h-full transition-all duration-300 rounded-full"
              :class="[
                tool.currentDurability < tool.maxDurability * 0.3 ? 'bg-red-500' : 
                tool.currentDurability < tool.maxDurability * 0.6 ? 'bg-yellow-500' : 'bg-green-500'
              ]"
              :style="{ width: (tool.currentDurability / tool.maxDurability * 100) + '%' }"
            ></div>
          </div>
        </div>

        <div class="grid grid-cols-3 gap-2 text-xs mb-3">
          <div 
            class="text-center p-2 rounded"
            :class="gameStore.getRarityBgColor('RARE')"
          >
            <div class="text-blue-400">矿物</div>
            <div class="text-blue-300 font-bold">
              {{ getToolMultiplier(tool, 'mineral') }}x
            </div>
          </div>
          <div 
            class="text-center p-2 rounded"
            :class="gameStore.getRarityBgColor('EPIC')"
          >
            <div class="text-purple-400">碎片</div>
            <div class="text-purple-300 font-bold">
              {{ getToolMultiplier(tool, 'fragment') }}x
            </div>
          </div>
          <div 
            class="text-center p-2 rounded"
            :class="gameStore.getRarityBgColor('LEGENDARY')"
          >
            <div class="text-cyan-400">深度</div>
            <div class="text-cyan-300 font-bold">
              {{ getToolMultiplier(tool, 'depth') }}x
            </div>
          </div>
        </div>

        <div class="flex gap-2">
          <button
            v-if="!tool.isEquipped && tool.isUnlocked"
            @click.stop="equipTool(tool.toolType)"
            :disabled="gameStore.isToolLoading"
            class="flex-1 px-3 py-2 text-sm rounded bg-amber-600/30 hover:bg-amber-600/40 text-amber-300 transition-all disabled:opacity-50"
          >
            装备
          </button>
          <button
            v-if="tool.isEquipped"
            @click.stop="unequipTool(tool.toolType)"
            :disabled="gameStore.isToolLoading"
            class="flex-1 px-3 py-2 text-sm rounded bg-gray-600/30 hover:bg-gray-600/40 text-gray-300 transition-all disabled:opacity-50"
          >
            卸下
          </button>
          <button
            v-if="tool.level < 5"
            @click.stop="upgradeTool(tool.toolType)"
            :disabled="gameStore.isToolLoading || !canUpgradeTool(tool)"
            class="px-3 py-2 text-sm rounded bg-blue-600/30 hover:bg-blue-600/40 text-blue-300 transition-all disabled:opacity-50"
            :title="getUpgradeCost(tool)"
          >
            升级
          </button>
          <button
            v-if="tool.currentDurability < tool.maxDurability"
            @click.stop="repairTool(tool.toolType)"
            :disabled="gameStore.isToolLoading || !canRepairTool(tool)"
            class="px-3 py-2 text-sm rounded bg-green-600/30 hover:bg-green-600/40 text-green-300 transition-all disabled:opacity-50"
            :title="getRepairCost(tool)"
          >
            修复
          </button>
        </div>
      </div>
    </div>

    <div 
      v-if="gameStore.equippedTool"
      class="mt-4 p-3 rounded-lg bg-amber-500/10 border border-amber-500/20"
    >
      <div class="flex items-center gap-2 text-sm">
        <span class="text-amber-400">✨</span>
        <span class="text-gray-300">
          当前装备: <span class="text-amber-400 font-semibold">{{ getToolName(gameStore.equippedTool.toolType) }}</span>
        </span>
      </div>
      <div class="text-xs text-gray-500 mt-1">
        挖掘效果: 矿物 +{{ Math.round((gameStore.equippedToolMultipliers?.mineralMultiplier - 1) * 100) || 0 }}% | 
        碎片 +{{ Math.round((gameStore.equippedToolMultipliers?.fragmentMultiplier - 1) * 100) || 0 }}% | 
        深度 +{{ Math.round((gameStore.equippedToolMultipliers?.depthMultiplier - 1) * 100) || 0 }}%
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useGameStore } from '@/stores/game'

const gameStore = useGameStore()

function getToolIcon(toolType) {
  const icons = {
    'METAL_DETECTOR': '🔍',
    'RELIC_RESONATOR': '📡',
    'DEEP_PROBE': '🔭'
  }
  return icons[toolType] || '🔧'
}

function getToolName(toolType) {
  const names = {
    'METAL_DETECTOR': '金属探测器',
    'RELIC_RESONATOR': '遗物共振器',
    'DEEP_PROBE': '深层探针'
  }
  return names[toolType] || '未知工具'
}

function getToolMultiplier(tool, type) {
  const baseMultipliers = {
    'METAL_DETECTOR': { mineral: [1.2, 1.4, 1.6, 1.8, 2.0], fragment: [1.0, 1.0, 1.0, 1.0, 1.0], depth: [1.0, 1.0, 1.0, 1.0, 1.0] },
    'RELIC_RESONATOR': { mineral: [1.0, 1.0, 1.0, 1.0, 1.0], fragment: [1.3, 1.6, 1.9, 2.2, 2.5], depth: [1.0, 1.0, 1.0, 1.0, 1.0] },
    'DEEP_PROBE': { mineral: [1.1, 1.2, 1.3, 1.4, 1.5], fragment: [1.1, 1.2, 1.3, 1.4, 1.5], depth: [1.5, 1.8, 2.0, 2.3, 2.5] }
  }
  
  const multipliers = baseMultipliers[tool.toolType] || baseMultipliers['METAL_DETECTOR']
  const levelIndex = Math.min(tool.level - 1, 4)
  
  return multipliers[type][levelIndex].toFixed(1)
}

function getUpgradeCost(tool) {
  const baseCost = 50 * tool.level
  return `升级需要 ${baseCost} 矿物`
}

function canUpgradeTool(tool) {
  const baseCost = 50 * tool.level
  return gameStore.gameState.mineralCount >= baseCost
}

function getRepairCost(tool) {
  const damage = tool.maxDurability - tool.currentDurability
  const cost = Math.ceil(damage * 0.5)
  return `修复需要 ${cost} 矿物`
}

function canRepairTool(tool) {
  const damage = tool.maxDurability - tool.currentDurability
  const cost = Math.ceil(damage * 0.5)
  return gameStore.gameState.mineralCount >= cost
}

function handleToolClick(tool) {
}

async function equipTool(toolType) {
  await gameStore.equipTool(toolType)
}

async function unequipTool(toolType) {
  await gameStore.equipTool(null)
}

async function upgradeTool(toolType) {
  await gameStore.upgradeTool(toolType)
}

async function repairTool(toolType) {
  await gameStore.repairTool(toolType)
}
</script>
