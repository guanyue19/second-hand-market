<template>
  <div>
    <div class="toolbar">
      <el-input v-model="query.keyword" placeholder="搜索商品名称" clearable style="width: 260px" @keyup.enter="load" />
      <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width: 150px">
        <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-select v-model="query.sortBy" style="width: 140px">
        <el-option label="按好评率" value="rating" />
        <el-option label="按价格" value="price" />
        <el-option label="按销量" value="sales" />
      </el-select>
      <el-select v-model="query.order" style="width: 110px">
        <el-option label="降序" value="desc" />
        <el-option label="升序" value="asc" />
      </el-select>
      <el-button type="primary" @click="load">搜索</el-button>
    </div>

    <div class="grid">
      <el-card v-for="p in list" :key="p.id" class="card" shadow="hover" @click="go(p.id)">
        <div class="img-box">
          <img :src="firstImage(p)" alt="" />
        </div>
        <div class="name">{{ p.name }}</div>
        <div class="meta">
          <span class="price">￥{{ p.price }}</span>
          <span class="sales">销量 {{ p.salesCount }}</span>
        </div>
        <div class="meta sub">
          <span>{{ p.merchantName }}</span>
          <span>好评率 {{ p.goodRate }}%</span>
        </div>
      </el-card>
    </div>

    <el-pagination
      v-model:current-page="query.page"
      :page-size="query.size"
      :total="total"
      layout="prev, pager, next, total"
      @current-change="load"
      class="pager"
    />
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { getProducts, getProduct } from '../api'

const router = useRouter()
const query = reactive({ keyword: '', categoryId: undefined, sortBy: 'rating', order: 'desc', page: 1, size: 12 })
const categories = [
  { id: 1, name: '教材书籍' }, { id: 2, name: '数码电子' }, { id: 3, name: '生活用品' },
  { id: 4, name: '运动户外' }, { id: 5, name: '服饰鞋包' }, { id: 6, name: '图书文具' },
  { id: 7, name: '家电' }, { id: 8, name: '美妆个护' }, { id: 9, name: '乐器' }, { id: 10, name: '宠物用品' }
]
const list = ref([])
const total = ref(0)
const firstImage = (p) => {
  return p._img || '/upload/demo.jpg'
}

const load = async () => {
  const params = { ...query, categoryId: query.categoryId || undefined }
  const res = await getProducts(params)
  list.value = res.data.records || []
  total.value = Number(res.data.total || 0)
  await Promise.all(list.value.map(async (p) => {
    try {
      const d = await getProduct(p.id)
      if (d.data && d.data.images && d.data.images.length) {
        p._img = d.data.images[0]
      }
    } catch (e) { /* ignore */ }
  }))
}

const go = (id) => router.push(`/product/${id}`)

onMounted(load)
</script>

<style scoped>
.toolbar { display: flex; gap: 10px; margin-bottom: 16px; flex-wrap: wrap; }
.grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; }
.card { cursor: pointer; }
.img-box { height: 150px; display: flex; align-items: center; justify-content: center; background: #f7f7f7; }
.img-box img { max-width: 100%; max-height: 150px; object-fit: cover; }
.name { margin: 10px 0 6px; font-size: 15px; min-height: 40px; }
.meta { display: flex; justify-content: space-between; align-items: center; }
.price { color: #f56c6c; font-size: 18px; font-weight: bold; }
.sales, .sub { color: #999; font-size: 12px; }
.pager { margin-top: 16px; justify-content: center; }
</style>
