<template>
  <div class="bg-underground-700/50 rounded-xl p-6 border border-underground-600/50">
    <div class="text-center">
      <div class="relative mb-6">
        <canvas
          ref="canvasRef"
          class="w-full h-48 rounded-lg bg-underground-800/50 border border-underground-600/30"
          :class="{ 'animate-dig-shake': isDigging }"
        ></canvas>
        
        <div 
          v-if="isDigging"
          class="absolute inset-0 flex items-center justify-center"
        >
          <div class="text-4xl animate-bounce">⛏️</div>
        </div>
      </div>

      <button
        @click="handleDig"
        :disabled="isDigging"
        class="relative group px-12 py-5 text-xl font-bold rounded-xl transition-all duration-300 disabled:opacity-50 disabled:cursor-not-allowed"
        :class="[
          isDigging 
            ? 'bg-underground-600 text-gray-400' 
            : 'bg-gradient-button hover:scale-105 active:scale-95 text-white shadow-lg hover:shadow-amber-500/30'
        ]"
      >
        <span class="flex items-center gap-3">
          <span class="text-2xl">{{ isDigging ? '⏳' : '⛏️' }}</span>
          <span>{{ isDigging ? '挖掘中...' : '开始挖掘' }}</span>
        </span>
        
        <div 
          v-if="!isDigging"
          class="absolute inset-0 rounded-xl ring-2 ring-amber-400/50 animate-ping opacity-50"
        ></div>
      </button>

      <div class="mt-4 text-sm text-gray-500">
        当前等级: <span class="text-amber-400 font-semibold">Lv.{{ gameStore.gameState.upgradeLevel }}</span>
        <span class="mx-2">|</span>
        稀有碎片概率已提升
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useGameStore } from '@/stores/game'

const gameStore = useGameStore()
const canvasRef = ref(null)
const isDigging = ref(false)
let animationId = null
let particles = []

class Particle {
  constructor(x, y) {
    this.x = x
    this.y = y
    this.vx = (Math.random() - 0.5) * 4
    this.vy = -Math.random() * 6 - 2
    this.gravity = 0.15
    this.life = 1
    this.decay = Math.random() * 0.02 + 0.01
    this.size = Math.random() * 4 + 2
    this.color = this.getRandomColor()
  }

  getRandomColor() {
    const colors = [
      'rgba(139, 69, 19, ',
      'rgba(160, 82, 45, ',
      'rgba(205, 133, 63, ',
      'rgba(101, 67, 33, ',
      'rgba(245, 158, 11, ',
    ]
    return colors[Math.floor(Math.random() * colors.length)]
  }

  update() {
    this.vy += this.gravity
    this.x += this.vx
    this.y += this.vy
    this.life -= this.decay
  }

  draw(ctx) {
    ctx.beginPath()
    ctx.arc(this.x, this.y, this.size, 0, Math.PI * 2)
    ctx.fillStyle = this.color + this.life + ')'
    ctx.fill()
  }

  isAlive() {
    return this.life > 0
  }
}

function initCanvas() {
  const canvas = canvasRef.value
  if (!canvas) return

  const rect = canvas.getBoundingClientRect()
  canvas.width = rect.width * window.devicePixelRatio
  canvas.height = rect.height * window.devicePixelRatio

  const ctx = canvas.getContext('2d')
  ctx.scale(window.devicePixelRatio, window.devicePixelRatio)

  drawBackground(ctx, rect.width, rect.height)
}

function drawBackground(ctx, width, height) {
  const gradient = ctx.createLinearGradient(0, 0, 0, height)
  gradient.addColorStop(0, '#1a1a25')
  gradient.addColorStop(0.5, '#252535')
  gradient.addColorStop(1, '#12121a')
  
  ctx.fillStyle = gradient
  ctx.fillRect(0, 0, width, height)

  for (let i = 0; i < 30; i++) {
    const x = Math.random() * width
    const y = Math.random() * height
    const size = Math.random() * 8 + 3
    const opacity = Math.random() * 0.3 + 0.1

    ctx.beginPath()
    ctx.arc(x, y, size, 0, Math.PI * 2)
    ctx.fillStyle = `rgba(139, 69, 19, ${opacity})`
    ctx.fill()
  }

  drawCaveTexture(ctx, width, height)
}

function drawCaveTexture(ctx, width, height) {
  for (let i = 0; i < 5; i++) {
    const x = Math.random() * width
    const y = Math.random() * height
    const radius = Math.random() * 60 + 30
    
    const gradient = ctx.createRadialGradient(x, y, 0, x, y, radius)
    gradient.addColorStop(0, 'rgba(245, 158, 11, 0.03)')
    gradient.addColorStop(1, 'rgba(245, 158, 11, 0)')
    
    ctx.fillStyle = gradient
    ctx.fillRect(x - radius, y - radius, radius * 2, radius * 2)
  }
}

function spawnParticles(x, y, count) {
  for (let i = 0; i < count; i++) {
    particles.push(new Particle(x + (Math.random() - 0.5) * 40, y))
  }
}

function animate() {
  const canvas = canvasRef.value
  if (!canvas) return

  const ctx = canvas.getContext('2d')
  const rect = canvas.getBoundingClientRect()

  ctx.clearRect(0, 0, rect.width, rect.height)
  drawBackground(ctx, rect.width, rect.height)

  particles = particles.filter(p => p.isAlive())
  particles.forEach(p => {
    p.update()
    p.draw(ctx)
  })

  if (isDigging.value) {
    const centerX = rect.width / 2
    const bottomY = rect.height - 20
    
    if (Math.random() > 0.3) {
      spawnParticles(centerX, bottomY, 3)
    }
  }

  animationId = requestAnimationFrame(animate)
}

async function handleDig() {
  if (isDigging.value) return

  isDigging.value = true

  try {
    await gameStore.dig()
  } catch (error) {
    console.error('Dig failed:', error)
  } finally {
    setTimeout(() => {
      isDigging.value = false
    }, 500)
  }
}

onMounted(() => {
  initCanvas()
  animate()

  window.addEventListener('resize', initCanvas)
})

onUnmounted(() => {
  if (animationId) {
    cancelAnimationFrame(animationId)
  }
  window.removeEventListener('resize', initCanvas)
})
</script>
