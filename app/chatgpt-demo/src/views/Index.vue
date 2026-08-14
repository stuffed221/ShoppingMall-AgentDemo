<template>
    <div>
        <el-row :gutter="20">
            <el-col :span="8">
                <el-card shadow="hover" style="height: 240px;">
                    <div class="user-info">
                        <div class="user-info-cont">
                            <div class="user-info-name">{{ user.userName }}</div>
                            <div>欢迎回来</div>
                            <div style="font-size: 13px; color: #999; margin-top: 8px;">
                                用户: {{ user.userUsername }}
                            </div>
                            <!-- 收货信息不完整提示 -->
                            <div v-if="!infoComplete" class="incomplete-tip">
                                <span class="red-text">⚠️ 收货信息不完整</span>
                                <el-button type="primary" link size="small" @click="goProfile">
                                    前往填写收货信息
                                </el-button>
                            </div>
                            <div v-else class="complete-tip">
                                <span class="green-text">✔ 收货信息已完善</span>
                            </div>
                        </div>
                    </div>
                </el-card>
            </el-col>
            <el-col :span="16">
                <el-card shadow="hover" style="height: 240px;">
                    <template #header>
                        <span>使用指引</span>
                    </template>
                    <ol style="line-height: 2.2; color: #555;">
                        <li>进入 <b>购物商城</b> 浏览/搜索商品,查看详情</li>
                        <li>右侧 <b>AI 智能助手</b> 常驻:对话式搜索商品、下单、查订单、取消订单</li>
                        <li>AI 下单前会和你确认商品与金额,回复"确认"后写入数据库</li>
                        <li>下单前请先完善收货信息</li>
                    </ol>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>

<script>
import { computed, onMounted } from "vue";
import { useRouter } from "vue-router";
import { useUserStore } from '../stores/user'

export default {
    setup() {
        const userStore = useUserStore();
        const user = userStore.user;
        const router = useRouter();
        onMounted(() => userStore.loadUser());

        // 跳转到个人信息页填写收货信息
        const goProfile = () => {
            router.push("/profile");
        };

        // 姓名/手机号/地址任一为空 = 不完整
        const infoComplete = computed(() => {
            return !!(user.userName && user.userPhone && user.userAddress);
        });

        return {
            user,
            infoComplete,
            goProfile,
        };
    },
};
</script>

<style scoped>
.user-info {
    display: flex;
    align-items: center;
    height: 100%;
}
.user-info-name {
    font-size: 26px;
    font-weight: 700;
    color: #222;
    margin-bottom: 8px;
}
.incomplete-tip {
    margin-top: 12px;
    display: flex;
    align-items: center;
    gap: 8px;
}
.red-text {
    color: #f56c6c;
    font-size: 13px;
}
.complete-tip {
    margin-top: 12px;
}
.green-text {
    color: #67c23a;
    font-size: 13px;
}
</style>
