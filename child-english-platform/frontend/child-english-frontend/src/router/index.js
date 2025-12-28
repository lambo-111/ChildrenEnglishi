import { createRouter, createWebHashHistory } from 'vue-router';
import Home from '@/views/Home.vue';
import StudentManagement from '@/views/teacher/StudentManagement.vue';
import TeachingContent from '@/views/teacher/TeachingContent.vue';
import LearningReport from '@/views/teacher/LearningReport.vue';
import ContactParent from '@/views/teacher/ContactParent.vue';
import FilePreview from '@/views/FilePreview.vue';
// 家长功能页面
import ChildProgress from '@/views/parent/ChildProgress.vue';
import ProgressDetail from '@/views/parent/ProgressDetail.vue';
import ModuleDetail from '@/views/parent/ModuleDetail.vue';
import ModuleTimeDetail from '@/views/parent/ModuleTimeDetail.vue';
import ModuleStarDetail from '@/views/parent/ModuleStarDetail.vue';
import StudyPlan from '@/views/parent/StudyPlan.vue';
import ContactTeacher from '@/views/parent/ContactTeacher.vue';
import HelpCenter from '@/views/parent/HelpCenter.vue';
import Vip from '@/views/parent/Vip.vue';
import { showAlert } from '@/services/dialogService';
// 儿童功能页面
import ListeningLearning from '@/views/child/ListeningLearning.vue';
import ReadingLearning from '@/views/child/ReadingLearning.vue';
import GameLearning from '@/views/child/GameLearning.vue';
import StudyPlanLearning from '@/views/child/StudyPlanLearning.vue';
import PersonalStatistics from '@/views/child/PersonalStatistics.vue';
import Achievements from '@/views/child/Achievements.vue';
import NotFound from '@/views/NotFound.vue';
import { userService } from '@/services/userService';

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
  },
  {
    path: '/teacher/contact',
    name: 'ContactParent',
    component: ContactParent,
    meta: { requiresAuth: true, role: 'teacher' }
  },
  {
    path: '/file/preview/:fileName',
    name: 'FilePreview',
    component: FilePreview
  },
  // 家长功能路由
  {
    path: '/parent/progress',
    name: 'ChildProgress',
    component: ChildProgress,
    meta: { requiresAuth: true, role: 'parent' }
  },
  {
    path: '/parent/progress/:type',
    name: 'ProgressDetail',
    component: ProgressDetail,
    meta: { requiresAuth: true, role: 'parent' }
  },
  {
    path: '/parent/module/:module',
    name: 'ModuleDetail',
    component: ModuleDetail,
    meta: { requiresAuth: true, role: 'parent' }
  },
  {
    path: '/parent/module-time/:module',
    name: 'ModuleTimeDetail',
    component: ModuleTimeDetail,
    meta: { requiresAuth: true, role: 'parent' }
  },
  {
    path: '/parent/module-star/:module',
    name: 'ModuleStarDetail',
    component: ModuleStarDetail,
    meta: { requiresAuth: true, role: 'parent' }
  },
  {
    path: '/parent/plan',
    name: 'StudyPlan',
    component: StudyPlan,
    meta: { requiresAuth: true, role: 'parent' }
  },
  {
    path: '/parent/contact',
    name: 'ContactTeacher',
    component: ContactTeacher,
    meta: { requiresAuth: true, role: 'parent' }
  },
  {
    path: '/parent/help',
    name: 'HelpCenter',
    component: HelpCenter,
    meta: { requiresAuth: true, role: 'parent' }
  },
  {
    path: '/parent/vip',
    name: 'Vip',
    component: Vip,
    meta: { requiresAuth: true, role: 'parent' }
  },
  // 儿童功能路由
  {
    path: '/child/listening',
    name: 'ListeningLearning',
    component: ListeningLearning,
    meta: { requiresAuth: true, role: 'child' }
  },
  {
    path: '/child/reading',
    name: 'ReadingLearning',
    component: ReadingLearning,
    meta: { requiresAuth: true, role: 'child' }
  },
  {
    path: '/child/game',
    name: 'GameLearning',
    component: GameLearning,
    meta: { requiresAuth: true, role: 'child' }
  },
  {
    path: '/child/study-plan',
    name: 'StudyPlanLearning',
    component: StudyPlanLearning,
    meta: { requiresAuth: true, role: 'child' }
  },
  {
    path: '/child/statistics',
    name: 'PersonalStatistics',
    component: PersonalStatistics,
    meta: { requiresAuth: true, role: 'child' }
  },
  {
    path: '/child/achievements',
    name: 'Achievements',
    component: Achievements,
    meta: { requiresAuth: true, role: 'child' }
  },
  {
    path: '/404',
    name: 'NotFound',
    component: NotFound
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404'
  }
];

const router = createRouter({
  history: createWebHashHistory(import.meta.env.BASE_URL),
  routes
});

// 路由守卫
router.beforeEach((to, from, next) => {
  // 检查是否需要认证
  if (to.meta.requiresAuth) {
    // 只从sessionStorage读取，确保每个标签页独立会话
    const userData = sessionStorage.getItem('user');
    
    if (!userData) {
      showAlert({ title: '提示', message: '请先登录', variant: 'warning' });
      next('/');
      return;
    }
    
    try {
      const user = JSON.parse(userData);
      if (!user || !user.role) {
        showAlert({ title: '提示', message: '用户信息不完整，请重新登录', variant: 'warning' });
        // 清除无效的用户数据
        sessionStorage.removeItem('user');
        sessionStorage.removeItem('token');
        next('/');
        return;
      }
      
      // 检查角色权限
      if (to.meta.role && user.role !== to.meta.role) {
        console.warn(`权限检查失败: 用户角色=${user.role}, 需要角色=${to.meta.role}`);
        showAlert({ title: '提示', message: '您没有权限访问此页面', variant: 'warning' });
        next('/');
        return;
      }

      // 检查权限码（按钮级/路由级复用同一套权限码，与后端 sys_role_permission 对齐）
      if (to.meta.permission && !userService.hasPermission(to.meta.permission)) {
        console.warn(`权限码检查失败: permission=${to.meta.permission}`);
        showAlert({ title: '提示', message: '您没有权限访问此页面', variant: 'warning' });
        next('/');
        return;
      }
    } catch (error) {
      console.error('解析用户数据失败:', error);
      showAlert({ title: '提示', message: '用户信息格式错误，请重新登录', variant: 'warning' });
      // 清除无效的用户数据
      sessionStorage.removeItem('user');
      sessionStorage.removeItem('token');
      next('/');
      return;
    }
  }
  next();
});

export default router;
