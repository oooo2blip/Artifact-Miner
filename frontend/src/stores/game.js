import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { gameApi } from '@/api'

export const useGameStore = defineStore('game', () => {
  const gameState = ref({
    mineralCount: 0,
    upgradeLevel: 1,
    totalDigs: 0,
    artifactsCollected: 0,
    upgradeCost: 10
  })

  const collectedArtifacts = ref([])
  const ongoingCollections = ref([])
  const lastDigResult = ref(null)
  const isDigging = ref(false)
  const isUpgrading = ref(false)
  const error = ref(null)
  const showNotification = ref(false)
  const notificationMessage = ref('')

  const canUpgrade = computed(() => {
    return gameState.value.mineralCount >= gameState.value.upgradeCost
  })

  const progressPercentage = computed(() => {
    return Math.min(100, (gameState.value.mineralCount / gameState.value.upgradeCost) * 100)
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
        upgradeCost: data.upgradeCost || 10
      }
      collectedArtifacts.value = data.collectedArtifacts || []
      ongoingCollections.value = data.ongoingCollections || []
      error.value = null
    } catch (err) {
      console.error('Failed to load game state:', err)
      error.value = '无法加载游戏状态，请确保后端服务已启动'
    }
  }

  async function dig() {
    if (isDigging.value) return
    
    isDigging.value = true
    error.value = null
    
    try {
      const response = await gameApi.dig()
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

  async function upgrade() {
    if (isUpgrading.value || !canUpgrade.value) return
    
    isUpgrading.value = true
    error.value = null
    
    try {
      const response = await gameApi.upgrade()
      const result = response.data
      
      if (result.success) {
        gameState.value.upgradeLevel = result.newLevel
        gameState.value.mineralCount -= gameState.value.upgradeCost
        gameState.value.upgradeCost = result.nextCost
        showNotificationMessage(result.message)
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

  return {
    gameState,
    collectedArtifacts,
    ongoingCollections,
    lastDigResult,
    isDigging,
    isUpgrading,
    error,
    showNotification,
    notificationMessage,
    canUpgrade,
    progressPercentage,
    loadGameState,
    dig,
    upgrade,
    showNotificationMessage,
    clearLastResult,
    getRarityColor,
    getRarityBgColor,
    getRarityName
  }
})
