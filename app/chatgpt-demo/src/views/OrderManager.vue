<template>
    <div>
        <div class="crumbs">
            <el-breadcrumb separator="/">
                <el-breadcrumb-item>
                    <el-icon><Tickets /></el-icon> 我的订单
                </el-breadcrumb-item>
            </el-breadcrumb>
        </div>
        <div class="container">
            <div class="handle-box">
                <el-input v-model="query.productName" placeholder="按商品名查询" class="handle-input mr10"
                    @keyup.enter="handleSearch"></el-input>
                <el-button type="primary" @click="handleSearch">查询</el-button>
                <el-button @click="handleReset">重置</el-button>
            </div>
            <el-table :data="tableData" border class="table" header-cell-class-name="table-header">
                <el-table-column prop="orderNo" label="订单号" width="220"></el-table-column>
                <el-table-column label="商品" min-width="220">
                    <template #default="scope">
                        <div v-for="(item, i) in scope.row.items" :key="i" class="product-cell">
                            {{ item.orderItemProductName }} × {{ item.orderItemCount }}
                            <span class="item-price">¥{{ item.orderItemPrice }}</span>
                        </div>
                    </template>
                </el-table-column>
                <el-table-column prop="orderTotalAmount" label="订单总额(元)" width="120" align="center"></el-table-column>
                <el-table-column label="状态" width="100" align="center">
                    <template #default="scope">
                        <el-tag :type="statusType(scope.row.orderStatus)">
                            {{ statusText(scope.row.orderStatus) }}
                        </el-tag>
                    </template>
                </el-table-column>
                <el-table-column prop="orderCreateTime" label="建单时间" width="180" align="center"></el-table-column>
            </el-table>
        </div>
    </div>
</template>

<script>
import { ref, reactive, onMounted } from "vue";
import axios from "axios";
import { useUserStore } from '../stores/user'

export default {
    setup() {
        const userStore = useUserStore();
        const userId = userStore.currentUserId();
        const query = reactive({ productName: "" });
        const tableData = ref([]);

        const getData = () => {
            axios.get('/api/order/my', {
                params: { userId, productName: query.productName || null }
            }).then((obj) => {
                var result = obj.data;
                if (result.code == 200) {
                    tableData.value = result.data || [];
                }
            });
        };
        onMounted(getData);

        const handleSearch = () => {
            getData();
        };
        const handleReset = () => {
            query.productName = "";
            getData();
        };

        const statusText = (s) => {
            const map = { PENDING: "待支付", PAID: "已支付", SHIPPED: "已发货", COMPLETED: "已完成", CANCELLED: "已取消" };
            return map[s] || s;
        };
        const statusType = (s) => {
            const map = { PENDING: "warning", PAID: "primary", SHIPPED: "success", COMPLETED: "success", CANCELLED: "info" };
            return map[s] || "info";
        };

        return {
            query,
            tableData,
            handleSearch,
            handleReset,
            statusText,
            statusType,
        };
    },
};
</script>

<style scoped>
.crumbs {
    margin-bottom: 20px;
}
.container {
    padding: 20px;
    background: #fff;
    border-radius: 6px;
}
.handle-box {
    margin-bottom: 20px;
}
.handle-input {
    width: 220px;
    display: inline-block;
}
.mr10 {
    margin-right: 10px;
}
.product-cell {
    line-height: 1.8;
}
.item-price {
    color: #999;
    font-size: 12px;
    margin-left: 8px;
}
</style>
