<template>
    <div>
        <div class="crumbs">
            <el-breadcrumb separator="/">
                <el-breadcrumb-item>
                    <el-icon><User /></el-icon> 个人信息
                </el-breadcrumb-item>
            </el-breadcrumb>
        </div>
        <el-card shadow="hover">
            <el-descriptions :column="1" border>
                <el-descriptions-item label="登录用户名">{{ user.userUsername }}</el-descriptions-item>
                <el-descriptions-item label="密码">************</el-descriptions-item>
                <el-descriptions-item label="姓名">{{ user.userName || '未填写' }}</el-descriptions-item>
                <el-descriptions-item label="联系电话">{{ user.userPhone || '未填写' }}</el-descriptions-item>
                <el-descriptions-item label="收货地址">{{ user.userAddress || '未填写' }}</el-descriptions-item>
            </el-descriptions>
            <div class="btn-row">
                <el-button type="primary" @click="openAccountDialog">修改账户</el-button>
                <el-button type="success" @click="openInfoDialog">收货信息</el-button>
            </div>
        </el-card>

        <!-- 修改账户弹窗:除验证码/密码/确认密码外,其余预填已有信息 -->
        <el-dialog title="修改账户" v-model="accountVisible" width="45%">
            <el-form label-width="90px">
                <el-form-item label="登录用户名">
                    <el-input v-model="accountForm.userUsername"></el-input>
                </el-form-item>
                <el-form-item label="密码">
                    <el-input type="password" v-model="accountForm.userPassword" placeholder="留空则不修改"></el-input>
                </el-form-item>
                <el-form-item label="确认密码">
                    <el-input type="password" v-model="accountForm.confirmPassword" placeholder="再次输入新密码"></el-input>
                </el-form-item>
                <el-form-item label="姓名">
                    <el-input v-model="accountForm.userName"></el-input>
                </el-form-item>
                <el-form-item label="联系电话">
                    <el-input v-model="accountForm.userPhone"></el-input>
                </el-form-item>
                <el-form-item label="验证码">
                    <SmsCodeInput v-model="accountForm.smsCode" :phone="accountForm.userPhone" />
                </el-form-item>
                <el-form-item label="收货地址">
                    <el-input v-model="accountForm.userAddress"></el-input>
                </el-form-item>
            </el-form>
            <template #footer>
                <span class="dialog-footer">
                    <el-button @click="accountVisible = false">取 消</el-button>
                    <el-button type="primary" @click="saveAccount">保 存</el-button>
                </span>
            </template>
        </el-dialog>

        <!-- 收货信息弹窗:姓名/联系电话/收货地址预填 -->
        <el-dialog title="收货信息" v-model="infoVisible" width="45%">
            <el-form label-width="90px">
                <el-form-item label="姓名">
                    <el-input v-model="infoForm.userName"></el-input>
                </el-form-item>
                <el-form-item label="联系电话">
                    <el-input v-model="infoForm.userPhone"></el-input>
                </el-form-item>
                <el-form-item label="收货地址">
                    <el-input v-model="infoForm.userAddress"></el-input>
                </el-form-item>
            </el-form>
            <template #footer>
                <span class="dialog-footer">
                    <el-button @click="infoVisible = false">取 消</el-button>
                    <el-button type="success" @click="saveInfo">保 存</el-button>
                </span>
            </template>
        </el-dialog>
    </div>
</template>

<script>
import { reactive, ref, onMounted } from "vue";
import { ElMessage } from "element-plus";
import axios from "axios";
import SmsCodeInput from '../components/SmsCodeInput.vue';
import { useUserStore } from '../stores/user'

export default {
    components: { SmsCodeInput },
    setup() {
        const userStore = useUserStore();
        const user = userStore.user;
        const myId = userStore.currentUserId();

        // 从数据库查询最新个人信息
        const loadUser = () => {
            axios.get('/api/user/detail', { params: { id: myId } }).then((obj) => {
                var result = obj.data;
                if (result.code == 200 && result.data) {
                    Object.assign(user, result.data);
                }
            });
        };
        onMounted(loadUser);

        // ===== 修改账户弹窗(按钮唤起,默认关闭) =====
        const accountVisible = ref(false);
        const accountForm = reactive({
            userId: null,
            userUsername: "",
            userPassword: "",
            confirmPassword: "",
            userName: "",
            userPhone: "",
            smsCode: "",
            userAddress: "",
        });

        const openAccountDialog = () => {
            // 预填已有信息;密码/确认密码/验证码留空
            Object.assign(accountForm, {
                userId: user.userId,
                userUsername: user.userUsername || "",
                userPassword: "",
                confirmPassword: "",
                userName: user.userName || "",
                userPhone: user.userPhone || "",
                smsCode: "",
                userAddress: user.userAddress || "",
            });
            accountVisible.value = true;
        };

        const saveAccount = () => {
            if (!accountForm.userUsername) {
                ElMessage.warning("登录用户名不能为空");
                return;
            }
            if (accountForm.userPassword !== accountForm.confirmPassword) {
                ElMessage.warning("两次输入的密码不一致");
                return;
            }
            // 验证码校验(开发模式,后端接通后改为服务端校验)
            if (accountForm.smsCode && accountForm.smsCode !== localStorage.getItem("sms_code")) {
                ElMessage.error("验证码错误");
                return;
            }
            const payload = {
                userId: accountForm.userId,
                userUsername: accountForm.userUsername,
                userName: accountForm.userName,
                userPhone: accountForm.userPhone,
                userAddress: accountForm.userAddress,
            };
            // 密码留空则不修改
            if (accountForm.userPassword) {
                payload.userPassword = accountForm.userPassword;
            }
            axios.put('/api/user/update', payload).then((obj) => {
                var result = obj.data;
                if (result.code == 200) {
                    ElMessage.success("账户修改成功");
                    accountVisible.value = false;
                    loadUser();
                } else {
                    ElMessage.error(result.msg);
                }
            });
        };

        // ===== 收货信息弹窗(按钮唤起,默认关闭) =====
        const infoVisible = ref(false);
        const infoForm = reactive({
            userId: null,
            userName: "",
            userPhone: "",
            userAddress: "",
        });

        const openInfoDialog = () => {
            Object.assign(infoForm, {
                userId: user.userId,
                userName: user.userName || "",
                userPhone: user.userPhone || "",
                userAddress: user.userAddress || "",
            });
            infoVisible.value = true;
        };

        const saveInfo = () => {
            if (!infoForm.userName || !infoForm.userPhone || !infoForm.userAddress) {
                ElMessage.warning("请完整填写姓名、联系电话、收货地址");
                return;
            }
            axios.put('/api/user/update', infoForm).then((obj) => {
                var result = obj.data;
                if (result.code == 200) {
                    ElMessage.success("收货信息已保存");
                    infoVisible.value = false;
                    loadUser();
                } else {
                    ElMessage.error(result.msg);
                }
            });
        };

        return {
            user,
            accountVisible,
            accountForm,
            openAccountDialog,
            saveAccount,
            infoVisible,
            infoForm,
            openInfoDialog,
            saveInfo,
        };
    },
};
</script>

<style scoped>
.crumbs {
    margin-bottom: 20px;
}
.btn-row {
    margin-top: 20px;
    display: flex;
    gap: 12px;
}
</style>
