<template>
    <div class="login-wrap">
        <div class="ms-login">
            <div class="ms-title">灯笼鱼商城</div>
            <el-tabs v-model="activeTab">
                <el-tab-pane label="登录" name="login">
                    <el-form :model="loginParam" :rules="rules" ref="loginForm" label-width="0px" class="ms-content">
                        <el-form-item prop="username">
                            <el-input v-model="loginParam.username" placeholder="用户名">
                                <template #prepend><el-icon><User /></el-icon></template>
                            </el-input>
                        </el-form-item>
                        <el-form-item prop="password">
                            <el-input type="password" placeholder="密码" v-model="loginParam.password"
                                @keyup.enter="submitLogin()">
                                <template #prepend><el-icon><Lock /></el-icon></template>
                            </el-input>
                        </el-form-item>
                        <div class="login-btn">
                            <el-button type="primary" @click="submitLogin()">登录</el-button>
                        </div>
                        <p class="login-tips">登录后可体验 AI 智能助手</p>
                    </el-form>
                </el-tab-pane>
                <el-tab-pane label="注册" name="register">
                    <el-form :model="regParam" :rules="regRules" ref="regForm" label-width="0px" class="ms-content">
                        <el-form-item prop="userUsername">
                            <el-input v-model="regParam.userUsername" placeholder="用户名">
                                <template #prepend><el-icon><User /></el-icon></template>
                            </el-input>
                        </el-form-item>
                        <el-form-item prop="userPassword">
                            <el-input type="password" placeholder="密码" v-model="regParam.userPassword">
                                <template #prepend><el-icon><Lock /></el-icon></template>
                            </el-input>
                        </el-form-item>
                        <el-form-item prop="confirmPassword">
                            <el-input type="password" placeholder="确认密码" v-model="regParam.confirmPassword"
                                @keyup.enter="submitRegister()">
                                <template #prepend><el-icon><Lock /></el-icon></template>
                            </el-input>
                        </el-form-item>
                        <el-form-item prop="phone">
                            <el-input v-model="regParam.phone" placeholder="手机号(选填)">
                                <template #prepend><el-icon><Iphone /></el-icon></template>
                            </el-input>
                        </el-form-item>
                        <el-form-item prop="smsCode">
                            <SmsCodeInput v-model="regParam.smsCode" :phone="regParam.phone" />
                        </el-form-item>
                        <div class="login-btn">
                            <el-button type="primary" @click="submitRegister()">注册</el-button>
                        </div>
                    </el-form>
                </el-tab-pane>
            </el-tabs>
        </div>
    </div>
</template>

<script>
import { ref, reactive } from "vue";
import { useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import axios from 'axios';
import SmsCodeInput from '../components/SmsCodeInput.vue';

export default {
    components: { SmsCodeInput },
    setup() {
        const router = useRouter();
        const activeTab = ref('login');

        const loginParam = reactive({ username: "", password: "" });
        const regParam = reactive({ userUsername: "", userPassword: "", confirmPassword: "", phone: "", smsCode: "" });

        const rules = {
            username: [{ required: true, message: "请输入用户名", trigger: "blur" }],
            password: [{ required: true, message: "请输入密码", trigger: "blur" }],
        };
        const regRules = {
            userUsername: [{ required: true, message: "请输入用户名", trigger: "blur" }],
            userPassword: [{ required: true, message: "请输入密码", trigger: "blur" }],
            confirmPassword: [
                { required: true, message: "请再次输入密码", trigger: "blur" },
                {
                    validator: (rule, value, callback) => {
                        if (value !== regParam.userPassword) {
                            callback(new Error("两次输入的密码不一致"));
                        } else {
                            callback();
                        }
                    },
                    trigger: "blur",
                },
            ],
        };

        const loginForm = ref(null);
        const regForm = ref(null);

        const submitLogin = () => {
            loginForm.value.validate((valid) => {
                if (valid) {
                    axios.post('/api/user/login', null, {
                        params: loginParam
                    }).then((obj) => {
                        var result = obj.data;
                        if (result.code == 200) {
                            // 只存 userId,用户信息按 id 从后端获取
                            localStorage.setItem("mall_user_id", result.data.userId);
                            ElMessage.success("登录成功");
                            router.push("/index");
                        } else {
                            ElMessage.error(result.msg);
                        }
                    });
                }
            });
        };

        const submitRegister = () => {
            regForm.value.validate((valid) => {
                if (valid) {
                    // 验证码校验(开发模式,后端接通后改为服务端校验)
                    if (regParam.smsCode && regParam.smsCode !== localStorage.getItem("sms_code")) {
                        ElMessage.error("验证码错误");
                        return;
                    }
                    // 真名/地址留空,注册后到个人信息页补充;手机号独立存 user_phone
                    const payload = {
                        userUsername: regParam.userUsername,
                        userPassword: regParam.userPassword,
                        userPhone: regParam.phone,
                        userName: "",
                        userAddress: "",
                    };
                    axios.post('/api/user/register', payload).then((obj) => {
                        var result = obj.data;
                        if (result.code == 200) {
                            ElMessage.success("注册成功,请登录");
                            activeTab.value = 'login';
                            loginParam.username = regParam.userUsername;
                        } else {
                            ElMessage.error(result.msg);
                        }
                    });
                }
            });
        };

        return {
            activeTab,
            loginParam,
            regParam,
            rules,
            regRules,
            loginForm,
            regForm,
            submitLogin,
            submitRegister,
        };
    },
};
</script>

<style scoped>
.login-wrap {
    position: relative;
    width: 100%;
    height: 100vh;
    background: linear-gradient(135deg, #0f0c29 0%, #302b63 50%, #24243e 100%);
    display: flex;
    align-items: center;
    justify-content: center;
}
.ms-login {
    width: 420px;
    background: #fff;
    border-radius: 10px;
    padding: 20px 30px 30px;
    box-shadow: 0 10px 40px rgba(15, 12, 41, 0.5);
}
.ms-title {
    width: 100%;
    line-height: 60px;
    text-align: center;
    font-size: 22px;
    font-weight: 700;
    color: #302b63;
}
.login-btn {
    text-align: center;
}
.login-btn button {
    width: 100%;
    height: 40px;
    background: linear-gradient(90deg, #4fc3f7, #b388ff);
    border: none;
}
.login-tips {
    font-size: 12px;
    color: #999;
    text-align: center;
    margin-top: 10px;
}
</style>
