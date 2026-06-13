<template>
  <el-container style="height: 100vh">
    <el-aside width="220px" style="background-color: #304156">
      <div style="color: #fff; text-align: center; padding: 20px 0; font-size: 20px; font-weight: bold; border-bottom: 1px solid #3a4a5e;">
        管理系统
      </div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
        style="border-right: none"
      >
        <el-sub-menu index="base">
          <template #title>
            <el-icon><Grid /></el-icon>
            <span>基础数据</span>
          </template>
          <el-menu-item index="/base/product">产品管理</el-menu-item>
          <el-menu-item index="/base/partner">客商管理</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="trade">
          <template #title>
            <el-icon><ShoppingCart /></el-icon>
            <span>进销存</span>
          </template>
          <el-menu-item index="/trade/sale">销售开单</el-menu-item>
          <el-menu-item index="/trade/purchase">采购入库</el-menu-item>
          <el-menu-item index="/trade/inventory">库存盘点</el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="finance">
          <template #title>
            <el-icon><Money /></el-icon>
            <span>财务管理</span>
          </template>
          <el-menu-item index="/finance/receivable">应收管理</el-menu-item>
          <el-menu-item index="/finance/payable">应付管理</el-menu-item>
          <el-menu-item index="/finance/payment">收付款记录</el-menu-item>
          <el-menu-item index="/finance/expense">日常支出</el-menu-item>
          <el-menu-item index="/finance/profit">利润看板</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header style="display: flex; justify-content: flex-end; align-items: center; background: #fff; border-bottom: 1px solid #e6e6e6; padding: 0 20px;">
        <el-button type="danger" size="large" @click="handleShutdown">
          <el-icon><SwitchButton /></el-icon>
          安全退出系统
        </el-button>
      </el-header>

      <el-main style="background: #f5f5f5; overflow-y: auto;">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { shutdownSystem } from '../utils/api'
import { ElMessageBox, ElMessage } from 'element-plus'

const handleShutdown = () => {
  ElMessageBox.confirm('确定要关闭系统吗？关闭后需要重新启动才能使用！', '安全退出', {
    confirmButtonText: '确定关闭',
    cancelButtonText: '取消',
    type: 'warning',
  }).then(() => {
    shutdownSystem().then(() => {
      ElMessage.success('系统正在关闭...')
    })
  }).catch(() => {})
}
</script>
