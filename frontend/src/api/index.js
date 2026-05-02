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
  }
}

export default api
