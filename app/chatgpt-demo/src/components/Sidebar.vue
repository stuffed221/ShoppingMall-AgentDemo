<template>
    <div class="sidebar">
        <el-menu class="sidebar-el-menu" :default-active="onRoutes" :collapse="sidebar.collapse"
            background-color="#1a1a2e" text-color="#a5b4fc" active-text-color="#4fc3f7" unique-opened router>
            <el-menu-item v-for="(item, i) in items" :key="i" :index="item.index">
                <el-icon><component :is="item.icon"></component></el-icon>
                <span>{{ item.title }}</span>
            </el-menu-item>
        </el-menu>
    </div>
</template>

<script>
import { computed } from "vue";
import { useSidebarStore } from '../stores/sidebar'
import { useRoute } from "vue-router";

export default {
    setup() {
        const items = [
            {
                icon: "Odometer",
                index: "/index",
                title: "系统首页",
            },
            {
                icon: "Goods",
                index: "/store",
                title: "购物商城",
            },
            {
                icon: "User",
                index: "/profile",
                title: "个人信息",
            },
            {
                icon: "Tickets",
                index: "/order",
                title: "我的订单",
            },
        ];

        const route = useRoute();
        const onRoutes = computed(() => {
            return route.path;
        });

        const sidebar = useSidebarStore();

        return {
            items,
            onRoutes,
            sidebar,
        };
    },
};
</script>

<style scoped>
.sidebar {
    display: block;
    position: absolute;
    left: 0;
    top: 70px;
    bottom: 0;
    overflow-y: scroll;
    background: linear-gradient(180deg, #1a1a2e 0%, #16213e 60%, #0f3460 100%);
}
.sidebar::-webkit-scrollbar {
    width: 0;
}
.sidebar-el-menu:not(.el-menu--collapse) {
    width: 250px;
}
.sidebar > ul {
    height: 100%;
    background: transparent !important;
}
.sidebar :deep(.el-menu-item:hover) {
    background: linear-gradient(90deg, rgba(79, 195, 247, 0.15), rgba(179, 136, 255, 0.15)) !important;
    color: #4fc3f7 !important;
}
.sidebar :deep(.el-menu-item.is-active) {
    background: linear-gradient(90deg, rgba(79, 195, 247, 0.25), rgba(179, 136, 255, 0.1)) !important;
    border-right: 3px solid #4fc3f7;
    color: #4fc3f7 !important;
}
</style>
