<template>
  <el-container style="height: 100vh">
    <el-header style="background-color: #409EFF; color: white; display: flex; align-items: center; padding: 0 20px;">
      <h1 style="margin: 0; font-size: 20px;">学生成绩管理系统</h1>
    </el-header>
    <el-container>
      <el-aside width="200px" style="background-color: #F5F7FA;">
        <el-menu
          :default-active="activeMenu"
          router
          background-color="#F5F7FA"
          text-color="#303133"
          active-text-color="#409EFF"
          style="border-right: none;"
        >
          <el-menu-item index="/students">
            <el-icon><User /></el-icon>
            <span>学生管理</span>
          </el-menu-item>
          <el-menu-item index="/classes">
            <el-icon><OfficeBuilding /></el-icon>
            <span>班级管理</span>
          </el-menu-item>
          <el-menu-item index="/courses">
            <el-icon><Reading /></el-icon>
            <span>课程管理</span>
          </el-menu-item>
          <el-menu-item index="/score-input">
            <el-icon><Edit /></el-icon>
            <span>成绩录入</span>
          </el-menu-item>
          <el-menu-item index="/score-modify">
            <el-icon><Document /></el-icon>
            <span>成绩修改申请</span>
          </el-menu-item>
          <el-menu-item index="/score-query">
            <el-icon><Search /></el-icon>
            <span>成绩查询</span>
          </el-menu-item>
          <el-menu-item index="/statistics">
            <el-icon><DataLine /></el-icon>
            <span>统计分析</span>
          </el-menu-item>
        </el-menu>
      </el-aside>
      <el-main style="background-color: #FFFFFF; padding: 20px;">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import {
  User,
  OfficeBuilding,
  Reading,
  Edit,
  Document,
  Search,
  DataLine
} from '@element-plus/icons-vue'

const route = useRoute()

const activeMenu = computed(() => {
  return route.path
})
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  height: 100%;
}
</style>
