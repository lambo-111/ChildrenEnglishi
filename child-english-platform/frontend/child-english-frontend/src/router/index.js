import { createRouter, createWebHistory } from 'vue-router';
import Home from '@/views/Home.vue';
import StudentManagement from '@/views/teacher/StudentManagement.vue';
import TeachingContent from '@/views/teacher/TeachingContent.vue';
import LearningReport from '@/views/teacher/LearningReport.vue';

const routes = [
  {
    path: '/',
    name: 'Home',
    component: Home
  },
  // 教师功能路由
  {
    path: '/teacher/students',
    name: 'StudentManagement',
    component: StudentManagement,
    meta: { requiresAuth: true, role: 'teacher' }
  },
  {
    path: '/teacher/content',
    name: 'TeachingContent',
    component: TeachingContent,
    meta: { requiresAuth: true, role: 'teacher' }
  },
  {
    path: '/teacher/reports',
    name: 'LearningReport',
    component: LearningReport,
    meta: { requiresAuth: true, role: 'teacher' }
  }
];

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
});

// 路由守卫
router.beforeEach((to, from, next) => {
  // 检查是否需要认证
  if (to.meta.requiresAuth) {
    const user = JSON.parse(localStorage.getItem('user') || 'null');
    if (!user) {
      alert('请先登录');
      next('/');
      return;
    }
    // 检查角色权限
    if (to.meta.role && user.role !== to.meta.role) {
      alert('您没有权限访问此页面');
      next('/');
      return;
    }
  }
  next();
});

export default router;
