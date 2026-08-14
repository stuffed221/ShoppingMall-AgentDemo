<template>
    <div>
        <!-- 顶部搜索栏 -->
        <div class="mall-top">
            <div class="mall-search">
                <el-input v-model="query.name" placeholder="搜索商品" size="large" class="search-input"
                    clearable @keyup.enter="handleSearch" @clear="handleSearch">
                    <template #prefix><el-icon><Search /></el-icon></template>
                </el-input>
                <el-button type="primary" size="large" @click="handleSearch">搜索</el-button>
            </div>
            <div class="mall-categories">
                <span class="cat-item" :class="{ active: !query.category }" @click="selectCategory('')">全部</span>
                <span v-for="c in categories" :key="c" class="cat-item"
                    :class="{ active: query.category === c }" @click="selectCategory(c)">{{ c }}</span>
            </div>
        </div>

        <!-- 库存最多:显眼专区 -->
        <div v-if="featured.length" class="featured-section">
            <div class="section-title">
                <el-icon><StarFilled /></el-icon> 热销爆款(库存充足)
            </div>
            <div class="featured-row">
                <div v-for="p in featured" :key="p.storeId" class="featured-card" @click="goDetail(p.storeId)">
                    <div class="featured-img" :style="imgStyle(p)">
                        <span class="img-char">{{ p.storeName.charAt(0) }}</span>
                        <span class="stock-badge">库存 {{ p.storeStock }}</span>
                    </div>
                    <div class="featured-info">
                        <div class="featured-name" :title="p.storeName">{{ p.storeName }}</div>
                        <div class="featured-price">¥{{ p.storePrice }}</div>
                    </div>
                </div>
            </div>
        </div>

        <!-- 商品网格 -->
        <div class="mall-grid">
            <div v-for="p in tableData" :key="p.storeId" class="product-card" @click="goDetail(p.storeId)">
                <div class="product-img" :style="imgStyle(p)">
                    <span class="img-char">{{ p.storeName.charAt(0) }}</span>
                </div>
                <div class="product-info">
                    <div class="product-name" :title="p.storeName">{{ p.storeName }}</div>
                    <div class="product-desc" :title="p.storeDescription">{{ p.storeDescription }}</div>
                    <div class="product-bottom">
                        <span class="product-price">¥{{ p.storePrice }}</span>
                        <span class="product-stock">库存 {{ p.storeStock }}</span>
                    </div>
                </div>
            </div>
            <el-empty v-if="!tableData.length" description="没有找到相关商品"></el-empty>
        </div>
    </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from "vue";
import { useRouter } from "vue-router";
import axios from "axios";

export default {
    setup() {
        const router = useRouter();
        const query = reactive({ name: "", category: "" });
        const categories = ["手机", "电脑", "数码配件", "家电", "运动户外", "食品", "美妆个护"];
        const tableData = ref([]);

        const getData = () => {
            axios.get('/api/store/search', { params: query }).then((obj) => {
                var result = obj.data;
                if (result.code == 200) {
                    tableData.value = result.data || [];
                }
            });
        };
        onMounted(getData);

        // 库存最多的前 3 个作为显眼专区(列表已按库存降序)
        const featured = computed(() => tableData.value.slice(0, 3));

        const handleSearch = () => { getData(); };
        const selectCategory = (c) => {
            query.category = c;
            getData();
        };

        // 图片占位符:按分类生成渐变色 + 商品名首字
        const imgStyle = (p) => {
            const map = {
                手机: 'linear-gradient(135deg,#667eea,#764ba2)',
                电脑: 'linear-gradient(135deg,#f093fb,#f5576c)',
                数码配件: 'linear-gradient(135deg,#4facfe,#00f2fe)',
                家电: 'linear-gradient(135deg,#43e97b,#38f9d7)',
                运动户外: 'linear-gradient(135deg,#fa709a,#fee140)',
                食品: 'linear-gradient(135deg,#f6d365,#fda085)',
                美妆个护: 'linear-gradient(135deg,#a18cd1,#fbc2eb)',
            };
            return { background: map[p.storeCategory] || 'linear-gradient(135deg,#30cfd0,#330867)' };
        };

        const goDetail = (id) => {
            router.push(`/product/${id}`);
        };

        return {
            query,
            categories,
            tableData,
            featured,
            handleSearch,
            selectCategory,
            imgStyle,
            goDetail,
        };
    },
};
</script>

<style scoped>
.mall-top {
    background: linear-gradient(90deg, #ff6b6b, #ee5a24);
    border-radius: 10px;
    padding: 24px 20px 14px;
    margin-bottom: 16px;
}
.mall-search {
    display: flex;
    justify-content: center;
    gap: 10px;
}
.search-input {
    max-width: 480px;
}
.mall-categories {
    display: flex;
    justify-content: center;
    gap: 18px;
    margin-top: 12px;
}
.cat-item {
    color: #fff;
    cursor: pointer;
    font-size: 14px;
    padding: 2px 10px;
    border-radius: 12px;
    transition: all 0.2s;
}
.cat-item:hover {
    background: rgba(255, 255, 255, 0.2);
}
.cat-item.active {
    background: #fff;
    color: #ee5a24;
    font-weight: 600;
}
.featured-section {
    margin-bottom: 16px;
}
.section-title {
    font-size: 16px;
    font-weight: 700;
    color: #ee5a24;
    margin-bottom: 10px;
}
.featured-row {
    display: flex;
    gap: 12px;
}
.featured-card {
    flex: 1;
    background: #fff;
    border-radius: 8px;
    overflow: hidden;
    cursor: pointer;
    transition: all 0.25s;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}
.featured-card:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 20px rgba(0, 0, 0, 0.15);
}
.featured-img {
    position: relative;
    height: 120px;
    display: flex;
    align-items: center;
    justify-content: center;
}
.img-char {
    font-size: 44px;
    color: rgba(255, 255, 255, 0.9);
    font-weight: 700;
}
.stock-badge {
    position: absolute;
    top: 8px;
    right: 8px;
    background: rgba(0, 0, 0, 0.55);
    color: #fff;
    font-size: 11px;
    padding: 2px 8px;
    border-radius: 10px;
}
.featured-info {
    padding: 10px 12px;
}
.featured-name {
    font-size: 14px;
    font-weight: 600;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}
.featured-price {
    color: #ee5a24;
    font-size: 18px;
    font-weight: 700;
    margin-top: 4px;
}
.mall-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    gap: 14px;
}
.product-card {
    background: #fff;
    border-radius: 8px;
    overflow: hidden;
    cursor: pointer;
    transition: all 0.25s;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}
.product-card:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 20px rgba(0, 0, 0, 0.14);
}
.product-img {
    height: 150px;
    display: flex;
    align-items: center;
    justify-content: center;
}
.product-info {
    padding: 10px 12px;
}
.product-name {
    font-size: 14px;
    font-weight: 600;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
}
.product-desc {
    font-size: 12px;
    color: #999;
    margin: 6px 0;
    height: 34px;
    overflow: hidden;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
}
.product-bottom {
    display: flex;
    justify-content: space-between;
    align-items: center;
}
.product-price {
    color: #ee5a24;
    font-size: 16px;
    font-weight: 700;
}
.product-stock {
    color: #999;
    font-size: 12px;
}
</style>
