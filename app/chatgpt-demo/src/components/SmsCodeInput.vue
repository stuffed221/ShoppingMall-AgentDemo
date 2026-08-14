<template>
    <div class="sms-row">
        <el-input v-model="code" placeholder="验证码">
            <template #prepend><el-icon><Message /></el-icon></template>
        </el-input>
        <el-button :disabled="counting" @click="send">
            {{ counting ? countdown + 's 后重发' : '获取验证码' }}
        </el-button>
    </div>
</template>

<script>
import { ref, onUnmounted } from "vue";
import { ElMessage } from "element-plus";

// 前端验证码输入框(开发模式:本地生成假验证码,后续对接后端 /sms/send)
export default {
    props: {
        phone: { type: String, default: "" },
    },
    emits: ["update:modelValue"],
    setup(props, { emit }) {
        const code = ref("");
        const counting = ref(false);
        const countdown = ref(60);
        let timer = null;

        const send = () => {
            if (!props.phone) {
                ElMessage.warning("请先填写手机号");
                return;
            }
            // 开发模式:本地生成 6 位验证码,后续替换为调用后端 /sms/send
            const fakeCode = String(Math.floor(Math.random() * 900000) + 100000);
            localStorage.setItem("sms_code", fakeCode);
            ElMessage.success(`验证码已发送(开发模式): ${fakeCode}`);
            counting.value = true;
            countdown.value = 60;
            timer = setInterval(() => {
                countdown.value--;
                if (countdown.value <= 0) {
                    clearInterval(timer);
                    counting.value = false;
                }
            }, 1000);
        };

        onUnmounted(() => timer && clearInterval(timer));

        return { code, counting, countdown, send };
    },
};
</script>

<style scoped>
.sms-row {
    display: flex;
    gap: 10px;
    width: 100%;
}
.sms-row .el-input {
    flex: 1;
}
</style>
