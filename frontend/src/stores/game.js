import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { gameApi } from '@/api'

export const useGameStore = defineStore('game', () => {
  const gameState = ref({
    mineralCount: 0,
    upgradeLevel: 1,
    totalDigs: 0,
    artifactsCollected: 0,
    upgradeCost: 10,
    currentStratum: 'SURFACE',
    efficiencyLevel: 1,
    rarityLevel: 1,
    stabilityLevel: 1
  })

  const collectedArtifacts = ref([])
  const ongoingCollections = ref([])
  const strata = ref([])
  const upgradeBranches = ref([])
  const lastDigResult = ref(null)
  const isDigging = ref(false)
  const isUpgrading = ref(false)
  const isUnlocking = ref(false)
  const error = ref(null)
  const showNotification = ref(false)
  const notificationMessage = ref('')
  const currentView = ref('main')
  const selectedDepth = ref('shallow')

  const digDepths = ref([
    { code: 'shallow', name: '浅层挖掘', description: '安全稳定，基础奖励', risk: '低', reward: '1.0x', icon: '🌿' },
    { code: 'medium', name: '中层挖掘', description: '中等风险，较好奖励', risk: '中', reward: '1.3x', icon: '⛏️' },
    { code: 'deep', name: '深层挖掘', description: '高风险，丰厚奖励', risk: '高', reward: '1.6x', icon: '🌀' }
  ])

  const canUpgrade = computed(() => {
    return gameState.value.mineralCount >= gameState.value.upgradeCost
  })

  const progressPercentage = computed(() => {
    return Math.min(100, (gameState.value.mineralCount / gameState.value.upgradeCost) * 100)
  })

  const currentStratumInfo = computed(() => {
    return strata.value.find(s => s.code === gameState.value.currentStratum) || strata.value[0]
  })

  const codexData = ref({
    allArtifacts: [],
    collectedIds: [],
    totalCount: 0,
    collectedCount: 0,
    completionRate: 0
  })

  async function loadGameState() {
    try {
      const response = await gameApi.getState()
      const data = response.data
      gameState.value = {
        mineralCount: data.mineralCount || 0,
        upgradeLevel: data.upgradeLevel || 1,
        totalDigs: data.totalDigs || 0,
        artifactsCollected: data.artifactsCollected || 0,
        currentStratum: data.currentStratum || 'SURFACE',
        efficiencyLevel: data.efficiencyLevel || 1,
        rarityLevel: data.rarityLevel || 1,
        stabilityLevel: data.stabilityLevel || 1,
        upgradeCost: data.upgradeCost || 10
      }
      collectedArtifacts.value = data.collectedArtifacts || []
      ongoingCollections.value = data.ongoingCollections || []
      strata.value = data.strata || []
      upgradeBranches.value = data.upgradeBranches || []
      error.value = null
    } catch (err) {
      console.error('Failed to load game state:', err)
      error.value = '无法加载游戏状态，请确保后端服务已启动'
    }
  }

  async function loadCodex() {
    try {
      const response = await gameApi.getArtifactCodex()
      codexData.value = response.data
    } catch (err) {
      console.error('Failed to load codex:', err)
    }
  }

  async function dig() {
    if (isDigging.value) return
    
    isDigging.value = true
    error.value = null
    
    try {
      const response = await gameApi.dig(selectedDepth.value)
      lastDigResult.value = response.data
      
      await loadGameState()
      
      if (response.data.message) {
        showNotificationMessage(response.data.message)
      }
      
      return lastDigResult.value
    } catch (err) {
      console.error('Dig failed:', err)
      error.value = '挖掘失败，请稍后重试'
      throw err
    } finally {
      isDigging.value = false
    }
  }

  async function upgrade(type) {
    if (isUpgrading.value) return
    
    isUpgrading.value = true
    error.value = null
    
    try {
      const response = await gameApi.upgrade(type)
      const result = response.data
      
      if (result.success) {
        showNotificationMessage(result.message)
        await loadGameState()
      } else {
        error.value = result.message
        showNotificationMessage(result.message)
      }
      
      return result
    } catch (err) {
      console.error('Upgrade failed:', err)
      error.value = '升级失败，请稍后重试'
      throw err
    } finally {
      isUpgrading.value = false
    }
  }

  async function unlockStratum(code) {
    if (isUnlocking.value) return
    
    isUnlocking.value = true
    error.value = null
    
    try {
      const response = await gameApi.unlockStratum(code)
      const result = response.data
      
      if (result.success) {
        showNotificationMessage(result.message)
        await loadGameState()
      } else {
        error.value = result.message
        showNotificationMessage(result.message)
      }
      
      return result
    } catch (err) {
      console.error('Unlock stratum failed:', err)
      error.value = '解锁地层失败，请稍后重试'
      throw err
    } finally {
      isUnlocking.value = false
    }
  }

  async function selectStratum(code) {
    const stratum = strata.value.find(s => s.code === code)
    if (!stratum || stratum.isLocked) {
      error.value = '该地层尚未解锁'
      return { success: false, message: '该地层尚未解锁' }
    }
    
    try {
      const response = await gameApi.selectStratum(code)
      const result = response.data
      
      if (result.success) {
        gameState.value.currentStratum = code
        showNotificationMessage(result.message)
      }
      
      return result
    } catch (err) {
      console.error('Select stratum failed:', err)
      error.value = '切换地层失败，请稍后重试'
      throw err
    }
  }

  function showNotificationMessage(message) {
    notificationMessage.value = message
    showNotification.value = true
    setTimeout(() => {
      showNotification.value = false
    }, 3000)
  }

  function clearLastResult() {
    lastDigResult.value = null
  }

  function setView(view) {
    currentView.value = view
    if (view === 'codex') {
      loadCodex()
    }
  }

  function setDepth(depth) {
    selectedDepth.value = depth
  }

  function getRarityColor(rarity) {
    const colors = {
      'COMMON': 'text-gray-400',
      'UNCOMMON': 'text-green-400',
      'RARE': 'text-blue-400',
      'EPIC': 'text-purple-400',
      'LEGENDARY': 'text-amber-400'
    }
    return colors[rarity] || 'text-gray-400'
  }

  function getRarityBgColor(rarity) {
    const colors = {
      'COMMON': 'bg-gray-500/20',
      'UNCOMMON': 'bg-green-500/20',
      'RARE': 'bg-blue-500/20',
      'EPIC': 'bg-purple-500/20',
      'LEGENDARY': 'bg-amber-500/20'
    }
    return colors[rarity] || 'bg-gray-500/20'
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

  function getRarityName(rarity) {
    const names = {
      'COMMON': '普通',
      'UNCOMMON': '稀有',
      'RARE': '珍贵',
      'EPIC': '史诗',
      'LEGENDARY': '传说'
    }
    return names[rarity] || '普通'
  }

  function getStratumColor(code) {
    const colors = {
      'SURFACE': 'text-emerald-400',
      'NORMAL': 'text-amber-400',
      'ANCIENT': 'text-cyan-400',
      'ABYSS': 'text-rose-400'
    }
    return colors[code] || 'text-gray-400'
  }

  function getStratumBgColor(code) {
    const colors = {
      'SURFACE': 'bg-emerald-500/20',
      'NORMAL': 'bg-amber-500/20',
      'ANCIENT': 'bg-cyan-500/20',
      'ABYSS': 'bg-rose-500/20'
    }
    return colors[code] || 'bg-gray-500/20'
  }

  function getStratumBorderClass(code) {
    const classes = {
      'SURFACE': 'border-emerald-500/40',
      'NORMAL': 'border-amber-500/40',
      'ANCIENT': 'border-cyan-500/40',
      'ABYSS': 'border-rose-500/40'
    }
    return classes[code] || 'border-gray-500/40'
  }

  function getEventTypeColor(type) {
    const colors = {
      'CAVE_COLLAPSE': 'text-red-400',
      'ANCIENT_ECHO': 'text-cyan-400',
      'RARE_RELIC_FIND': 'text-amber-400',
      'GEODE_DISCOVERY': 'text-blue-400',
      'FOSSIL_CLUSTER': 'text-orange-400',
      'TIME_RIFT': 'text-purple-400'
    }
    return colors[type] || 'text-gray-400'
  }

  function getEventIcon(type) {
    const icons = {
      'CAVE_COLLAPSE': '💥',
      'ANCIENT_ECHO': '✨',
      'RARE_RELIC_FIND': '🏺',
      'GEODE_DISCOVERY': '💎',
      'FOSSIL_CLUSTER': '🦴',
      'TIME_RIFT': '🌀'
    }
    return icons[type] || '❓'
  }

  return {
    gameState,
    collectedArtifacts,
    ongoingCollections,
    strata,
    upgradeBranches,
    lastDigResult,
    isDigging,
    isUpgrading,
    isUnlocking,
    error,
    showNotification,
    notificationMessage,
    currentView,
    selectedDepth,
    digDepths,
    codexData,
    canUpgrade,
    progressPercentage,
    currentStratumInfo,
    loadGameState,
    loadCodex,
    dig,
    upgrade,
    unlockStratum,
    selectStratum,
    showNotificationMessage,
    clearLastResult,
    setView,
    setDepth,
    getRarityColor,
    getRarityBgColor,
    getRarityBorderClass,
    getRarityName,
    getStratumColor,
    getStratumBgColor,
    getStratumBorderClass,
    getEventTypeColor,
    getEventIcon
  }
})
