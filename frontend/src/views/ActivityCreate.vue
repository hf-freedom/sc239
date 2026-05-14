<template>
  <el-card>
    <template #header>发布新活动</template>
    <el-form :model="form" label-width="120px" style="max-width: 800px">
      <el-form-item label="活动名称">
        <el-input v-model="form.name" />
      </el-form-item>
      <el-form-item label="活动描述">
        <el-input v-model="form.description" type="textarea" :rows="3" />
      </el-form-item>
      <el-form-item label="报名开始时间">
        <el-date-picker v-model="form.registrationStartTime" type="datetime" placeholder="选择日期时间" style="width: 100%" />
      </el-form-item>
      <el-form-item label="报名结束时间">
        <el-date-picker v-model="form.registrationEndTime" type="datetime" placeholder="选择日期时间" style="width: 100%" />
      </el-form-item>
      <el-form-item label="确认截止时间">
        <el-date-picker v-model="form.confirmDeadline" type="datetime" placeholder="选择日期时间" style="width: 100%" />
      </el-form-item>
      <el-form-item label="所需等级">
        <el-input-number v-model="form.requiredLevel" :min="1" :max="10" />
      </el-form-item>
      <el-form-item label="允许地区">
        <el-select v-model="form.allowedRegions" multiple placeholder="请选择">
          <el-option label="北京" value="北京" />
          <el-option label="上海" value="上海" />
          <el-option label="广州" value="广州" />
          <el-option label="深圳" value="深圳" />
          <el-option label="杭州" value="杭州" />
        </el-select>
      </el-form-item>
      <el-form-item label="最大历史参与次数">
        <el-input-number v-model="form.maxHistoryParticipations" :min="0" :max="10" />
      </el-form-item>
      <el-form-item label="正式名额">
        <el-input-number v-model="form.totalQuota" :min="1" :max="1000" />
      </el-form-item>
      <el-form-item label="候补名额">
        <el-input-number v-model="form.alternateQuota" :min="0" :max="100" />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="submitForm">发布</el-button>
        <el-button @click="$router.push('/')">取消</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const router = useRouter()
const form = ref({
  name: '',
  description: '',
  registrationStartTime: new Date(),
  registrationEndTime: new Date(Date.now() + 7 * 24 * 60 * 60 * 1000),
  confirmDeadline: new Date(Date.now() + 10 * 24 * 60 * 60 * 1000),
  requiredLevel: 1,
  allowedRegions: ['北京', '上海', '广州'],
  maxHistoryParticipations: 5,
  totalQuota: 10,
  alternateQuota: 5
})

const submitForm = async () => {
  await axios.post('http://localhost:8008/api/activities', form.value)
  ElMessage.success('活动发布成功')
  router.push('/')
}
</script>
