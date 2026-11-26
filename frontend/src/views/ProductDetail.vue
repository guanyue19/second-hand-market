<template>
  <div class="detail" v-if="p">
    <el-card>
      <div class="top">
        <div class="images">
          <img v-for="(img, i) in p.images" :key="i" :src="img" alt="" />
        </div>
        <div class="info">
          <h2>{{ p.name }}</h2>
          <p class="price">￥{{ p.price }} <del v-if="p.originalPrice">￥{{ p.originalPrice }}</del></p>
          <p>成色：{{ p.itemCondition }}　库存：{{ p.stock }}　销量：{{ p.salesCount }}</p>
          <p>商家：{{ p.merchantName }}（等级 {{ p.merchantLevel }}，好评率 {{ p.goodRate }}%）</p>
          <p>是否议价：{{ p.allowBargain ? '允许' : '不允许' }}</p>
          <p class="desc">{{ p.description }}</p>
          <div class="buy">
            <el-input-number v-model="qty" :min="1" :max="p.stock || 1" />
            <el-button type="primary" @click="addToCart">加入购物车</el-button>
          </div>
        </div>
      </div>
    </el-card>

    <el-card class="reviews">
      <template #header>商品评价</template>
      <el-empty v-if="!p.reviews || !p.reviews.length" description="暂无评价" />
      <div v-for="r in p.reviews" :key="r.id" class="review">
        <span class="stars">★{{ r.rating }}</span>
        <span>{{ r.content || '（无文字）' }}</span>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getProduct, addCart } from '../api'

const route = useRoute()
const p = ref(null)
const qty = ref(1)

const load = async () => {
  const res = await getProduct(route.params.id)
  p.value = res.data
}

const addToCart = async () => {
  await addCart({ productId: p.value.id, quantity: qty.value })
  ElMessage.success('已加入购物车')
}

onMounted(load)
</script>

<style scoped>
.top { display: flex; gap: 24px; }
.images { display: flex; gap: 10px; flex-wrap: wrap; width: 420px; }
.images img { width: 180px; height: 180px; object-fit: cover; border-radius: 6px; }
.info { flex: 1; }
.price { color: #f56c6c; font-size: 24px; font-weight: bold; }
.desc { color: #666; line-height: 1.7; }
.buy { margin-top: 20px; display: flex; gap: 12px; align-items: center; }
.reviews { margin-top: 16px; }
.review { padding: 8px 0; border-bottom: 1px solid #f0f0f0; }
.stars { color: #e6a23c; margin-right: 10px; }
</style>
