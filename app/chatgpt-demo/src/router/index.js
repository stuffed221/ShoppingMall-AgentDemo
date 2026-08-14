import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
    history: createWebHistory(),
    routes: [
        {
            path: '/',
            redirect: '/index'
        },
        {
            path: '/',
            name: 'Home',
            component: () => import('../views/Home.vue'),
            children: [
                {
                    path: '/index',
                    name: 'index',
                    meta: { title: '系统首页' },
                    component: () => import('../views/Index.vue')
                },
                {
                    path: '/store',
                    name: 'store',
                    meta: { title: '购物商城' },
                    component: () => import('../views/StoreManager.vue')
                },
                {
                    path: '/product/:id',
                    name: 'productDetail',
                    meta: { title: '商品详情' },
                    component: () => import('../views/ProductDetail.vue')
                },
                {
                    path: '/profile',
                    name: 'profile',
                    meta: { title: '个人信息' },
                    component: () => import('../views/Profile.vue')
                },
                {
                    path: '/order',
                    name: 'order',
                    meta: { title: '我的订单' },
                    component: () => import('../views/OrderManager.vue')
                }
            ]
        },
        {
            path: '/login',
            name: 'login',
            meta: { title: '登录' },
            component: () => import('../views/Login.vue')
        }
    ]
})

// 路由守卫:未登录强制去登录页(登录态 = localStorage 中的 userId)
router.beforeEach((to, from, next) => {
    document.title = `${to.meta.title || ''} | 灯笼鱼商城`
    const userId = localStorage.getItem('mall_user_id')
    if (!userId && to.path !== '/login') {
        next('/login')
    } else if (userId && to.path === '/login') {
        next('/index')
    } else {
        next()
    }
})

export default router
