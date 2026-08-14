import { ref } from 'vue'
import { useUserStore } from './user'

// 聊天状态独立存储:路由切换不销毁,日志永久保留(刷新页面才会清空)
const activities = ref([
    {
        content: '⭐欢迎来到灯笼鱼商城!我可以帮您搜索商品、下单、查询订单。',
        timestamp: new Date().toLocaleDateString() + " " + new Date().toLocaleTimeString(),
        color: '#0bbd87',
    },
])
const msg = ref('')
let count = 2
let eventSource = null

function sendMsg() {
    if (!msg.value.trim()) return;
    if (eventSource) {
        eventSource.close();
    }

    activities.value.push({
        content: `你:${msg.value}`,
        timestamp: new Date().toLocaleDateString() + " " + new Date().toLocaleTimeString(),
        size: 'large',
        type: 'primary',
    });

    activities.value.push({
        content: 'waiting...',
        timestamp: new Date().toLocaleDateString() + " " + new Date().toLocaleTimeString(),
        color: '#0bbd87',
    });

    // SSE: 服务端推送流式回答(携带 userId,让 AI 一开始就知道是谁)
    const userId = localStorage.getItem('mall_user_id') || '';
    eventSource = new EventSource(`/api/ai/generateStreamAsString?message=${encodeURIComponent(msg.value)}&userId=${userId}`);
    msg.value = '';
    eventSource.onmessage = (event) => {
        if (event.data === '[complete]') {
            count = count + 2;
            eventSource.close();
            // AI 可能刚通过 updateUserInfo 保存了资料,同步刷新用户信息
            useUserStore().loadUser();
            return;
        }
        activities.value[count].content += event.data;
    };
    eventSource.onopen = () => {
        activities.value[count].content = '';
    };
    eventSource.onerror = () => {
        activities.value[count].content = '⚠️ 连接出错,请确认后端服务已启动(8080)';
        count = count + 2;
        eventSource.close();
    };
}

function clearChat() {
    activities.value = [{
        content: '⭐欢迎来到灯笼鱼商城!我可以帮您搜索商品、下单、查询订单。',
        timestamp: new Date().toLocaleDateString() + " " + new Date().toLocaleTimeString(),
        color: '#0bbd87',
    }];
    count = 2;
}

export function useChatStore() {
    return {
        activities,
        msg,
        sendMsg,
        clearChat,
    };
}
