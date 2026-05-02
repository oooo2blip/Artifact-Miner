import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

export const gameApi = {
  getState() {
    return api.get('/state')
  },
  
  dig(depth = 'shallow') {
    return api.post(`/dig?depth=${depth}`)
  },
  
  upgrade(type) {
    return api.post(`/upgrade?type=${type}`)
  },
  
  getUpgrades() {
    return api.get('/upgrades')
  },
  
  getStrata() {
    return api.get('/strata')
  },
  
  unlockStratum(code) {
    return api.post(`/strata/unlock?code=${code}`)
  },
  
  selectStratum(code) {
    return api.post(`/strata/select?code=${code}`)
  },
  
  getArtifacts() {
    return api.get('/artifacts')
  },
  
  getArtifactCodex() {
    return api.get('/artifacts/codex')
  },
  
  getCollectedArtifacts() {
    return api.get('/collected')
  },
  
  getOngoingCollections() {
    return api.get('/ongoing')
  },
  
  resetGame() {
    return api.delete('/reset')
  },

  getTools() {
    return api.get('/tools')
  },
  
  unlockTool(type) {
    return api.post(`/tools/unlock?type=${type}`)
  },
  
  equipTool(type) {
    return api.post(`/tools/equip?type=${type}`)
  },
  
  upgradeTool(type) {
    return api.post(`/tools/upgrade?type=${type}`)
  },
  
  repairTool(type) {
    return api.post(`/tools/repair?type=${type}`)
  },

  explore(x, y, depthLevel = 1) {
    return api.post(`/explore?x=${x}&y=${y}&depthLevel=${depthLevel}`)
  },
  
  minePosition(x, y, depthLevel = 1) {
    return api.post(`/explore/mine?x=${x}&y=${y}&depthLevel=${depthLevel}`)
  },
  
  getExplorationStatus(depthLevel = 1) {
    return api.get(`/explore/status?depthLevel=${depthLevel}`)
  },
  
  getExploredTiles(depthLevel = 1) {
    return api.get(`/explore/tiles?depthLevel=${depthLevel}`)
  },

  attemptCombination(artifactIds) {
    return api.post('/combinations/attempt', artifactIds)
  },
  
  getCombinationRules(includeHidden = false) {
    return api.get(`/combinations/rules?includeHidden=${includeHidden}`)
  },
  
  getRulesForArtifact(artifactId) {
    return api.get(`/combinations/rules/for-artifact?artifactId=${artifactId}`)
  },
  
  getCombinationHistory() {
    return api.get('/combinations/history')
  },

  getClues() {
    return api.get('/clues')
  },
  
  getClueSummary() {
    return api.get('/clues/summary')
  },
  
  checkClues() {
    return api.post('/clues/check')
  }
}

export default api
