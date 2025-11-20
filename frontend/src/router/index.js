import { createRouter, createWebHistory } from 'vue-router';

// 定义路由表
const routes = [
    {
        path: '/',
        name: 'Login',
        component: () => import('../views/Login.vue') // 下一步我们会创建这个文件
    },
    {
        path: '/register',
        name: 'Register',
        component: () => import('../views/Register.vue') // 下一步我们会创建这个文件
    },
    // 首页路由占位
    {
        path: '/home',
        name: 'Home',
        component: () => import('../views/Home.vue')
    },

    {
        path: '/',
        name: 'Login',
        component: () => import('../views/Login.vue')
    },
    {
        path: '/register',
        name: 'Register',
        component: () => import('../views/Register.vue')
    },
    {
        path: '/home',
        name: 'Home',
        component: () => import('../views/Home.vue')
    },
    // ★★★ 新增：民宿详情页路由 ★★★
    // :id 是动态参数，例如 /homestay/1
    {
        path: '/homestay/:id',
        name: 'HomestayDetail',
        component: () => import('../views/HomestayDetail.vue') // 下一步创建此文件
    },
    // ★★★ 新增：预订页面路由 ★★★
    {
        path: '/reserve',
        name: 'Reserve',
        component: () => import('../views/Reserve.vue')
    },
    // ★★★ 新增：我的订单路由 ★★★
    {
        path: '/orders',
        name: 'MyOrders',
        component: () => import('../views/MyOrders.vue')
    }
];

const router = createRouter({
    history: createWebHistory(),
    routes
});

export default router;