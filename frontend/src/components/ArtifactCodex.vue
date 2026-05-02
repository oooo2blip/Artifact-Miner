<template>
  <div class="fixed inset-0 z-50 flex items-center justify-center p-4">
    <div class="absolute inset-0 bg-black/80 backdrop-blur-sm" @click="closeCodex"></div>
    
    <div class="relative w-full max-w-5xl max-h-[90vh] bg-underground-800/95 rounded-2xl border border-underground-600/50 shadow-2xl overflow-hidden">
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
      
      <div class="flex border-b border-underground-600/30">
        <button
          @click="activeTab = 'artifacts'"
          class="px-6 py-3 text-sm font-medium transition-all"
          :class="activeTab === 'artifacts' ? 'text-amber-400 border-b-2 border-amber-400' : 'text-gray-400 hover:text-gray-300'"
        >
          遗物列表
        </button>
        <button
          @click="activeTab = 'combinations'"
          class="px-6 py-3 text-sm font-medium transition-all"
          :class="activeTab === 'combinations' ? 'text-purple-400 border-b-2 border-purple-400' : 'text-gray-400 hover:text-gray-300'"
        >
          组合关系
          <span 
            v-if="discoveredCombinations.length > 0"
            class="ml-2 text-xs px-1.5 py-0.5 rounded bg-purple-500/20 text-purple-300"
          >
            {{ discoveredCombinations.length }}
          </span>
        </button>
      </div>
      
      <div class="p-6 overflow-y-auto max-h-[calc(90vh-240px)]">
        
        <div v-if="activeTab === 'artifacts'">
          <div v-if="gameStore.codexData.allArtifacts.length === 0" class="text-center py-12">
            <div class="text-4xl mb-4">🔍</div>
            <div class="text-gray-400">正在加载图鉴数据...</div>
          </div>
          
          <div v-else class="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-4">
            <div 
              v-for="artifact in gameStore.codexData.allArtifacts" 
              :key="artifact.id"
              class="relative group"
              @click="selectArtifact(artifact)"
            >
              <div 
                class="p-4 rounded-xl border transition-all duration-300 cursor-pointer"
                :class="[
                  getArtifactCardClass(artifact.id, artifact.rarity),
                  selectedArtifact?.id === artifact.id ? 'ring-2 ring-amber-400/50' : ''
                ]"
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
                
                <div v-if="hasCombinations(artifact.id)" class="mt-2">
                  <div class="flex items-center justify-center gap-1 text-xs text-purple-400">
                    <span>🔗</span>
                    <span>可组合</span>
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
        
        <div v-else-if="activeTab === 'combinations'">
          <div 
            v-if="gameStore.combinationRules.length === 0"
            class="text-center py-12"
          >
            <div class="text-4xl mb-4">🔮</div>
            <div class="text-gray-400">暂无发现的组合规则</div>
            <div class="text-sm text-gray-500 mt-1">收集更多遗物来发现组合可能</div>
          </div>
          
          <div 
            v-else
            class="space-y-4"
          >
            <div
              v-for="(rule, index) in discoveredCombinations"
              :key="rule.id || index"
              class="p-4 rounded-xl bg-purple-600/10 border border-purple-500/20"
            >
              <div class="flex items-center justify-between mb-3">
                <div class="flex items-center gap-2">
                  <span class="text-xl">🔮</span>
                  <span class="font-semibold text-purple-200">
                    {{ rule.ruleName || '未知组合' }}
                  </span>
                  <span 
                    v-if="rule.isHidden"
                    class="text-xs px-2 py-0.5 rounded bg-amber-500/20 text-amber-300"
                  >
                    隐藏遗物
                  </span>
                </div>
                <button
                  v-if="canAttemptCombination(rule)"
                  @click="attemptCombination(rule)"
                  :disabled="gameStore.isCombining"
                  class="px-3 py-1.5 text-sm rounded bg-purple-600/30 hover:bg-purple-600/40 text-purple-300 transition-all disabled:opacity-50"
                >
                  尝试组合
                </button>
              </div>
              
              <div 
                v-if="rule.description"
                class="text-sm text-gray-400 mb-3"
              >
                {{ rule.description }}
              </div>
              
              <div class="flex items-center gap-4">
                <div class="flex items-center gap-2">
                  <div 
                    v-for="(input, inputIndex) in getRuleInputs(rule)"
                    :key="inputIndex"
                    class="flex items-center gap-1"
                  >
                    <div 
                      v-if="input.artifact"
                      class="w-10 h-10 rounded-lg flex items-center justify-center text-xl"
                      :class="[
                        isCollected(input.artifact.id) ? gameStore.getRarityBgColor(input.artifact.rarity) : 'bg-gray-700/30',
                        isCollected(input.artifact.id) ? '' : 'opacity-50'
                      ]"
                      :title="isCollected(input.artifact.id) ? input.artifact.name : '未知遗物'"
                    >
                      🏺
                    </div>
                    <div 
                      v-else
                      class="w-10 h-10 rounded-lg bg-gray-700/30 flex items-center justify-center text-xl opacity-50"
                    >
                      ❓
                    </div>
                    <span 
                      v-if="inputIndex < getRuleInputs(rule).length - 1"
                      class="text-gray-500"
                    >
                      +
                    </span>
                  </div>
                </div>
                
                <div class="text-2xl text-purple-400">
                  →
                </div>
                
                <div class="flex items-center gap-2">
                  <div 
                    v-if="rule.outputArtifact"
                    class="w-12 h-12 rounded-lg flex items-center justify-center text-2xl"
                    :class="[
                      isCollected(rule.outputArtifact.id) ? gameStore.getRarityBgColor(rule.outputArtifact.rarity) : 'bg-purple-600/20',
                      'border border-purple-500/30'
                    ]"
                    :title="isCollected(rule.outputArtifact.id) ? rule.outputArtifact.name : '未知遗物'"
                  >
                    <span :class="isCollected(rule.outputArtifact.id) ? '' : 'opacity-50'">✨</span>
                  </div>
                  <div>
                    <div 
                      class="text-sm font-semibold"
                      :class="isCollected(rule.outputArtifact?.id) ? gameStore.getRarityColor(rule.outputArtifact.rarity) : 'text-gray-500'"
                    >
                      {{ isCollected(rule.outputArtifact?.id) ? rule.outputArtifact.name : '???' }}
                    </div>
                    <div class="text-xs text-gray-500">
                      {{ isCollected(rule.outputArtifact?.id) ? gameStore.getRarityName(rule.outputArtifact.rarity) : '未知稀有度' }}
                    </div>
                  </div>
                </div>
              </div>
              
              <div 
                v-if="rule.input1Artifact || rule.input2Artifact || rule.input3Artifact"
                class="mt-3 pt-3 border-t border-purple-500/10"
              >
                <div class="text-xs text-gray-500">
                  收集进度: 
                  <span :class="getCollectedCountForRule(rule) >= getRequiredCountForRule(rule) ? 'text-green-400' : 'text-gray-400'">
                    {{ getCollectedCountForRule(rule) }}
                  </span>
                  /{{ getRequiredCountForRule(rule) }} 遗物已收集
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
import { computed, ref } from 'vue'

const gameStore = useGameStore()

const emit = defineEmits(['close'])

const activeTab = ref('artifacts')
const selectedArtifact = ref(null)

const completionPercent = computed(() => {
  if (gameStore.codexData.totalCount === 0) return 0
  return Math.round((gameStore.codexData.collectedCount / gameStore.codexData.totalCount) * 100)
})

const discoveredCombinations = computed(() => {
  return gameStore.combinationRules.filter(rule => {
    return !rule.isHidden || 
           (rule.input1Artifact && isCollected(rule.input1Artifact.id)) ||
           (rule.input2Artifact && isCollected(rule.input2Artifact.id)) ||
           (rule.input3Artifact && isCollected(rule.input3Artifact.id))
  })
})

function isCollected(artifactId) {
  if (!artifactId) return false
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

function selectArtifact(artifact) {
  selectedArtifact.value = artifact
}

function hasCombinations(artifactId) {
  if (!artifactId) return false
  return gameStore.combinationRules.some(rule => {
    return (rule.input1Artifact?.id === artifactId) ||
           (rule.input2Artifact?.id === artifactId) ||
           (rule.input3Artifact?.id === artifactId)
  })
}

function getRuleInputs(rule) {
  const inputs = []
  if (rule.input1Artifact) inputs.push({ artifact: rule.input1Artifact, count: rule.input1Count || 1 })
  if (rule.input2Artifact) inputs.push({ artifact: rule.input2Artifact, count: rule.input2Count || 1 })
  if (rule.input3Artifact) inputs.push({ artifact: rule.input3Artifact, count: rule.input3Count || 1 })
  return inputs
}

function getCollectedCountForRule(rule) {
  let count = 0
  if (rule.input1Artifact && isCollected(rule.input1Artifact.id)) count++
  if (rule.input2Artifact && isCollected(rule.input2Artifact.id)) count++
  if (rule.input3Artifact && isCollected(rule.input3Artifact.id)) count++
  return count
}

function getRequiredCountForRule(rule) {
  let count = 0
  if (rule.input1Artifact) count++
  if (rule.input2Artifact) count++
  if (rule.input3Artifact) count++
  return count
}

function canAttemptCombination(rule) {
  if (!rule.input1Artifact) return false
  if (!isCollected(rule.input1Artifact.id)) return false
  if (rule.input2Artifact && !isCollected(rule.input2Artifact.id)) return false
  if (rule.input3Artifact && !isCollected(rule.input3Artifact.id)) return false
  return true
}

async function attemptCombination(rule) {
  const artifactIds = []
  if (rule.input1Artifact) artifactIds.push(rule.input1Artifact.id)
  if (rule.input2Artifact) artifactIds.push(rule.input2Artifact.id)
  if (rule.input3Artifact) artifactIds.push(rule.input3Artifact.id)
  
  await gameStore.attemptCombination(artifactIds)
}

function closeCodex() {
  emit('close')
}
</script>
