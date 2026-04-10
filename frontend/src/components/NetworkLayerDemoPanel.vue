<template>
  <div class="network-layer-panel">
    <div class="panel-header">
      <h3>网络层动图演示</h3>
      <p>第4章包含两个核心过程：转发决策（最长前缀匹配）与路由协议动态收敛（OSPF）。</p>
    </div>

    <el-tabs v-model="activeName" class="inner-tabs">
      <el-tab-pane label="路由选择与最长前缀匹配" name="prefix">
        <RoutePrefixMatchDemo />
      </el-tab-pane>
      <el-tab-pane label="OSPF 收敛过程" name="ospf">
        <OspfConvergenceDemo />
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import RoutePrefixMatchDemo from '@/components/RoutePrefixMatchDemo.vue'
import OspfConvergenceDemo from '@/components/OspfConvergenceDemo.vue'

const activeName = ref('prefix')
</script>

<style scoped lang="scss">
.panel-header h3 {
  margin: 0;
  color: #1f2937;
}

.panel-header p {
  margin: 6px 0 8px;
  color: #475569;
  line-height: 1.7;
}

.inner-tabs :deep(.el-tabs__item) {
  font-weight: 600;
}
</style>
