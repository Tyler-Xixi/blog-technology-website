import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router';

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'Home',
    component: () => import('../views/Home.vue'),
    meta: { keepAlive: false },
  },
  {
    path: '/login',
    name: 'Login',
    component: () => import('../components/BlogLogin.vue'),
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('../components/BlogRegister.vue'),
  },
  {
    path: '/me',
    name: 'UserProfile',
    component: () => import('../views/UserProfile.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/users/:userId',
    name: 'OtherUserProfile',
    component: () => import('../components/OtherUserProfile.vue'),
    props: true,
  },
  {
    path: '/forgot-password',
    name: 'ForgotPassword',
    component: () => import('../components/ForgotPassword.vue'),
  },
  {
    path: '/articles',
    name: 'Articles',
    component: () => import('../views/Articles.vue'),
  },
  {
    path: '/postblog',
    name: 'PostBlog',
    component: () => import('../components/PostBlog.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/postfile',
    name: 'PostFile',
    component: () => import('../components/PostFile.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/articles/:articleId',
    name: 'DetailBlog',
    component: () => import('../views/DetailBlog.vue'),
    props: true,
  },
  {
    path: '/files/:fileId',
    name: 'DetailFile',
    component: () => import('../views/DetailFile.vue'),
    props: true,
  },
  {
    path: '/files',
    name: 'File',
    component: () => import('../views/File.vue'),
  },
  {
    path: '/admin',
    name: 'Admin',
    component: () => import('../components/AdminPanel.vue'),
    meta: { requiresAuth: true, requiresAdmin: true },
  },
  {
    path: '/messages',
    name: 'Messages',
    component: () => import('../views/Messages.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/links',
    name: 'Links',
    component: () => import('../views/Links.vue'),
  },
  {
    path: '/openclaw',
    name: 'Openclaw',
    component: () => import('../views/openclaw.vue'),
    meta: { requiresAuth: true },
  },
  {
    path: '/userprofile',
    redirect: { name: 'UserProfile' },
  },
  {
    path: '/user/:userId',
    redirect: (to) => ({ name: 'OtherUserProfile', params: { userId: to.params.userId } }),
  },
  {
    path: '/article/:id',
    redirect: (to) => ({ name: 'DetailBlog', params: { articleId: to.params.id } }),
  },
  {
    path: '/file/:id',
    redirect: (to) => ({ name: 'DetailFile', params: { fileId: to.params.id } }),
  },
  {
    path: '/file',
    redirect: { name: 'File' },
  },
];

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes,
});

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token');
  const userInfo = localStorage.getItem('userInfo');

  if (to.meta.requiresAuth && !token) {
    next({ name: 'Login', query: { redirect: to.fullPath } });
    return;
  }

  if (to.meta.requiresAdmin) {
    if (!token || !userInfo) {
      next({ name: 'Login' });
      return;
    }

    try {
      const parsedInfo = JSON.parse(userInfo);
      const isAdmin = Number(parsedInfo.userType) === 1;

      if (!isAdmin) {
        alert('您没有管理员权限');
        next({ name: 'Home' });
        return;
      }
    } catch (e) {
      next({ name: 'Login' });
      return;
    }
  }

  next();
});

export default router;
