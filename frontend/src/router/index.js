import { createRouter, createWebHistory } from 'vue-router'
import ActivityList from '../views/ActivityList.vue'
import ActivityCreate from '../views/ActivityCreate.vue'
import ActivityDetail from '../views/ActivityDetail.vue'
import UserManage from '../views/UserManage.vue'

const routes = [
  { path: '/', component: ActivityList },
  { path: '/create', component: ActivityCreate },
  { path: '/activity/:id', component: ActivityDetail },
  { path: '/users', component: UserManage }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
