<template>
  <div class="image-marker-editor">
    <div v-if="src && !imageError" class="marker-preview-wrap">
      <div
        ref="stageRef"
        class="marker-stage"
        :class="{ 'is-editing': isEditing }"
        @click="handleStageClick"
      >
        <img
          ref="imageRef"
          class="marker-image"
          :src="src"
          alt="图片预览"
          draggable="false"
          @load="handleImageLoad"
          @error="handleImageError"
        />
        <div v-if="imageReady" class="marker-layer">
          <button
            v-for="(point, index) in displayedMarkers"
            :key="`${index}-${point.x}-${point.y}`"
            class="marker-point"
            :class="{ 'is-selected': selectedIndex === index }"
            :style="markerStyle(point)"
            type="button"
            :aria-label="`第 ${index + 1} 个标点`"
            @click.stop="selectMarker(index)"
            @pointerdown.stop="startDrag(index, $event)"
          >
            {{ index + 1 }}
          </button>
        </div>
      </div>
    </div>

    <div v-else class="marker-empty">
      {{ imageError ? '图片加载失败' : '暂无图片' }}
    </div>

    <div v-if="editable && !readonly && src && imageReady" class="marker-toolbar">
      <template v-if="isEditing">
        <span class="marker-count">已标记 {{ draftMarkers.length }} 个</span>
        <el-button size="small" :disabled="!draftMarkers.length" @click="clearMarkers">
          清空
        </el-button>
        <el-button size="small" @click="cancelEditing">取消</el-button>
        <el-button size="small" type="primary" @click="confirmEditing">完成</el-button>
        <el-button
          v-if="selectedIndex !== null"
          size="small"
          type="danger"
          text
          @click="removeSelected"
        >
          删除选中
        </el-button>
      </template>
      <el-button v-else size="small" type="primary" @click="beginEditing">
        编辑标点
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, ref, watch } from 'vue'
import { ElMessageBox } from 'element-plus'

const COORDINATE_PRECISION = 4

const props = defineProps({
  src: {
    type: String,
    default: ''
  },
  markers: {
    type: Array,
    default: () => []
  },
  editable: {
    type: Boolean,
    default: false
  },
  readonly: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:markers', 'change'])

const imageRef = ref(null)
const stageRef = ref(null)
const imageReady = ref(false)
const imageError = ref(false)
const isEditing = ref(false)
const committedMarkers = ref([])
const draftMarkers = ref([])
const selectedIndex = ref(null)
const dragState = ref(null)

const displayedMarkers = computed(() => (isEditing.value ? draftMarkers.value : committedMarkers.value))

const clamp = (value) => Math.min(1, Math.max(0, value))

const roundCoordinate = (value) => {
  const factor = 10 ** COORDINATE_PRECISION
  return Math.round(clamp(value) * factor) / factor
}

const normalizePoint = (point) => {
  const x = Number(point?.x)
  const y = Number(point?.y)
  if (!Number.isFinite(x) || !Number.isFinite(y)) return null
  return {
    x: roundCoordinate(x),
    y: roundCoordinate(y)
  }
}

const normalizeMarkers = (markers) => {
  if (!Array.isArray(markers)) return []
  return markers.map(normalizePoint).filter(Boolean)
}

const cloneMarkers = (markers) => markers.map((point) => ({ ...point }))

const markerStyle = (point) => ({
  left: `${point.x * 100}%`,
  top: `${point.y * 100}%`
})

const pointFromEvent = (event) => {
  const image = imageRef.value
  if (!image) return null
  const rect = image.getBoundingClientRect()
  if (!rect.width || !rect.height) return null
  return normalizePoint({
    x: (event.clientX - rect.left) / rect.width,
    y: (event.clientY - rect.top) / rect.height
  })
}

const handleImageLoad = () => {
  imageReady.value = true
  imageError.value = false
}

const handleImageError = () => {
  imageReady.value = false
  imageError.value = true
}

const selectMarker = (index) => {
  if (!isEditing.value) return
  selectedIndex.value = index
}

const handleStageClick = (event) => {
  if (!isEditing.value || event.target !== stageRef.value?.querySelector('.marker-layer')) return
  const point = pointFromEvent(event)
  if (!point) return
  draftMarkers.value.push(point)
  selectedIndex.value = draftMarkers.value.length - 1
}

const startDrag = (index, event) => {
  if (!isEditing.value) return
  event.preventDefault()
  selectedIndex.value = index
  dragState.value = { index, pointerId: event.pointerId }
  window.addEventListener('pointermove', handlePointerMove)
  window.addEventListener('pointerup', stopDrag)
  window.addEventListener('pointercancel', stopDrag)
}

const handlePointerMove = (event) => {
  if (!dragState.value || event.pointerId !== dragState.value.pointerId) return
  const point = pointFromEvent(event)
  if (!point || !draftMarkers.value[dragState.value.index]) return
  draftMarkers.value[dragState.value.index] = point
}

const stopDrag = (event) => {
  if (dragState.value && event?.pointerId !== undefined && event.pointerId !== dragState.value.pointerId) return
  dragState.value = null
  window.removeEventListener('pointermove', handlePointerMove)
  window.removeEventListener('pointerup', stopDrag)
  window.removeEventListener('pointercancel', stopDrag)
}

const beginEditing = () => {
  draftMarkers.value = cloneMarkers(committedMarkers.value)
  selectedIndex.value = null
  isEditing.value = true
}

const cancelEditing = () => {
  stopDrag()
  draftMarkers.value = cloneMarkers(committedMarkers.value)
  selectedIndex.value = null
  isEditing.value = false
}

const confirmEditing = () => {
  const nextMarkers = normalizeMarkers(draftMarkers.value)
  committedMarkers.value = cloneMarkers(nextMarkers)
  emit('update:markers', cloneMarkers(nextMarkers))
  emit('change', cloneMarkers(nextMarkers))
  selectedIndex.value = null
  isEditing.value = false
}

const removeSelected = () => {
  if (selectedIndex.value === null) return
  draftMarkers.value.splice(selectedIndex.value, 1)
  selectedIndex.value = draftMarkers.value.length ? Math.min(selectedIndex.value, draftMarkers.value.length - 1) : null
}

const clearMarkers = async () => {
  try {
    await ElMessageBox.confirm('确认清空全部标点？', '提示', { type: 'warning' })
    draftMarkers.value = []
    selectedIndex.value = null
  } catch {
    // 用户取消确认时保留当前草稿。
  }
}

watch(
  () => props.markers,
  (value) => {
    const nextMarkers = normalizeMarkers(value)
    committedMarkers.value = nextMarkers
    if (!isEditing.value) draftMarkers.value = cloneMarkers(nextMarkers)
  },
  { immediate: true, deep: true }
)

watch(
  () => props.src,
  () => {
    imageReady.value = false
    imageError.value = false
    stopDrag()
    isEditing.value = false
    selectedIndex.value = null
  }
)

onBeforeUnmount(() => stopDrag())
</script>

<style scoped>
.image-marker-editor {
  width: 100%;
}

.marker-preview-wrap {
  display: flex;
  justify-content: center;
  width: 100%;
  max-height: 70vh;
  overflow: auto;
}

.marker-stage {
  position: relative;
  display: inline-block;
  max-width: 100%;
  line-height: 0;
}

.marker-image {
  display: block;
  max-width: 100%;
  max-height: 70vh;
  user-select: none;
}

.marker-layer {
  position: absolute;
  inset: 0;
}

.marker-stage.is-editing .marker-layer {
  cursor: crosshair;
}

.marker-point {
  position: absolute;
  width: 26px;
  height: 26px;
  padding: 0;
  border: 2px solid #fff;
  border-radius: 50%;
  background: #ea3156;
  color: #fff;
  font-size: 12px;
  line-height: 22px;
  text-align: center;
  transform: translate(-50%, -50%);
  cursor: grab;
  user-select: none;
  box-shadow: 0 1px 4px rgb(0 0 0 / 35%);
  touch-action: none;
}

.marker-point:active {
  cursor: grabbing;
}

.marker-point.is-selected {
  background: #409eff;
}

.marker-toolbar {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 8px;
  min-height: 32px;
  margin-top: 12px;
}

.marker-count {
  margin-right: auto;
  color: #606266;
  font-size: 13px;
}

.marker-empty {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 180px;
  color: #909399;
}
</style>
