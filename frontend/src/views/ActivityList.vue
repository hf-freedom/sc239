<template>
  <div>
    <el-card style="margin-bottom: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>活动列表</span>
          <el-button type="primary" @click="$router.push('/create')">发布新活动</el-button>
        </div>
      </template>
      <el-table :data="activities" border style="width: 100%">
        <el-table-column prop="name" label="活动名称" width="200" />
        <el-table-column prop="description" label="活动描述" show-overflow-tooltip />
        <el-table-column prop="totalQuota" label="正式名额" width="100" />
        <el-table-column prop="alternateQuota" label="候补名额" width="100" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="报名人数" width="100">
          <template #default="{ row }">
            <el-tag type="info">{{ registrationCounts[row.id] || 0 }} 人</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="400" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="viewDetail(row)">查看详情</el-button>
            <el-button size="small" type="primary" @click="viewRegistrations(row)">报名记录</el-button>
            <el-button size="small" type="warning" @click="viewPendingLottery(row)" v-if="row.status === 'REGISTRATION_CLOSED'">待抽签池</el-button>
            <el-button size="small" type="success" @click="startActivity(row)" v-if="row.status === 'DRAFT'">开始报名</el-button>
            <el-button size="small" type="warning" @click="closeRegistration(row)" v-if="row.status === 'REGISTRATION_OPEN'">结束报名</el-button>
            <el-button size="small" type="primary" @click="performLottery(row)" v-if="row.status === 'REGISTRATION_CLOSED'">执行抽签</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="registrationDialogVisible" title="报名记录" width="900px">
      <el-table :data="currentRegistrations" border style="width: 100%">
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="userPhone" label="手机号" width="130" />
        <el-table-column prop="userLevel" label="等级" width="80" />
        <el-table-column prop="userRegion" label="地区" width="100" />
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getRegStatusType(row.status)">{{ getRegStatusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="风险标记" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.isRisk" type="danger">风险</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="registeredAt" label="报名时间" width="180" />
      </el-table>
      <template #footer>
        <el-button @click="registrationDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="pendingLotteryDialogVisible" title="待抽签池" width="900px">
      <template #header>
        <span>待抽签池 - {{ currentActivity?.name }}</span>
        <el-button type="primary" size="small" @click="performLottery(currentActivity)">执行抽签</el-button>
      </template>
      <el-alert title="抽签预览" type="info" description="以下用户将参与抽签，正式名额{{ currentActivity?.totalQuota }}人，候补名额{{ currentActivity?.alternateQuota }}人" show-icon style="margin-bottom: 20px" />
      <el-table :data="pendingRegistrations" border style="width: 100%">
        <el-table-column type="index" label="序号" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="userPhone" label="手机号" width="130" />
        <el-table-column prop="userLevel" label="等级" width="80" />
        <el-table-column prop="userRegion" label="地区" width="100" />
        <el-table-column label="风险标记" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.isRisk" type="danger">风险</el-tag>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="registeredAt" label="报名时间" width="180" />
      </el-table>
      <template #footer>
        <el-button @click="pendingLotteryDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>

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
import { useRouter } from 'vue-router'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const router = useRouter()
const activities = ref([])
const registrationCounts = ref({})
const registrationDialogVisible = ref(false)
const pendingLotteryDialogVisible = ref(false)
const lotteryResultDialogVisible = ref(false)
const currentRegistrations = ref([])
const pendingRegistrations = ref([])
const currentActivity = ref(null)
const lotteryResult = ref([])
const activeResultTab = ref('won')

const fetchActivities = async () => {
  const res = await axios.get('http://localhost:8008/api/activities')
  activities.value = res.data
  activities.value.forEach(async activity => {
    try {
      const regRes = await axios.get(`http://localhost:8008/api/activities/${activity.id}/registrations`)
      registrationCounts.value[activity.id] = regRes.data.length
    } catch (e) {
      registrationCounts.value[activity.id] = 0
    }
  })
}

const getStatusType = (status) => {
  const map = {
    DRAFT: 'info',
    REGISTRATION_OPEN: 'success',
    REGISTRATION_CLOSED: 'warning',
    LOTTERY_COMPLETED: 'primary',
    FINISHED: 'success'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    DRAFT: '草稿',
    REGISTRATION_OPEN: '报名中',
    REGISTRATION_CLOSED: '报名结束',
    LOTTERY_COMPLETED: '抽签完成',
    FINISHED: '已结束'
  }
  return map[status] || status
}

const getRegStatusType = (status) => {
  const map = {
    PENDING_LOTTERY: 'info',
    WON: 'success',
    CONFIRMED: 'primary',
    ABSTAINED: 'danger',
    ALTERNATE: 'warning',
    FAILED: 'info'
  }
  return map[status] || 'info'
}

const getRegStatusText = (status) => {
  const map = {
    PENDING_LOTTERY: '待抽签',
    WON: '已中签',
    CONFIRMED: '已确认',
    ABSTAINED: '已弃权',
    ALTERNATE: '候补',
    FAILED: '未中签'
  }
  return map[status] || status
}

const viewDetail = (row) => {
  router.push(`/activity/${row.id}`)
}

const viewRegistrations = async (row) => {
  try {
    const res = await axios.get(`http://localhost:8008/api/activities/${row.id}/registrations`)
    currentRegistrations.value = res.data
    registrationDialogVisible.value = true
  } catch (e) {
    ElMessage.error('获取报名记录失败')
  }
}

const viewPendingLottery = async (row) => {
  try {
    const res = await axios.get(`http://localhost:8008/api/activities/${row.id}/registrations`)
    currentActivity.value = row
    pendingRegistrations.value = res.data.filter(r => r.status === 'PENDING_LOTTERY')
    pendingLotteryDialogVisible.value = true
  } catch (e) {
    ElMessage.error('获取待抽签池失败')
  }
}

const startActivity = async (row) => {
  await axios.post(`http://localhost:8008/api/activities/${row.id}/start`)
  ElMessage.success('活动已开始报名')
  fetchActivities()
}

const closeRegistration = async (row) => {
  await axios.post(`http://localhost:8008/api/activities/${row.id}/close`)
  ElMessage.success('报名已结束')
  fetchActivities()
}

const wonCount = computed(() => lotteryResult.value.filter(r => r.status === 'WON').length)
const alternateCount = computed(() => lotteryResult.value.filter(r => r.status === 'ALTERNATE').length)

const performLottery = async (row) => {
  if (!row) return
  try {
    const res = await axios.post(`http://localhost:8008/api/activities/${row.id}/lottery`)
    lotteryResult.value = res.data
    activeResultTab.value = 'won'
    pendingLotteryDialogVisible.value = false
    lotteryResultDialogVisible.value = true
    ElMessage.success('抽签已完成')
    fetchActivities()
  } catch (e) {
    ElMessage.error('抽签失败：' + (e.response?.data?.message || e.message))
  }
}

onMounted(() => {
  fetchActivities()
})
</script>
