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
  
  dig() {
    return api.post('/dig')
  },
  
  upgrade() {
    return api.post('/upgrade')
  },
  
  getArtifacts() {
    return api.get('/artifacts')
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
