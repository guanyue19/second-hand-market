<template>
  <div>
    <el-card>
      <template #header>购物车</template>
      <el-table :data="items" @selection-change="onSelection">
        <el-table-column type="selection" width="50" />
        <el-table-column label="商品" prop="productName" />
        <el-table-column label="单价" width="120">
          <template #default="{ row }">￥{{ row.price }}</template>
        </el-table-column>
        <el-table-column label="数量" width="140" prop="quantity" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button size="small" type="danger" text @click="remove(row.id)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="foot">
        <span>已选 {{ selected.length }} 件，合计 ￥{{ total }}</span>
        <div>
          <span class="points">使用积分（100积分=1元）：</span>
          <el-input-number v-model="usePoints" :min="0" :max="myPoints" />
          <el-button type="danger" @click="checkout">一键下单</el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getCart, removeCart, createOrder, getPoints } from '../api'
import { useRouter } from 'vue-router'

const router = useRouter()
const items = ref([])
const selected = ref([])
const usePoints = ref(0)
const myPoints = ref(0)

const total = ref(0)
const onSelection = (rows) => {
  selected.value = rows
  total.value = rows.reduce((s, r) => s + r.price * r.quantity, 0).toFixed(2)
}

const load = async () => {
  const res = await getCart()
  items.value = res.data || []
  const pts = await getPoints()
  myPoints.value = pts.data.points || 0
}

const remove = async (id) => {
  await removeCart(id)
  await load()
}

const checkout = async () => {
  if (!selected.value.length) {
    ElMessage.warning('请选择商品')
    return
  }
  await createOrder({ cartItemIds: selected.value.map((i) => i.id), usePoints: usePoints.value })
  ElMessage.success('下单成功，货款已扣除')
  router.push('/orders')
}

onMounted(load)
</script>

<style scoped>
.foot { margin-top: 16px; display: flex; justify-content: space-between; align-items: center; }
.points { color: #e6a23c; margin-right: 8px; }
</style>
