<template>
  <el-container style="height: 100vh">
    <el-header style="background: #409EFF; color: white; font-size: 24px; line-height: 60px; padding: 0 20px">
      活动报名抽签系统
      <el-menu mode="horizontal" :default-active="activeMenu" background-color="#409EFF" text-color="white" active-text-color="#ffd04b" style="float: right">
        <el-menu-item index="/" @click="$router.push('/')">活动列表</el-menu-item>
        <el-menu-item index="/create" @click="$router.push('/create')">发布活动</el-menu-item>
        <el-menu-item index="/users" @click="$router.push('/users')">用户管理</el-menu-item>
      </el-menu>
    </el-header>
    <el-main style="background: #f5f5f5; padding: 20px">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()
const activeMenu = computed(() => route.path)
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}
</style>
