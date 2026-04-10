import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '@/utils/api'
import computerNetworksGraphData from '@/data/knowledgeGraphData'
import informationSecurityGraphData from '@/data/informationSecurityKnowledgeGraph'

const localGraphMap = {
  'computer-networks': computerNetworksGraphData,
  'information-security': informationSecurityGraphData
}

export const useKnowledgeGraphStore = defineStore('knowledgeGraph', () => {
  // State
  const knowledgeGraph = ref(null)
  const selectedNode = ref(null)
  const learningPath = ref(null)
  const userProgress = ref([])
  const loading = ref(false)
  const error = ref(null)
  const useLocalData = ref(true) // 是否使用本地数据

  // Getters
  const nodes = computed(() => knowledgeGraph.value?.nodes || [])
  const edges = computed(() => knowledgeGraph.value?.edges || [])
  const completedNodeIds = computed(() => 
    userProgress.value.filter(p => p.completed).map(p => p.nodeId)
  )

  // Actions
  async function loadKnowledgeGraph(courseId) {
    loading.value = true
    error.value = null
    try {
      // 优先使用本地数据（完整知识图谱）
      if (useLocalData.value) {
        // 模拟加载延迟
        await new Promise(resolve => setTimeout(resolve, 300))
        knowledgeGraph.value = localGraphMap[courseId] || computerNetworksGraphData
        return { success: true, data: knowledgeGraph.value }
      }
      
      const response = await api.get(`/v1/knowledge-graph/${courseId}`)
      knowledgeGraph.value = response.data.data
      return { success: true, data: knowledgeGraph.value }
    } catch (err) {
      // 如果API失败，回退到本地数据
      console.warn('API加载失败，使用本地数据:', err)
      knowledgeGraph.value = localGraphMap[courseId] || computerNetworksGraphData
      return { success: true, data: knowledgeGraph.value }
    } finally {
      loading.value = false
    }
  }
  
  // 切换数据源
  function setUseLocalData(value) {
    useLocalData.value = value
  }

  async function loadKnowledgeGraphByModule(courseId, moduleType) {
    loading.value = true
    error.value = null
    try {
      const response = await api.get(`/v1/knowledge-graph/${courseId}/module/${moduleType}`)
      knowledgeGraph.value = response.data.data
      return { success: true, data: knowledgeGraph.value }
    } catch (err) {
      error.value = err.response?.data?.message || '加载知识图谱失败'
      return { success: false, message: error.value }
    } finally {
      loading.value = false
    }
  }

  async function getNodeDetails(nodeId) {
    loading.value = true
    error.value = null
    try {
      // 本地获取节点详情
      if (useLocalData.value && knowledgeGraph.value) {
        const node = knowledgeGraph.value.nodes.find(n => n.id === nodeId)
        if (node) {
          selectedNode.value = { ...node, nodeId: node.id }
          return { success: true, data: selectedNode.value }
        }
      }
      
      const response = await api.get(`/v1/knowledge-graph/nodes/${nodeId}`)
      selectedNode.value = response.data.data
      return { success: true, data: selectedNode.value }
    } catch (err) {
      error.value = err.response?.data?.message || '获取节点详情失败'
      return { success: false, message: error.value }
    } finally {
      loading.value = false
    }
  }

  async function generateLearningPath(targetNodeIds) {
    loading.value = true
    error.value = null
    try {
      const response = await api.post('/v1/knowledge-graph/learning-path', targetNodeIds)
      learningPath.value = response.data.data
      return { success: true, data: learningPath.value }
    } catch (err) {
      error.value = err.response?.data?.message || '生成学习路径失败'
      return { success: false, message: error.value }
    } finally {
      loading.value = false
    }
  }

  async function findShortestPath(startNodeId, endNodeId) {
    try {
      const response = await api.get(`/v1/knowledge-graph/path/${startNodeId}/${endNodeId}`)
      return { success: true, data: response.data.data }
    } catch (err) {
      return { success: false, message: err.response?.data?.message || '计算路径失败' }
    }
  }

  async function updateProgress(nodeId, progress, timeSpent) {
    try {
      const params = new URLSearchParams()
      params.append('nodeId', nodeId)
      if (progress !== undefined) params.append('progress', progress)
      if (timeSpent !== undefined) params.append('timeSpent', timeSpent)
      
      const response = await api.post(`/v1/knowledge-graph/progress?${params.toString()}`)
      
      // 更新本地进度
      const index = userProgress.value.findIndex(p => p.nodeId === nodeId)
      if (index >= 0) {
        userProgress.value[index] = response.data.data
      } else {
        userProgress.value.push(response.data.data)
      }
      
      return { success: true, data: response.data.data }
    } catch (err) {
      return { success: false, message: err.response?.data?.message || '更新进度失败' }
    }
  }

  async function loadUserProgress() {
    try {
      const response = await api.get('/v1/knowledge-graph/progress')
      userProgress.value = response.data.data
      return { success: true, data: userProgress.value }
    } catch (err) {
      return { success: false, message: err.response?.data?.message || '加载进度失败' }
    }
  }

  async function searchNodes(keyword) {
    try {
      // 本地搜索
      if (useLocalData.value && knowledgeGraph.value) {
        const lowerKeyword = keyword.toLowerCase()
        const results = knowledgeGraph.value.nodes.filter(node => 
          node.label.toLowerCase().includes(lowerKeyword) ||
          node.englishName?.toLowerCase().includes(lowerKeyword) ||
          node.description?.toLowerCase().includes(lowerKeyword)
        ).map(node => ({ ...node, nodeId: node.id }))
        return { success: true, data: results }
      }
      
      const response = await api.get('/v1/knowledge-graph/search', { params: { keyword } })
      return { success: true, data: response.data.data }
    } catch (err) {
      return { success: false, message: err.response?.data?.message || '搜索失败' }
    }
  }
  
  // 本地获取前置知识点
  async function getPrerequisites(nodeId) {
    try {
      if (useLocalData.value && knowledgeGraph.value) {
        const prerequisiteEdges = knowledgeGraph.value.edges.filter(
          edge => edge.target === nodeId && edge.type === 'PREREQUISITE'
        )
        const prerequisiteNodes = prerequisiteEdges.map(edge => {
          const node = knowledgeGraph.value.nodes.find(n => n.id === edge.source)
          return node ? { ...node, nodeId: node.id } : null
        }).filter(Boolean)
        return { success: true, data: prerequisiteNodes }
      }
      
      const response = await api.get(`/v1/knowledge-graph/nodes/${nodeId}/prerequisites`)
      return { success: true, data: response.data.data }
    } catch (err) {
      return { success: false, message: err.response?.data?.message || '获取前置知识点失败' }
    }
  }

  // 本地获取相关知识点
  async function getRelatedNodes(nodeId) {
    try {
      if (useLocalData.value && knowledgeGraph.value) {
        const relatedEdges = knowledgeGraph.value.edges.filter(
          edge => (edge.source === nodeId || edge.target === nodeId) && edge.type === 'RELATED'
        )
        const relatedNodeIds = relatedEdges.map(edge => 
          edge.source === nodeId ? edge.target : edge.source
        )
        const relatedNodes = relatedNodeIds.map(id => {
          const node = knowledgeGraph.value.nodes.find(n => n.id === id)
          return node ? { ...node, nodeId: node.id } : null
        }).filter(Boolean)
        return { success: true, data: relatedNodes }
      }
      
      const response = await api.get(`/v1/knowledge-graph/nodes/${nodeId}/related`)
      return { success: true, data: response.data.data }
    } catch (err) {
      return { success: false, message: err.response?.data?.message || '获取相关知识点失败' }
    }
  }

  function selectNode(node) {
    selectedNode.value = node
  }

  function clearSelection() {
    selectedNode.value = null
  }

  function clearLearningPath() {
    learningPath.value = null
  }

  return {
    // State
    knowledgeGraph,
    selectedNode,
    learningPath,
    userProgress,
    loading,
    error,
    useLocalData,
    // Getters
    nodes,
    edges,
    completedNodeIds,
    // Actions
    loadKnowledgeGraph,
    loadKnowledgeGraphByModule,
    getNodeDetails,
    getPrerequisites,
    getRelatedNodes,
    generateLearningPath,
    findShortestPath,
    updateProgress,
    loadUserProgress,
    searchNodes,
    selectNode,
    clearSelection,
    clearLearningPath,
    setUseLocalData
  }
})
