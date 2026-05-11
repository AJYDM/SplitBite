import { createRouter, createWebHistory } from 'vue-router'
import LoginView from '../views/LoginView.vue'
import OrderList from '../views/OrderList.vue'
import UploadOrder from '../views/UploadOrder.vue'
import OrderEdit from '../views/OrderEdit.vue'
import AssignItems from '../views/AssignItems.vue'
import BillResult from '../views/BillResult.vue'
import AdminLayout from '../views/AdminLayout.vue'
import AdminDashboard from '../views/AdminDashboard.vue'
import AdminUsers from '../views/AdminUsers.vue'
import AdminOrders from '../views/AdminOrders.vue'
import AdminOcrTasks from '../views/AdminOcrTasks.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/orders' },
    { path: '/login', component: LoginView },
    { path: '/orders', component: OrderList },
    { path: '/orders/upload', component: UploadOrder },
    { path: '/orders/:id/edit', component: OrderEdit, props: true },
    { path: '/orders/:id/assign', component: AssignItems, props: true },
    { path: '/orders/:id/bills', component: BillResult, props: true },
    {
      path: '/admin',
      component: AdminLayout,
      redirect: '/admin/dashboard',
      children: [
        { path: 'dashboard', component: AdminDashboard },
        { path: 'users', component: AdminUsers },
        { path: 'orders', component: AdminOrders },
        { path: 'ocr-tasks', component: AdminOcrTasks }
      ]
    }
  ]
})

router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')
  if (!token && to.path !== '/login') {
    return '/login'
  }
  if (token && to.path.startsWith('/admin') && role !== 'ADMIN') {
    return '/orders'
  }
  if (token && to.path === '/login') {
    return role === 'ADMIN' ? '/admin/dashboard' : '/orders'
  }
})

export default router
