<template>
  <div>
    <el-card style="margin-bottom: 20px">
      <template #header>
        <span>{{ activity?.name }} - 活动详情</span>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="活动描述">{{ activity?.description }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(activity?.status)">{{ getStatusText(activity?.status) }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="正式名额">{{ activity?.totalQuota }}</el-descriptions-item>
        <el-descriptions-item label="候补名额">{{ activity?.alternateQuota }}</el-descriptions-item>
        <el-descriptions-item label="所需等级">{{ activity?.requiredLevel }}</el-descriptions-item>
        <el-descriptions-item label="允许地区">{{ activity?.allowedRegions?.join(', ') }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>快速报名</span>
          <el-select v-model="selectedUserId" placeholder="选择用户" style="width: 200px" clearable>
            <el-option v-for="user in users" :key="user.id" :label="user.username" :value="user.id" />
          </el-select>
          <el-button type="primary" @click="doRegister" style="margin-left: 10px">报名</el-button>
        </div>
      </template>
      <el-alert title="报名条件校验" :type="checkResult.type" :description="checkResult.message" show-icon />
    </el-card>

    <el-card style="margin-bottom: 20px">
      <template #header>统计数据</template>
      <el-row :gutter="20">
        <el-col :span="4"><el-statistic title="报名人数" :value="statistics?.totalRegistrations || 0" /></el-col>
        <el-col :span="4"><el-statistic title="中签人数" :value="statistics?.wonCount || 0" /></el-col>
        <el-col :span="4"><el-statistic title="已确认" :value="statistics?.confirmedCount || 0" /></el-col>
        <el-col :span="4"><el-statistic title="弃权人数" :value="statistics?.abstainedCount || 0" /></el-col>
        <el-col :span="4"><el-statistic title="候补人数" :value="statistics?.alternateCount || 0" /></el-col>
        <el-col :span="4"><el-statistic title="风险标记" :value="statistics?.riskCount || 0" /></el-col>
      </el-row>
    </el-card>

    <el-card style="margin-bottom: 20px">
      <template #header>报名列表</template>
      <el-table :data="registrations" border style="width: 100%">
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="userPhone" label="手机号" width="130" />
        <el-table-column prop="userLevel" label="等级" width="80" />
        <el-table-column prop="userRegion" label="地区" width="100" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getRegStatusType(row.status)">{{ getRegStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lotteryRank" label="抽签排名" width="100" />
        <el-table-column label="风险标记" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.isRisk" type="danger">风险</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button size="small" type="success" @click="confirm(row)" v-if="row.status === 'WON'">确认</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>通知记录</span>
          <el-button type="primary" size="small" @click="performLottery" v-if="activity?.status === 'REGISTRATION_CLOSED'">执行抽签</el-button>
        </div>
      </template>
      <el-table :data="notifications" border style="width: 100%">
        <el-table-column prop="username" label="用户" width="120" />
        <el-table-column prop="type" label="类型" width="150" />
        <el-table-column prop="content" label="内容" show-overflow-tooltip />
        <el-table-column prop="sentAt" label="发送时间" width="180" />
      </el-table>
    </el-card>

    <el-dialog v-model="lotteryResultDialogVisible" title="抽签结果" width="1000px">
      <el-alert title="抽签完成" type="success" :description="`共 ${lotteryResult.length} 人参与，中签 ${wonCount} 人，候补 ${alternateCount} 人`" show-icon style="margin-bottom: 20px" />
      <el-tabs v-model="activeResultTab">
        <el-tab-pane label="已中签" name="won">
          <el-table :data="lotteryResult.filter(r => r.status === 'WON')" border style="width: 100%">
            <el-table-column prop="lotteryRank" label="排名" width="80" />
            <el-table-column prop="username" label="用户名" width="120" />
            <el-table-column prop="userPhone" label="手机号" width="130" />
            <el-table-column prop="userLevel" label="等级" width="80" />
            <el-table-column prop="userRegion" label="地区" width="100" />
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="候补" name="alternate">
          <el-table :data="lotteryResult.filter(r => r.status === 'ALTERNATE')" border style="width: 100%">
            <el-table-column prop="lotteryRank" label="排名" width="80" />
            <el-table-column prop="username" label="用户名" width="120" />
            <el-table-column prop="userPhone" label="手机号" width="130" />
            <el-table-column prop="userLevel" label="等级" width="80" />
            <el-table-column prop="userRegion" label="地区" width="100" />
          </el-table>
        </el-tab-pane>
        <el-tab-pane label="未中签" name="failed">
          <el-table :data="lotteryResult.filter(r => r.status === 'FAILED')" border style="width: 100%">
            <el-table-column prop="lotteryRank" label="排名" width="80" />
            <el-table-column prop="username" label="用户名" width="120" />
            <el-table-column prop="userPhone" label="手机号" width="130" />
          </el-table>
        </el-tab-pane>
      </el-tabs>
      <template #footer>
        <el-button type="primary" @click="lotteryResultDialogVisible = false">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const route = useRoute()
const activity = ref(null)
const statistics = ref(null)
const registrations = ref([])
const notifications = ref([])
const users = ref([])
const selectedUserId = ref('')
const lotteryResultDialogVisible = ref(false)
const lotteryResult = ref([])
const activeResultTab = ref('won')

const wonCount = computed(() => lotteryResult.value.filter(r => r.status === 'WON').length)
const alternateCount = computed(() => lotteryResult.value.filter(r => r.status === 'ALTERNATE').length)

const performLottery = async () => {
  try {
    const res = await axios.post(`http://localhost:8008/api/activities/${route.params.id}/lottery`)
    lotteryResult.value = res.data
    activeResultTab.value = 'won'
    lotteryResultDialogVisible.value = true
    ElMessage.success('抽签已完成')
    fetchData()
  } catch (e) {
    ElMessage.error('抽签失败：' + (e.response?.data?.message || e.message))
  }
}

const checkResult = computed(() => {
  if (!selectedUserId.value) {
    return { type: 'info', message: '请选择用户' }
  }
  const user = users.value.find(u => u.id === selectedUserId.value)
  if (!user) return { type: 'error', message: '用户不存在' }
  
  const checks = []
  if (activity.value && user.level < activity.value.requiredLevel) {
    checks.push(`等级不足，需要${activity.value.requiredLevel}级`)
  }
  if (activity.value && !activity.value.allowedRegions.includes(user.region)) {
    checks.push('地区不在允许范围内')
  }
  if (activity.value && user.historyParticipationCount > activity.value.maxHistoryParticipations) {
    checks.push('历史参与次数超限')
  }
  
  if (checks.length === 0) {
    return { type: 'success', message: '资格校验通过，可以报名' }
  }
  return { type: 'error', message: checks.join('; ') }
})

const fetchData = async () => {
  const [actRes, statRes, regRes, notifRes, userRes] = await Promise.all([
    axios.get(`http://localhost:8008/api/activities/${route.params.id}`),
    axios.get(`http://localhost:8008/api/activities/${route.params.id}/statistics`),
    axios.get(`http://localhost:8008/api/activities/${route.params.id}/registrations`),
    axios.get(`http://localhost:8008/api/activities/${route.params.id}/notifications`),
    axios.get('http://localhost:8008/api/users')
  ])
  activity.value = actRes.data
  statistics.value = statRes.data
  registrations.value = regRes.data
  notifications.value = notifRes.data
  users.value = userRes.data
}

const getStatusType = (status) => {
  const map = { DRAFT: 'info', REGISTRATION_OPEN: 'success', REGISTRATION_CLOSED: 'warning', LOTTERY_COMPLETED: 'primary' }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = { DRAFT: '草稿', REGISTRATION_OPEN: '报名中', REGISTRATION_CLOSED: '报名结束', LOTTERY_COMPLETED: '抽签完成' }
  return map[status] || status
}

const getRegStatusType = (status) => {
  const map = { PENDING_LOTTERY: 'info', WON: 'success', CONFIRMED: 'primary', ABSTAINED: 'danger', ALTERNATE: 'warning', FAILED: 'info' }
  return map[status] || 'info'
}

const getRegStatusText = (status) => {
  const map = { PENDING_LOTTERY: '待抽签', WON: '已中签', CONFIRMED: '已确认', ABSTAINED: '已弃权', ALTERNATE: '候补', FAILED: '未中签' }
  return map[status] || status
}

const doRegister = async () => {
  if (!selectedUserId.value) {
    ElMessage.warning('请选择用户')
    return
  }
  try {
    await axios.post(`http://localhost:8008/api/activities/${route.params.id}/register`, { userId: selectedUserId.value })
    ElMessage.success('报名成功')
    fetchData()
  } catch (e) {
    ElMessage.error('报名失败')
  }
}

const confirm = async (row) => {
  await axios.post(`http://localhost:8008/api/activities/registrations/${row.id}/confirm`)
  ElMessage.success('确认成功')
  fetchData()
}

onMounted(() => {
  fetchData()
})
</script>
