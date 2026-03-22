import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', public: true }
  },
  {
    path: '/',
    component: () => import('@/views/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '数据概览', icon: 'DataAnalysis' }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/user/UserList.vue'),
        meta: { title: '用户管理', icon: 'User' }
      },
      {
        path: 'member-levels',
        name: 'MemberLevels',
        component: () => import('@/views/user/MemberLevelList.vue'),
        meta: { title: '会员等级', icon: 'Medal' }
      },
      {
        path: 'rooms',
        name: 'Rooms',
        component: () => import('@/views/room/RoomList.vue'),
        meta: { title: '包间管理', icon: 'House' }
      },
      {
        path: 'room-status',
        name: 'RoomStatus',
        component: () => import('@/views/room/RoomStatus.vue'),
        meta: { title: '实时状态', icon: 'Monitor' }
      },
      {
        path: 'reservations',
        name: 'Reservations',
        component: () => import('@/views/reservation/ReservationList.vue'),
        meta: { title: '预约列表', icon: 'Calendar' }
      },
      {
        path: 'reservation-schedule',
        name: 'ReservationSchedule',
        component: () => import('@/views/reservation/ScheduleView.vue'),
        meta: { title: '预约情况表', icon: 'Histogram' }
      },
      {
        path: 'orders',
        name: 'Orders',
        component: () => import('@/views/order/OrderList.vue'),
        meta: { title: '订单管理', icon: 'Document' }
      },
      {
        path: 'products',
        name: 'Products',
        component: () => import('@/views/product/ProductList.vue'),
        meta: { title: '商品管理', icon: 'ShoppingCart' }
      },
      {
        path: 'stats',
        name: 'Stats',
        component: () => import('@/views/stats/StatsOverview.vue'),
        meta: { title: '预约数据', icon: 'TrendCharts' }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = to.meta.title ? `${to.meta.title} - 棋牌馆管理系统` : '棋牌馆管理系统'
  
  const token = localStorage.getItem('admin_token')
  if (!to.meta.public && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router
