import { reactive } from 'vue'
import axios from 'axios'

// 登录后只存 userId,用户信息统一从这里按 id 从后端拉取
const user = reactive({})

function loadUser() {
    const id = localStorage.getItem('mall_user_id')
    if (!id) return
    axios.get('/api/user/detail', { params: { id } }).then((obj) => {
        var result = obj.data
        if (result.code == 200 && result.data) {
            Object.assign(user, result.data)
        }
    })
}

function updateUser(partial) {
    Object.assign(user, partial)
}

// 退出登录时清空缓存的用户信息
function clearUser() {
    Object.keys(user).forEach((k) => delete user[k])
}

function currentUserId() {
    return localStorage.getItem('mall_user_id')
}

function isLogin() {
    return !!localStorage.getItem('mall_user_id')
}

export function useUserStore() {
    return { user, loadUser, updateUser, clearUser, currentUserId, isLogin }
}
