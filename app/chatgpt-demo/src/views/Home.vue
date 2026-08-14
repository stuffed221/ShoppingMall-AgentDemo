<template>
    <div class="about">
        <v-header />
        <v-sidebar />
        <div class="content-box" :class="{ 'content-collapse': sidebar.collapse, 'content-shrink': true }">
            <div class="content">
                <router-view />
            </div>
        </div>
        <!-- AI 助手常驻右栏:所有页面可见,切换页面不重置对话 -->
        <div class="chat-panel-wrap">
            <chat-panel />
        </div>
    </div>
</template>

<script>
import { useSidebarStore } from '../stores/sidebar'
import vHeader from "../components/Header.vue";
import vSidebar from "../components/Sidebar.vue";
import ChatPanel from "../components/ChatPanel.vue";

export default {
    components: {
        vHeader,
        vSidebar,
        ChatPanel,
    },
    setup() {
        const sidebar = useSidebarStore();
        return {
            sidebar,
        };
    },
};
</script>

<style scoped>
.about {
    width: 100%;
    height: 100%;
}
.content-box {
    position: absolute;
    left: 250px;
    right: 0;
    top: 70px;
    bottom: 0;
    padding-bottom: 30px;
    -webkit-transition: left 0.3s ease-in-out;
    transition: left 0.3s ease-in-out;
    background: #f0f0f0;
    overflow-y: auto;
}
.content-collapse {
    left: 65px;
}
/* 给右侧常驻助手让位 */
.content-shrink {
    right: 400px;
}
.content {
    width: auto;
    height: 100%;
    padding: 10px;
    overflow-y: scroll;
    box-sizing: border-box;
}
/* 常驻右栏 */
.chat-panel-wrap {
    position: fixed;
    top: 70px;
    right: 0;
    bottom: 0;
    width: 400px;
    z-index: 99;
    border-left: 1px solid #e5e5e5;
    background: #fff;
    box-shadow: -4px 0 12px rgba(0, 0, 0, 0.06);
}
</style>
