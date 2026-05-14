<template>
  <el-card style="margin-bottom: 20px">
    <template #header>
      <div style="display: flex; justify-content: space-between; align-items: center">
        <span>添加用户</span>
      </div>
    </template>
    <el-form :inline :model="userForm" label-width="80px">
      <el-form-item label="用户名">
        <el-input v-model="userForm.username" placeholder="请输入用户名" />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="userForm.phone" placeholder="请输入手机号" />
      </el-form-item>
      <el-form-item label="等级">
        <el-input-number v-model="userForm.level" :min="1" :max="10" />
      </el-form-item>
      <el-form-item label="地区">
        <el-select v-model="userForm.region" placeholder="请选择">
          <el-option label="北京" value="北京" />
          <el-option label="上海" value="上海" />
          <el-option label="广州" value="广州" />
          <el-option label="深圳" value="深圳" />
          <el-option label="杭州" value="杭州" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="addUser">添加</el-button>
      </el-form-item>
    </el-form>
  </el-card>

  <el-card>
    <template #header>用户列表</template>
    <el-table :data="users" border style="width: 100%">
      <el-table-column prop="username" label="用户名" width="150" />
      <el-table-column prop="phone" label="手机号" width="130" />
      <el-table-column prop="level" label="等级" width="80" />
      <el-table-column prop="region" label="地区" width="100" />
      <el-table-column prop="historyParticipationCount" label="历史参与次数" width="130" />
      <el-table-column label="风险标记" width="100">
        <template #default="{ row }">
          <el-tag v-if="row.riskFlag" type="danger">风险</el-tag>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150">
        <template #default="{ row }">
          <el-button size="small" type="danger" @click="flagRisk(row)" v-if="!row.riskFlag">标记风险</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const users = ref([])
const userForm = ref({
  username: '',
  phone: '',
  level: 1,
  region: '北京'
})

const fetchUsers = async () => {
  const res = await axios.get('http://localhost:8008/api/users')
  users.value = res.data
}

const addUser = async () => {
  await axios.post('http://localhost:8008/api/users', {
    ...userForm.value,
    historyParticipationCount: 0,
    riskFlag: false
  })
  ElMessage.success('添加成功')
  userForm.value = { username: '', phone: '', level: 1, region: '北京' }
  fetchUsers()
}

const flagRisk = async (row) => {
  await axios.post(`http://localhost:8008/api/users/${row.id}/flag-risk`, { reason: '手动标记' })
  ElMessage.success('已标记风险')
  fetchUsers()
}

onMounted(() => {
  fetchUsers()
})
</script>
