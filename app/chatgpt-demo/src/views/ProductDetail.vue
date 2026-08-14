<template>
    <div>
        <el-page-header @back="goBack" content="商品详情" style="margin-bottom: 16px;">
        </el-page-header>
        <el-card shadow="hover" v-if="product.storeId">
            <div class="detail-wrap">
                <!-- 图片占位符 -->
                <div class="detail-img" :style="imgStyle">
                    <span class="img-char">{{ product.storeName.charAt(0) }}</span>
                    <span class="img-tip">商品图片(占位符)</span>
                </div>
                <!-- 商品信息 -->
                <div class="detail-info">
                    <div class="detail-name">{{ product.storeName }}</div>
                    <div class="detail-tags">
                        <el-tag>{{ product.storeCategory }}</el-tag>
                        <el-tag :type="product.storeStatus == 1 ? 'success' : 'info'">
                            {{ product.storeStatus == 1 ? '在售' : '下架' }}
                        </el-tag>
                    </div>
                    <div class="detail-price">
                        <span class="price-label">价格</span>
                        <span class="price-num">¥{{ product.storePrice }}</span>
                    </div>
                    <div class="detail-stock">
                        库存: <b>{{ product.storeStock }}</b> 件
                    </div>
                    <div class="detail-desc">
                        <div class="desc-title">商品描述</div>
                        <p>{{ product.storeDescription }}</p>
                    </div>
                    <div class="detail-buy">
                        <el-button type="primary" size="large" @click="askAiBuy">AI 帮我下单</el-button>
                    </div>
                </div>
            </div>
        </el-card>
        <el-empty v-else description="商品不存在"></el-empty>
    </div>
</template>

<script>
import { ref, reactive, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import { ElMessage } from "element-plus";
import axios from "axios";
import { useChatStore } from '../stores/chat'

export default {
    setup() {
        const route = useRoute();
        const router = useRouter();
        const chat = useChatStore();

        const product = reactive({});

        const loadProduct = () => {
            axios.get('/api/store/detail', { params: { id: route.params.id } }).then((obj) => {
                var result = obj.data;
                if (result.code == 200 && result.data) {
                    Object.assign(product, result.data);
                }
            });
        };
        onMounted(loadProduct);

        const imgStyle = {
            background: 'linear-gradient(135deg,#667eea,#764ba2)',
        };

        const goBack = () => {
            router.push('/store');
        };

        // 跳回首页并把商品名填进 AI 助手,引导下单
        const askAiBuy = () => {
            router.push('/index');
            ElMessage.success('已打开 AI 助手,请确认下单信息');
            setTimeout(() => {
                chat.msg.value = `我要买 1 件「${product.storeName}」`;
            }, 300);
        };

        return {
            product,
            imgStyle,
            goBack,
            askAiBuy,
        };
    },
};
</script>

<style scoped>
.detail-wrap {
    display: flex;
    gap: 30px;
}
.detail-img {
    width: 360px;
    height: 360px;
    border-radius: 10px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    flex-shrink: 0;
}
.img-char {
    font-size: 90px;
    color: rgba(255, 255, 255, 0.9);
    font-weight: 700;
}
.img-tip {
    color: rgba(255, 255, 255, 0.8);
    font-size: 13px;
    margin-top: 8px;
}
.detail-info {
    flex: 1;
}
.detail-name {
    font-size: 22px;
    font-weight: 700;
}
.detail-tags {
    margin: 12px 0;
    display: flex;
    gap: 8px;
}
.detail-price {
    background: #fff7f5;
    padding: 12px 16px;
    border-radius: 8px;
    margin: 8px 0;
}
.price-label {
    color: #999;
    font-size: 13px;
    margin-right: 12px;
}
.price-num {
    color: #ee5a24;
    font-size: 28px;
    font-weight: 700;
}
.detail-stock {
    margin: 10px 0;
    color: #666;
}
.detail-desc {
    margin-top: 16px;
}
.desc-title {
    font-weight: 600;
    margin-bottom: 6px;
}
.detail-desc p {
    color: #666;
    line-height: 1.8;
}
.detail-buy {
    margin-top: 24px;
}
</style>
