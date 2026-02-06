/**
 * Vue Router Configuration
 * 
 * Design Pattern:
 * - Route guards for authentication
 * - Lazy loading for code splitting
 * - Named routes for maintainability
 * 
 * Naming:
 * - Route names: kebab-case
 * - Route paths: kebab-case
 */

import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'
import { UserRole } from '@/types'

// ============================================
// Route Definitions
// ============================================

const routes: RouteRecordRaw[] = [
  // ==================== Public Routes ====================
  {
    path: '/',
    name: 'home',
    component: () => import('@/modules/shared/views/HomePage.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/modules/auth/views/LoginPage.vue'),
    meta: { requiresAuth: false, guestOnly: true }
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('@/modules/auth/views/RegisterPage.vue'),
    meta: { requiresAuth: false, guestOnly: true }
  },
  {
    path: '/forgot-password',
    name: 'forgot-password',
    component: () => import('@/modules/auth/views/ForgotPasswordPage.vue'),
    meta: { requiresAuth: false, guestOnly: true }
  },

  // ==================== Doctor Browsing (Public) ====================
  {
    path: '/doctors',
    name: 'doctors',
    component: () => import('@/modules/shared/views/DoctorsListPage.vue'),
    meta: { requiresAuth: false }
  },
  {
    path: '/doctors/:id',
    name: 'doctor-detail',
    component: () => import('@/modules/shared/views/DoctorDetailPage.vue'),
    meta: { requiresAuth: false }
  },

  // ==================== Patient Routes ====================
  {
    path: '/patient',
    meta: { requiresAuth: true, roles: [UserRole.PATIENT] },
    children: [
      {
        path: 'dashboard',
        name: 'patient-dashboard',
        component: () => import('@/modules/patient/views/PatientDashboard.vue')
      },
      {
        path: 'appointments',
        name: 'patient-appointments',
        component: () => import('@/modules/patient/views/PatientAppointments.vue')
      },
      {
        path: 'book/:doctorId',
        name: 'book-appointment',
        component: () => import('@/modules/patient/views/BookAppointment.vue')
      },
      {
        path: 'reports',
        name: 'patient-reports',
        component: () => import('@/modules/patient/views/PatientReports.vue')
      },
      {
        path: 'profile',
        name: 'patient-profile',
        component: () => import('@/modules/patient/views/PatientProfile.vue')
      }
    ]
  },

  // ==================== Doctor Routes ====================
  {
    path: '/doctor',
    meta: { requiresAuth: true, roles: [UserRole.DOCTOR] },
    children: [
      {
        path: 'dashboard',
        name: 'doctor-dashboard',
        component: () => import('@/modules/doctor/views/DoctorDashboard.vue')
      },
      {
        path: 'appointments',
        name: 'doctor-appointments',
        component: () => import('@/modules/doctor/views/DoctorAppointments.vue')
      },
      {
        path: 'schedule',
        name: 'doctor-schedule',
        component: () => import('@/modules/doctor/views/DoctorSchedule.vue')
      },
      {
        path: 'patients',
        name: 'doctor-patients',
        component: () => import('@/modules/doctor/views/DoctorPatients.vue')
      },
      {
        path: 'profile',
        name: 'doctor-profile',
        component: () => import('@/modules/doctor/views/DoctorProfile.vue')
      }
    ]
  },

  // ==================== Laboratory Routes ====================
  {
    path: '/laboratory',
    meta: { requiresAuth: true, roles: [UserRole.LABORATORY] },
    children: [
      {
        path: 'dashboard',
        name: 'laboratory-dashboard',
        component: () => import('@/modules/laboratory/views/LaboratoryDashboard.vue')
      },
      {
        path: 'reports',
        name: 'laboratory-reports',
        component: () => import('@/modules/laboratory/views/LaboratoryReports.vue')
      },
      {
        path: 'upload',
        name: 'upload-report',
        component: () => import('@/modules/laboratory/views/UploadReport.vue')
      },
      {
        path: 'patients',
        name: 'laboratory-patients',
        component: () => import('@/modules/laboratory/views/LaboratoryPatients.vue')
      }
    ]
  },

  // ==================== 404 ====================
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: () => import('@/modules/shared/views/NotFoundPage.vue')
  }
]

// ============================================
// Router Instance
// ============================================

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
  scrollBehavior(_to, _from, savedPosition) {
    if (savedPosition) {
      return savedPosition
    }
    return { top: 0 }
  }
})

// ============================================
// Navigation Guards
// ============================================

router.beforeEach((to, _from, next) => {
  const authStore = useAuthStore()

  // Check if route requires authentication
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)
  const guestOnly = to.matched.some(record => record.meta.guestOnly)
  const allowedRoles = to.matched
    .flatMap(record => (record.meta.roles as UserRole[]) || [])

  // Guest only routes (login, register)
  if (guestOnly && authStore.isAuthenticated) {
    return next(getDashboardRoute(authStore.user?.role))
  }

  // Protected routes
  if (requiresAuth) {
    if (!authStore.isAuthenticated) {
      return next({ name: 'login', query: { redirect: to.fullPath } })
    }

    // Check role access
    if (allowedRoles.length > 0 && authStore.user) {
      if (!allowedRoles.includes(authStore.user.role)) {
        return next(getDashboardRoute(authStore.user.role))
      }
    }
  }

  next()
})

// ============================================
// Helper Functions
// ============================================

function getDashboardRoute(role?: UserRole): { name: string } {
  switch (role) {
    case UserRole.DOCTOR:
      return { name: 'doctor-dashboard' }
    case UserRole.PATIENT:
      return { name: 'patient-dashboard' }
    case UserRole.LABORATORY:
      return { name: 'laboratory-dashboard' }
    default:
      return { name: 'home' }
  }
}

export default router

// Export for use in components
export { getDashboardRoute }
