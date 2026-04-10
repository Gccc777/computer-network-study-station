<template>
  <div class="knowledge-graph-container">
    <!-- 工具栏 -->
    <div class="graph-toolbar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索知识点..."
        prefix-icon="Search"
        clearable
        style="width: 200px"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="selectedModule" placeholder="筛选章节" clearable @change="handleModuleChange" style="width: 180px">
        <el-option label="全部章节（点击可进入）" value="" />
        <el-option
          v-for="chapter in chapterOptions"
          :key="chapter.value"
          :label="chapter.label"
          :value="chapter.value"
        />
      </el-select>
      <el-button v-if="selectedModule" @click="backToOverview" :icon="Back">返回总览</el-button>
      <el-button-group>
        <el-button @click="zoomIn" :icon="ZoomIn">放大</el-button>
        <el-button @click="zoomOut" :icon="ZoomOut">缩小</el-button>
        <el-button @click="fitGraph" :icon="FullScreen">适应</el-button>
      </el-button-group>
      <el-button type="primary" @click="showPathDialog = true" :icon="Guide">
        生成学习路径
      </el-button>
    </div>

    <!-- 图谱容器 -->
    <div class="graph-wrapper">
      <div ref="graphContainer" class="graph-canvas"></div>
      
      <!-- 加载状态 -->
      <div v-if="loading" class="loading-overlay">
        <el-icon class="is-loading" :size="40"><Loading /></el-icon>
        <span>加载中...</span>
      </div>
    </div>

    <!-- 节点详情面板 -->
    <transition name="slide">
      <div v-if="selectedNode" class="node-detail-panel">
        <div class="panel-header">
          <h3>{{ selectedNode.label || selectedNode.title }}</h3>
          <el-button text @click="closeNodeDetail">
            <el-icon><Close /></el-icon>
          </el-button>
        </div>
        <div class="panel-content">
          <el-descriptions :column="1" border>
            <el-descriptions-item label="节点ID">{{ selectedNode.id || selectedNode.nodeId }}</el-descriptions-item>
            <el-descriptions-item label="类型">
              <el-tag>{{ getNodeTypeName(selectedNode.nodeType) }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="模块">
              <el-tag type="info">{{ getModuleName(selectedNode.moduleType) }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="难度">
              <el-tag :type="getDifficultyType(selectedNode.difficulty)">
                {{ getDifficultyName(selectedNode.difficulty) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="预计时间">
              {{ selectedNode.estimatedTime || 0 }} 分钟
            </el-descriptions-item>
            <el-descriptions-item label="学习进度">
              <el-progress 
                :percentage="selectedNode.progress || 0" 
                :status="selectedNode.completed ? 'success' : ''"
              />
            </el-descriptions-item>
            <el-descriptions-item v-if="selectedNode.weakArea" label="章节掌握">
              <el-tag type="danger">
                薄弱项{{ selectedNode.weakScore !== null && selectedNode.weakScore !== undefined ? `（最近得分 ${selectedNode.weakScore}）` : '' }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>
          <el-alert
            v-if="selectedNode.weakArea"
            title="该章节阶段测试正确率未达60%，建议先回看本章教材再继续练习。"
            type="warning"
            :closable="false"
            show-icon
            style="margin-top: 12px"
          />
          <div class="description-section" v-if="selectedNode.description">
            <h4>描述</h4>
            <p>{{ selectedNode.description }}</p>
          </div>
          <div class="action-buttons">
            <el-button type="primary" @click="startLearning">开始学习</el-button>
            <el-button @click="highlightPrerequisites">显示前置知识</el-button>
            <el-button @click="highlightRelated">显示相关知识</el-button>
          </div>
        </div>
      </div>
    </transition>

    <!-- 学习路径面板 -->
    <transition name="slide-left">
      <div v-if="learningPath" class="learning-path-panel">
        <div class="panel-header">
          <h3>推荐学习路径</h3>
          <el-button text @click="closeLearningPath">
            <el-icon><Close /></el-icon>
          </el-button>
        </div>
        <div class="panel-content">
          <div class="path-info">
            <el-statistic title="节点数量" :value="learningPath.nodeCount" />
            <el-statistic title="预计时间" :value="learningPath.totalEstimatedTime" suffix="分钟" />
          </div>
          <el-timeline>
            <el-timeline-item
              v-for="node in learningPath.pathNodes"
              :key="node.nodeId"
              :type="node.completed ? 'success' : (node.isTarget ? 'primary' : '')"
              :hollow="!node.completed"
            >
              <div class="path-node" @click="focusNode(node.nodeId)">
                <div class="node-title">
                  {{ node.orderInPath }}. {{ node.title }}
                  <el-tag v-if="node.isTarget" size="small" type="warning">目标</el-tag>
                </div>
                <div class="node-meta">
                  <span>{{ getDifficultyName(node.difficulty) }}</span>
                  <span>{{ node.estimatedTime }}分钟</span>
                </div>
                <el-progress 
                  :percentage="node.progress" 
                  :status="node.completed ? 'success' : ''"
                  :stroke-width="4"
                />
              </div>
            </el-timeline-item>
          </el-timeline>
        </div>
      </div>
    </transition>

    <!-- 生成学习路径对话框 -->
    <el-dialog v-model="showPathDialog" title="生成学习路径" width="500px">
      <el-form>
        <el-form-item label="选择目标知识点">
          <el-select
            v-model="targetNodes"
            multiple
            filterable
            placeholder="请选择目标知识点"
            style="width: 100%"
          >
            <el-option
              v-for="node in availableNodes"
              :key="node.id"
              :label="node.label"
              :value="node.id"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPathDialog = false">取消</el-button>
        <el-button type="primary" @click="generatePath" :loading="loading">
          生成路径
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { useKnowledgeGraphStore } from '@/stores/knowledgeGraph'
import { ElMessage } from 'element-plus'
import api from '@/utils/api'
import { 
  Search, ZoomIn, ZoomOut, FullScreen, Close, Loading, Guide, Back 
} from '@element-plus/icons-vue'
import cytoscape from 'cytoscape'

const props = defineProps({
  courseId: {
    type: String,
    required: true
  }
})

const emit = defineEmits(['node-click', 'start-learning'])

const router = useRouter()
const store = useKnowledgeGraphStore()

// Refs
const graphContainer = ref(null)
const searchKeyword = ref('')
const selectedModule = ref('')
const showPathDialog = ref(false)
const targetNodes = ref([])
const chapterOptions = ref([])
const weakChapterMap = ref({})
let cy = null

// Computed
const loading = computed(() => store.loading)
const selectedNode = computed(() => store.selectedNode)
const learningPath = computed(() => store.learningPath)
const availableNodes = computed(() => store.nodes.filter(n => !n.completed))

// Cytoscape样式配置
const cytoscapeStyle = [
  {
    selector: 'node',
    style: {
      'background-color': '#409EFF',
      'label': 'data(label)',
      'text-valign': 'bottom',
      'text-halign': 'center',
      'font-size': '12px',
      'text-margin-y': '8px',
      'width': '40px',
      'height': '40px',
      'border-width': '2px',
      'border-color': '#fff'
    }
  },
  {
    selector: 'node[nodeType="CHAPTER"]',
    style: {
      'background-color': '#E6A23C',
      'width': '50px',
      'height': '50px'
    }
  },
  {
    selector: 'node[nodeType="TOPIC"]',
    style: {
      'background-color': '#67C23A'
    }
  },
  {
    selector: 'node[nodeType="CONCEPT"]',
    style: {
      'background-color': '#409EFF'
    }
  },
  {
    selector: 'node[nodeType="SKILL"]',
    style: {
      'background-color': '#F56C6C'
    }
  },
  {
    selector: 'node[completed]',
    style: {
      'background-color': '#67C23A',
      'border-color': '#67C23A'
    }
  },
  {
    selector: 'node:selected',
    style: {
      'border-width': '4px',
      'border-color': '#F56C6C'
    }
  },
  {
    selector: 'node.highlighted',
    style: {
      'background-color': '#F56C6C',
      'border-color': '#F56C6C'
    }
  },
  {
    selector: 'node.path-node',
    style: {
      'background-color': '#E6A23C',
      'border-color': '#E6A23C',
      'border-width': '3px'
    }
  },
  {
    selector: 'node.weak-node',
    style: {
      'background-color': '#F56C6C',
      'border-color': '#F56C6C',
      'border-width': '4px'
    }
  },
  {
    selector: 'edge',
    style: {
      'width': 2,
      'line-color': '#ddd',
      'curve-style': 'bezier'
    }
  },
  {
    selector: 'edge[type="PREREQUISITE"]',
    style: {
      'line-color': '#409EFF'
    }
  },
  {
    selector: 'edge[type="RELATED"]',
    style: {
      'line-color': '#67C23A',
      'line-style': 'dashed'
    }
  },
  {
    selector: 'edge[type="PART_OF"]',
    style: {
      'line-color': '#E6A23C'
    }
  },
  {
    selector: 'edge.highlighted',
    style: {
      'line-color': '#F56C6C',
      'width': 3
    }
  },
  {
    selector: 'edge[type="INFERENCE"]',
    style: {
      'line-color': '#909399',
      'line-style': 'dotted'
    }
  }
]

// 初始化图谱
async function initGraph() {
  await loadWeakChapterMap()
  await store.loadKnowledgeGraph(props.courseId)
  await store.loadUserProgress()
  // 默认显示章节总览
  handleModuleChange()
}

async function loadWeakChapterMap() {
  try {
    const res = await api.get('/api/v1/chapter-quizzes/my-weaknesses', {
      params: {
        courseId: props.courseId,
        onlyWeak: true
      }
    })
    const rows = res.data?.data || []
    const map = {}
    rows.forEach(item => {
      map[item.chapterId] = {
        score: item.latestScore,
        masteryStatus: item.masteryStatus
      }
    })
    weakChapterMap.value = map
  } catch (error) {
    weakChapterMap.value = {}
    console.warn('加载章节薄弱项失败:', error)
  }
}

function parseChapterNo(text) {
  if (!text) return null
  const match = String(text).match(/第\s*(\d+)\s*章/)
  return match ? Number(match[1]) : null
}

function isNodeInWeakChapter(node) {
  const weakChapterIds = Object.keys(weakChapterMap.value || {})
  if (weakChapterIds.length === 0) return false

  const weakChapterNos = new Set(
    weakChapterIds
      .map(id => {
        const match = id.match(/^ch(\d+)$/i)
        return match ? Number(match[1]) : null
      })
      .filter(n => Number.isFinite(n))
  )

  if (weakChapterNos.size === 0) return false

  const chapterFromField = parseChapterNo(node.chapter)
  if (chapterFromField && weakChapterNos.has(chapterFromField)) return true

  const chapterFromLabel = parseChapterNo(node.label)
  if (chapterFromLabel && weakChapterNos.has(chapterFromLabel)) return true

  const sectionMatch = String(node.label || '').match(/^(\d+)\./)
  if (sectionMatch && weakChapterNos.has(Number(sectionMatch[1]))) return true

  return false
}

function getNodeWeakScore(node) {
  const chapterNo = parseChapterNo(node.chapter) || parseChapterNo(node.label)
  if (!chapterNo) {
    const sectionMatch = String(node.label || '').match(/^(\d+)\./)
    if (sectionMatch) {
      const item = weakChapterMap.value[`ch${sectionMatch[1]}`]
      return item?.score
    }
    return null
  }
  return weakChapterMap.value[`ch${chapterNo}`]?.score ?? null
}

// 渲染图谱
function renderGraph() {
  if (!graphContainer.value) return

  const elements = []

  // 添加节点
  store.nodes.forEach(node => {
    const weakArea = isNodeInWeakChapter(node)
    const weakScore = weakArea ? getNodeWeakScore(node) : null
    elements.push({
      data: {
        id: node.id,
        label: node.label,
        nodeType: node.nodeType,
        moduleType: node.moduleType,
        difficulty: node.difficulty,
        completed: node.completed,
        progress: node.progress,
        weakArea,
        weakScore,
        description: node.description,
        estimatedTime: node.estimatedTime
      },
      classes: [node.completed ? 'completed' : '', weakArea ? 'weak-node' : ''].filter(Boolean).join(' ')
    })
  })

  // 添加边
  store.edges.forEach(edge => {
    elements.push({
      data: {
        id: edge.id,
        source: edge.source,
        target: edge.target,
        type: edge.type
      }
    })
  })

  // 销毁旧实例
  if (cy) {
    cy.destroy()
  }

  // 根据节点数量选择布局
  const nodeCount = elements.filter(e => e.data && !e.data.source).length
  let layoutConfig
  
  if (nodeCount > 50) {
    // 大量节点时使用层次布局
    layoutConfig = {
      name: 'breadthfirst',
      directed: true,
      roots: elements.filter(e => e.data && e.data.nodeType === 'CHAPTER').map(e => `#${e.data.id}`).join(', ') || undefined,
      padding: 50,
      spacingFactor: 1.2,
      avoidOverlap: true,
      nodeDimensionsIncludeLabels: true
    }
  } else {
    // 少量节点时使用力导向布局
    layoutConfig = {
      name: 'cose',
      idealEdgeLength: 120,
      nodeOverlap: 30,
      refresh: 20,
      fit: true,
      padding: 50,
      randomize: false,
      componentSpacing: 150,
      nodeRepulsion: 500000,
      edgeElasticity: 100,
      nestingFactor: 5,
      gravity: 80,
      numIter: 1500,
      initialTemp: 250,
      coolingFactor: 0.95,
      minTemp: 1.0
    }
  }

  // 创建新实例
  cy = cytoscape({
    container: graphContainer.value,
    elements: elements,
    style: cytoscapeStyle,
    layout: layoutConfig,
    minZoom: 0.1,
    maxZoom: 3,
    wheelSensitivity: 0.3
  })

  // 绑定事件
  cy.on('tap', 'node', (evt) => {
    const node = evt.target
    const nodeData = node.data()
    
    // 如果在总览模式下点击章节节点，进入该章节
    if (!selectedModule.value && nodeData.label && nodeData.label.startsWith('第') && nodeData.label.includes('章')) {
      // 提取章节名称，如 "第5章网络层" -> "第5章"
      const match = nodeData.label.match(/第(\d+)章/)
      if (match) {
        selectedModule.value = `第${match[1]}章`
        handleModuleChange()
        return
      }
    }
    
    store.selectNode(nodeData)
    emit('node-click', nodeData)
  })

  cy.on('tap', (evt) => {
    if (evt.target === cy) {
      store.clearSelection()
    }
  })
}

// 缩放控制
function zoomIn() {
  if (cy) {
    cy.zoom(cy.zoom() * 1.2)
  }
}

function zoomOut() {
  if (cy) {
    cy.zoom(cy.zoom() / 1.2)
  }
}

function fitGraph() {
  if (cy) {
    cy.fit()
  }
}

// 搜索
async function handleSearch() {
  if (!searchKeyword.value.trim()) {
    clearHighlights()
    return
  }
  
  const result = await store.searchNodes(searchKeyword.value)
  if (result.success && result.data.length > 0) {
    highlightNodes(result.data.map(n => n.nodeId))
  } else {
    ElMessage.info('未找到匹配的知识点')
  }
}

// 模块切换 - 按章节筛选
async function handleModuleChange() {
  await store.loadKnowledgeGraph(props.courseId)

  const chapterNodes = store.nodes
    .filter(node => node.label && node.label.startsWith('第') && node.label.includes('章'))
    .map(node => {
      const match = node.label.match(/第(\d+)章/)
      return {
        label: node.label,
        value: match ? `第${match[1]}章` : node.label,
        order: match ? parseInt(match[1]) : Number.MAX_SAFE_INTEGER
      }
    })
    .sort((a, b) => a.order - b.order)

  chapterOptions.value = chapterNodes
  
  if (selectedModule.value) {
    const chapterNum = selectedModule.value.replace('第', '').replace('章', '')
    
    // 筛选指定章节的节点
    const filteredNodes = store.nodes.filter(node => {
      // 章节根节点
      if (node.label === selectedModule.value || node.label.startsWith(selectedModule.value)) return true
      // 该章节下的知识点 (如 1.1, 1.2, 2.1 等)
      if (node.label.match(new RegExp(`^${chapterNum}\\.`))) return true
      return false
    })
    
    const filteredNodeIds = new Set(filteredNodes.map(n => n.id))
    
    // 只保留两端节点都在筛选结果中的边
    const filteredEdges = store.edges.filter(edge => 
      filteredNodeIds.has(edge.source) && filteredNodeIds.has(edge.target)
    )
    
    // 临时更新图谱数据
    store.knowledgeGraph = {
      ...store.knowledgeGraph,
      nodes: filteredNodes,
      edges: filteredEdges
    }
  } else {
    // 全部章节 - 只显示章节节点
    const filteredNodes = store.nodes.filter(node => {
      if (node.label === '计算机网络') return true
      if (node.label === '信息安全') return true
      if (node.label.startsWith('第') && node.label.includes('章')) return true
      return false
    })
    
    const filteredNodeIds = new Set(filteredNodes.map(n => n.id))
    const filteredEdges = store.edges.filter(edge => 
      filteredNodeIds.has(edge.source) && filteredNodeIds.has(edge.target)
    )
    
    store.knowledgeGraph = {
      ...store.knowledgeGraph,
      nodes: filteredNodes,
      edges: filteredEdges
    }
  }
  
  renderGraph()
}

// 返回总览
function backToOverview() {
  selectedModule.value = ''
  handleModuleChange()
}

// 高亮节点
function highlightNodes(nodeIds) {
  if (!cy) return
  clearHighlights()
  nodeIds.forEach(id => {
    cy.$(`node[id="${id}"]`).addClass('highlighted')
  })
}

// 清除高亮
function clearHighlights() {
  if (!cy) return
  cy.elements().removeClass('highlighted')
}

// 高亮前置知识
async function highlightPrerequisites() {
  if (!selectedNode.value) return
  const result = await store.getPrerequisites(selectedNode.value.id || selectedNode.value.nodeId)
  if (result.success) {
    highlightNodes(result.data.map(n => n.nodeId))
    highlightEdges(result.data.map(n => n.nodeId), 'PREREQUISITE')
  }
}

// 高亮相关知识
async function highlightRelated() {
  if (!selectedNode.value) return
  const result = await store.getRelatedNodes(selectedNode.value.id || selectedNode.value.nodeId)
  if (result.success) {
    highlightNodes(result.data.map(n => n.nodeId))
    highlightEdges(result.data.map(n => n.nodeId), 'RELATED')
  }
}

// 高亮边
function highlightEdges(nodeIds, edgeType) {
  if (!cy) return
  const selectedId = selectedNode.value?.id || selectedNode.value?.nodeId
  nodeIds.forEach(id => {
    cy.$(`edge[source="${selectedId}"][target="${id}"][type="${edgeType}"]`).addClass('highlighted')
    cy.$(`edge[source="${id}"][target="${selectedId}"][type="${edgeType}"]`).addClass('highlighted')
  })
}

// 聚焦节点
function focusNode(nodeId) {
  if (!cy) return
  const node = cy.$(`node[id="${nodeId}"]`)
  if (node.length > 0) {
    cy.animate({
      center: { eles: node },
      zoom: 1.5
    }, { duration: 500 })
    node.select()
    store.selectNode(node.data())
  }
}

// 生成学习路径
async function generatePath() {
  if (targetNodes.value.length === 0) {
    ElMessage.warning('请选择至少一个目标知识点')
    return
  }
  
  const result = await store.generateLearningPath(targetNodes.value)
  if (result.success) {
    showPathDialog.value = false
    // 高亮路径节点
    highlightPathNodes(result.data.pathNodes.map(n => n.nodeId))
    ElMessage.success('学习路径生成成功')
  } else {
    ElMessage.error(result.message)
  }
}

// 高亮路径节点
function highlightPathNodes(nodeIds) {
  if (!cy) return
  clearHighlights()
  nodeIds.forEach(id => {
    cy.$(`node[id="${id}"]`).addClass('path-node')
  })
}

// 关闭节点详情
function closeNodeDetail() {
  store.clearSelection()
}

// 关闭学习路径
function closeLearningPath() {
  store.clearLearningPath()
  clearHighlights()
}

// 开始学习 - 跳转到对应章节的PDF
function startLearning() {
  if (selectedNode.value) {
    const node = selectedNode.value
    const label = node.label || ''
    
    // 从节点标签中提取章节号
    let chapterNum = null
    
    // 匹配 "第X章" 格式
    const chapterMatch = label.match(/第(\d+)章/)
    if (chapterMatch) {
      chapterNum = parseInt(chapterMatch[1])
    } else {
      // 匹配 "X.Y" 格式的知识点编号
      const numMatch = label.match(/^(\d+)\./)
      if (numMatch) {
        chapterNum = parseInt(numMatch[1])
      }
    }
    
    if (chapterNum) {
      // 跳转到课程详情页，并带上章节参数
      router.push({
        path: `/courses/${props.courseId}`,
        query: { chapter: chapterNum }
      })
    } else {
      emit('start-learning', node)
    }
  }
}

// 辅助函数
function getNodeTypeName(type) {
  const names = {
    'CONCEPT': '概念',
    'SKILL': '技能',
    'TOPIC': '主题',
    'CHAPTER': '章节'
  }
  return names[type] || type
}

function getModuleName(type) {
  const names = {
    'NETWORK_LAYER': '第5章 网络层',
    'NETWORK_BASICS': '计算机网络基础',
    'INFORMATION_SECURITY': '信息安全'
  }
  return names[type] || type
}

function getDifficultyName(level) {
  const names = {
    'BEGINNER': '初级',
    'INTERMEDIATE': '中级',
    'ADVANCED': '高级'
  }
  return names[level] || level
}

function getDifficultyType(level) {
  const types = {
    'BEGINNER': 'success',
    'INTERMEDIATE': 'warning',
    'ADVANCED': 'danger'
  }
  return types[level] || ''
}

// 监听课程ID变化
watch(() => props.courseId, () => {
  initGraph()
})

// 生命周期
onMounted(() => {
  nextTick(() => {
    initGraph()
  })
})

onUnmounted(() => {
  if (cy) {
    cy.destroy()
    cy = null
  }
})
</script>

<style lang="scss" scoped>
.knowledge-graph-container {
  position: relative;
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.graph-toolbar {
  display: flex;
  gap: 12px;
  padding: 12px;
  background: #fff;
  border-bottom: 1px solid #eee;
  align-items: center;
  flex-wrap: wrap;
}

.graph-wrapper {
  flex: 1;
  position: relative;
  overflow: hidden;
}

.graph-canvas {
  width: 100%;
  height: 100%;
  background: #f5f7fa;
}

.loading-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.8);
  gap: 12px;
  color: #409EFF;
}

.node-detail-panel,
.learning-path-panel {
  position: absolute;
  top: 0;
  width: 350px;
  height: 100%;
  background: #fff;
  box-shadow: -2px 0 8px rgba(0, 0, 0, 0.1);
  overflow-y: auto;
  z-index: 10;
}

.node-detail-panel {
  right: 0;
}

.learning-path-panel {
  left: 0;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.1);
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  border-bottom: 1px solid #eee;
  
  h3 {
    margin: 0;
    font-size: 16px;
  }
}

.panel-content {
  padding: 16px;
}

.description-section {
  margin-top: 16px;
  
  h4 {
    margin: 0 0 8px;
    font-size: 14px;
    color: #606266;
  }
  
  p {
    margin: 0;
    color: #909399;
    line-height: 1.6;
  }
}

.action-buttons {
  margin-top: 20px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.path-info {
  display: flex;
  gap: 24px;
  margin-bottom: 20px;
}

.path-node {
  cursor: pointer;
  padding: 8px;
  border-radius: 4px;
  transition: background 0.3s;
  
  &:hover {
    background: #f5f7fa;
  }
  
  .node-title {
    font-weight: 500;
    margin-bottom: 4px;
    display: flex;
    align-items: center;
    gap: 8px;
  }
  
  .node-meta {
    font-size: 12px;
    color: #909399;
    display: flex;
    gap: 12px;
    margin-bottom: 8px;
  }
}

// 过渡动画
.slide-enter-active,
.slide-leave-active {
  transition: transform 0.3s ease;
}

.slide-enter-from,
.slide-leave-to {
  transform: translateX(100%);
}

.slide-left-enter-active,
.slide-left-leave-active {
  transition: transform 0.3s ease;
}

.slide-left-enter-from,
.slide-left-leave-to {
  transform: translateX(-100%);
}
</style>
