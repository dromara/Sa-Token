<!--
  文档页主题抽屉：从右侧滑出。
  色板结构、尺寸、圆角曲线按 dsh-theme-palette 原样搬过来。
  点色块后的换肤由 water-change-theme.js 处理。
-->
<template>
  <Teleport to="body">
    <div class="st-theme-drawer-root" :class="{ open, ready: drawerReady }" :aria-hidden="!open" :inert="!open">
      <div class="st-theme-drawer-mask" @click="emit('close')"></div>
      <aside
        class="st-theme-drawer"
        role="dialog"
        aria-modal="true"
        aria-labelledby="st-theme-drawer-title"
      >
        <div class="st-theme-drawer-head">
          <h2 id="st-theme-drawer-title" class="st-theme-title">主题配色</h2>
          <button type="button" class="st-theme-drawer-close" aria-label="关闭主题配色面板" title="关闭主题配色面板" @click="emit('close')">
            <svg viewBox="0 0 16 16" width="14" height="14" aria-hidden="true">
              <path d="m4 4 8 8M12 4l-8 8" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" />
            </svg>
          </button>
        </div>
        <div class="st-theme-drawer-body">
          <div class="st-theme-section" role="group" aria-labelledby="st-theme-bg-label">
            <span id="st-theme-bg-label" class="st-theme-section-label">网页背景色</span>
            <div class="st-theme-grid">
              <button
                v-for="item in lightColors"
                :key="item.color"
                type="button"
                class="st-theme-swatch"
                :data-st-light="item.color"
                :data-st-name="item.title"
                :aria-label="item.title"
              >
                <span class="st-theme-swatch-color" :style="{ backgroundColor: item.color }" aria-hidden="true"></span>
                <span class="st-theme-tip" aria-hidden="true">{{ item.title }}</span>
              </button>
              <button
                v-for="item in darkThemes"
                :key="item.id"
                type="button"
                class="st-theme-swatch"
                :data-st-dark="item.id"
                :data-st-name="item.title"
                :aria-label="item.title"
              >
                <span class="st-theme-swatch-color" :style="{ backgroundColor: item.color }" aria-hidden="true">
                  <span class="st-theme-swatch-dot" :style="{ backgroundColor: item.accent }"></span>
                </span>
                <span class="st-theme-tip" aria-hidden="true">{{ item.title }}</span>
              </button>
            </div>
          </div>
        </div>
      </aside>
    </div>
  </Teleport>
</template>

<script setup lang="ts">
import { onMounted, onUnmounted, ref, watch } from 'vue'

const props = defineProps<{ open: boolean }>()
const emit = defineEmits<{ close: [] }>()
const drawerReady = ref(false)

const lightColors = [
  { color: '#ffffff', title: '纯白' },
  { color: '#f5f5f5', title: '浅灰' },
  { color: '#f5e5f5', title: '淡粉' },
  { color: '#f1fafa', title: '薄荷白' },
  { color: '#f5f5d5', title: '奶油黄' },
  { color: '#e8e8ff', title: '淡紫' },
  { color: '#f0f9eb', title: '浅绿' },
  { color: '#d5f5f5', title: '浅青' },
  { color: '#ebe5dd', title: '暖米' },
  { color: '#e8f4ff', title: '浅蓝' }
]

const darkThemes = [
  { color: '#1e1e1e', id: 'vscode-dark', title: 'VS Code Dark+', accent: '#007acc' },
  { color: '#2b2b2b', id: 'darcula', title: 'JetBrains Darcula', accent: '#cc7832' },
  { color: '#282c34', id: 'one-dark', title: 'Atom One Dark', accent: '#61afef' },
  { color: '#282a36', id: 'dracula', title: 'Dracula', accent: '#bd93f9' },
  { color: '#1a1b26', id: 'tokyo-night', title: 'Tokyo Night', accent: '#7aa2f7' }
]

function onKey(e: KeyboardEvent) {
  if (e.key === 'Escape' && props.open) emit('close')
}

function setDrawerOpen(open: boolean) {
  const header = document.querySelector('.doc-header') as HTMLElement | null
  if (open) {
    const gap = window.innerWidth - document.documentElement.clientWidth
    document.body.classList.add('st-theme-drawer-open')
    if (gap > 0) {
      document.body.style.paddingRight = gap + 'px'
      document.documentElement.style.setProperty('--st-scrollbar-gap', gap + 'px')
      if (header) header.style.paddingRight = gap + 'px'
    }
    return
  }
  document.body.classList.remove('st-theme-drawer-open')
  document.body.style.paddingRight = ''
  document.documentElement.style.removeProperty('--st-scrollbar-gap')
  if (header) header.style.paddingRight = ''
}

let unlockTimer = 0

function unlockPageScroll(e?: TransitionEvent) {
  if (e && e.propertyName && e.propertyName !== 'transform') return
  window.clearTimeout(unlockTimer)
  if (!props.open) setDrawerOpen(false)
}

watch(
  () => props.open,
  (open) => {
    window.clearTimeout(unlockTimer)
    if (open) {
      setDrawerOpen(true)
      return
    }
    const drawer = document.querySelector('.st-theme-drawer')
    drawer?.addEventListener('transitionend', unlockPageScroll, { once: true })
    unlockTimer = window.setTimeout(unlockPageScroll, 320)
  }
)

onMounted(() => {
  window.addEventListener('keydown', onKey)
  requestAnimationFrame(() => {
    drawerReady.value = true
  })
})
onUnmounted(() => {
  window.removeEventListener('keydown', onKey)
  window.clearTimeout(unlockTimer)
  document.querySelector('.st-theme-drawer')?.removeEventListener('transitionend', unlockPageScroll)
  setDrawerOpen(false)
})
</script>
