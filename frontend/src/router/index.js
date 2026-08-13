import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { requiresAuth: false, titleKey: 'login.title' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../views/Register.vue'),
    meta: { requiresAuth: false, titleKey: 'register.title' }
  },
  {
    path: '/',
    component: () => import('../layouts/MainLayout.vue'),
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'Dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '首页', titleKey: 'nav.dashboard', icon: 'Odometer' }
      },
      {
        path: 'clubs',
        name: 'Clubs',
        component: () => import('../views/Clubs.vue'),
        meta: { title: '社团管理', titleKey: 'nav.clubs', icon: 'OfficeBuilding' }
      },
      {
        path: 'clubs/:id',
        name: 'ClubDetail',
        component: () => import('../views/ClubDetail.vue'),
        meta: { title: '社团详情', titleKey: 'clubs.title', icon: 'OfficeBuilding', hidden: true }
      },
      {
        path: 'activities',
        name: 'Activities',
        component: () => import('../views/Activities.vue'),
        meta: { title: '活动管理', titleKey: 'nav.activities', icon: 'Calendar' }
      },
      {
        path: 'activities/:id',
        name: 'ActivityDetail',
        component: () => import('../views/ActivityDetail.vue'),
        meta: { title: '活动详情', titleKey: 'activities.title', icon: 'Calendar', hidden: true }
      },
      {
        path: 'calendar',
        name: 'Calendar',
        component: () => import('../components/ActivityCalendar.vue'),
        meta: { title: '活动日历', titleKey: 'nav.calendar', icon: 'Calendar' }
      },
      {
        path: 'venues',
        name: 'Venues',
        component: () => import('../views/Venues.vue'),
        meta: { title: '场地管理', titleKey: 'nav.venues', icon: 'Location' }
      },
      {
        path: 'reservations',
        name: 'Reservations',
        component: () => import('../views/Reservations.vue'),
        meta: { title: '场地预约', titleKey: 'nav.reservations', icon: 'Clock' }
      },
      {
        path: 'finances',
        name: 'Finances',
        component: () => import('../views/Finances.vue'),
        meta: { title: '经费管理', titleKey: 'nav.finances', icon: 'Money' }
      },
      {
        path: 'messages',
        name: 'Messages',
        component: () => import('../views/Messages.vue'),
        meta: { title: '消息通知', titleKey: 'nav.messages', icon: 'Bell' }
      },
      {
        path: 'registration',
        name: 'Registration',
        component: () => import('../views/Registration.vue'),
        meta: { title: '活动报名', titleKey: 'nav.registration', icon: 'User' }
      },
      {
        path: 'logs',
        name: 'OperationLogs',
        component: () => import('../views/OperationLogs.vue'),
        meta: { title: '操作日志', titleKey: 'nav.logs', icon: 'Document' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('../views/Profile.vue'),
        meta: { title: '个人信息', titleKey: 'nav.profile', icon: 'User' }
      },
      {
        path: 'data-screen',
        name: 'DataBigScreen',
        component: () => import('../views/DataBigScreen.vue'),
        meta: { title: '数据大屏', titleKey: 'nav.dataScreen', icon: 'DataAnalysis', hidden: true }
      }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  
  if (to.meta.requiresAuth !== false && !token) {
    next({ name: 'Login' })
  } else if ((to.name === 'Login' || to.name === 'Register') && token) {
    next({ name: 'Dashboard' })
  } else {
    next()
  }
})

export default router
