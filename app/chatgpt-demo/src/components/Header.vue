<template>
    <div class="header">
        <!-- 折叠按钮 -->
        <div class="collapse-btn" @click="collapseChage">
            <i v-if="!sidebar.collapse"><el-icon><Fold /></el-icon></i>
            <i v-else><el-icon><Expand /></el-icon></i>
        </div>
        <div class="logo">灯笼鱼商城智能助手</div>
        <div class="header-right">
            <div class="header-user-con">
                <div class="user-avator">
                    <img :src="avatarSrc" />
                </div>
                <el-dropdown class="user-name" trigger="click" @command="handleCommand">
                    <span class="el-dropdown-link">
                        {{ username }}
                        <el-icon><CaretBottom /></el-icon>
                    </span>
                    <template #dropdown>
                        <el-dropdown-menu>
                            <el-dropdown-item command="user">个人中心</el-dropdown-item>
                            <el-dropdown-item divided command="loginout">退出登录</el-dropdown-item>
                        </el-dropdown-menu>
                    </template>
                </el-dropdown>
            </div>
        </div>
    </div>
</template>

<script>
import { ref, computed, onMounted } from "vue";
import { useSidebarStore } from '../stores/sidebar'
import { useUserStore } from '../stores/user'
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";

export default {
    setup() {
        const userStore = useUserStore();
        // 用户信息来自 store(按 id 从后端获取)
        const username = computed(() => userStore.user.userName || userStore.user.userUsername || "未登录");
        onMounted(() => userStore.loadUser());

        const avatarSrc = ref("https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png");

        const sidebar = useSidebarStore();
        const collapseChage = () => {
            sidebar.handleCollapse();
        };

        const router = useRouter();
        const handleCommand = (command) => {
            if (command == "loginout") {
                localStorage.removeItem("mall_user_id");
                userStore.clearUser();
                ElMessage.success("退出成功");
                router.replace("/login");
            } else if (command == "user") {
                router.push("/profile");
            }
        };

        return {
            sidebar,
            username,
            avatarSrc,
            collapseChage,
            handleCommand,
        };
    },
};
</script>

<style scoped>
.header {
    position: relative;
    box-sizing: border-box;
    width: 100%;
    height: 70px;
    font-size: 22px;
    color: #fff;
    background: linear-gradient(90deg, #0f0c29 0%, #302b63 50%, #24243e 100%);
    box-shadow: 0 2px 12px rgba(15, 12, 41, 0.4);
    z-index: 100;
}
.collapse-btn {
    float: left;
    padding: 0 21px;
    cursor: pointer;
    line-height: 70px;
}
.header .logo {
    float: left;
    width: 280px;
    line-height: 70px;
    font-weight: 700;
    letter-spacing: 2px;
    background: linear-gradient(90deg, #4fc3f7, #b388ff);
    -webkit-background-clip: text;
    background-clip: text;
    -webkit-text-fill-color: transparent;
}
.header-right {
    float: right;
    padding-right: 50px;
}
.header-user-con {
    display: flex;
    height: 70px;
    align-items: center;
}
.user-name {
    margin-left: 10px;
}
.user-avator {
    margin-left: 20px;
}
.user-avator img {
    display: block;
    width: 40px;
    height: 40px;
    border-radius: 50%;
    cursor: pointer;
}
.el-dropdown-link {
    color: #fff;
    cursor: pointer;
}
</style>
