<template>
    <div class="chat-panel">
        <div class="chat-header">
            <span><el-icon><ChatDotRound /></el-icon> AI 智能助手</span>
            <span class="chat-actions">
                <el-tooltip content="清空对话" placement="top">
                    <el-button link @click="chat.clearChat()"><el-icon><Delete /></el-icon></el-button>
                </el-tooltip>
            </span>
        </div>
        <div class="chat-greet">您好,{{ user.userName }},我是灯笼鱼商城智能助手</div>
        <div class="chat-body" ref="bodyRef">
            <el-timeline>
                <el-timeline-item v-for="(item, index) in chat.activities.value" :key="index"
                    :color="item.color || '#409eff'" :size="item.size" :type="item.type">
                    <div class="msg-content" v-html="renderMarkdown(item.content)"></div>
                    <div class="msg-time">{{ item.timestamp }}</div>
                </el-timeline-item>
            </el-timeline>
        </div>
        <div class="chat-input">
            <el-input v-model="chat.msg.value" placeholder="问我:推荐手机 / 我要买 iPhone / 查我的订单..."
                @keydown.enter="chat.sendMsg()" />
            <el-button type="primary" @click="chat.sendMsg()">发送</el-button>
        </div>
    </div>
</template>

<script>
import { ref, watch, nextTick } from "vue";
import { marked } from 'marked'
import { useChatStore } from '../stores/chat'
import { useUserStore } from '../stores/user'

export default {
    setup() {
        const userStore = useUserStore();
        const chat = useChatStore();
        const bodyRef = ref(null);

        const renderMarkdown = (content) => {
            return marked.parse(content);
        };

        // 新消息自动滚到底部
        watch(chat.activities, async () => {
            await nextTick();
            if (bodyRef.value) {
                bodyRef.value.scrollTop = bodyRef.value.scrollHeight;
            }
        }, { deep: true });

        return {
            user: userStore.user,
            chat,
            bodyRef,
            renderMarkdown,
        };
    },
};
</script>

<style scoped>
.chat-panel {
    display: flex;
    flex-direction: column;
    height: 100%;
    background: #fff;
    box-sizing: border-box;
    padding: 12px;
}
.chat-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    font-weight: 600;
    font-size: 15px;
    padding-bottom: 8px;
    border-bottom: 1px solid #eee;
}
.chat-actions {
    color: #999;
}
.chat-greet {
    font-size: 12px;
    color: #999;
    padding: 6px 0;
}
.chat-body {
    flex: 1;
    overflow-y: auto;
    padding: 8px 4px;
    border-top: 1px solid #f5f5f5;
    border-bottom: 1px solid #f5f5f5;
}
.chat-input {
    display: flex;
    gap: 8px;
    padding-top: 10px;
}
.msg-time {
    font-size: 12px;
    color: #aaa;
    margin-top: 4px;
}
/* markdown 基础样式 */
:deep(.el-timeline-item__content) {
    line-height: 1.6;
    font-size: 13px;
}
:deep(.el-timeline-item__content h1),
:deep(.el-timeline-item__content h2),
:deep(.el-timeline-item__content h3) {
    margin: 10px 0 6px 0;
    font-weight: 600;
}
:deep(.el-timeline-item__content p) {
    margin: 6px 0;
}
:deep(.el-timeline-item__content code) {
    background-color: #f5f5f5;
    padding: 2px 6px;
    border-radius: 4px;
    font-size: 0.9em;
    color: #e6a23c;
}
:deep(.el-timeline-item__content pre) {
    background-color: #f5f5f5;
    padding: 10px;
    border-radius: 6px;
    overflow-x: auto;
}
:deep(.el-timeline-item__content blockquote) {
    border-left: 4px solid #409eff;
    padding: 6px 10px;
    margin: 6px 0;
    color: #666;
    background-color: #f0f9ff;
    border-radius: 0 4px 4px 0;
}
:deep(.el-timeline-item__content table) {
    border-collapse: collapse;
    width: 100%;
    margin: 6px 0;
}
:deep(.el-timeline-item__content th),
:deep(.el-timeline-item__content td) {
    border: 1px solid #ddd;
    padding: 6px 10px;
    text-align: left;
}
:deep(.el-timeline-item__content th) {
    background-color: #f5f5f5;
}
</style>
