<template>
  <el-card>
    <template #header>我的订单</template>
    <el-table :data="orders">
      <el-table-column label="订单号" prop="orderNo" width="210" />
      <el-table-column label="商品" prop="productName" />
      <el-table-column label="数量" prop="quantity" width="80" />
      <el-table-column label="金额" width="120">
        <template #default="{ row }">￥{{ row.totalAmount }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">{{ statusText(row.status) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="260">
        <template #default="{ row }">
          <el-button v-if="isBuyer(row) && row.status === 0" size="small" type="primary" @click="confirm(row)">确认收货</el-button>
          <el-button v-if="isBuyer(row) && row.status === 1" size="small" type="warning" @click="refund(row)">申请退货</el-button>
          <el-button v-if="isBuyer(row) && row.status === 1" size="small" @click="openReview(row)">评价</el-button>
          <template v-if="isMerchant(row) && row.status === 2">
            <el-button size="small" type="success" @click="handleRefundAudit(row, true)">同意退货</el-button>
            <el-button size="small" type="info" @click="handleRefundAudit(row, false)">拒绝</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <el-dialog v-model="reviewVisible" title="评价商品" width="420px">
    <el-rate v-model="review.rating" />
    <el-input v-model="review.content" type="textarea" :rows="3" placeholder="说说你的使用感受" style="margin-top: 12px" />
    <template #footer>
      <el-button @click="reviewVisible = false">取消</el-button>
      <el-button type="primary" @click="submitReview">提交</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyOrders, confirmOrder, refundOrder, auditRefund as auditRefundApi, reviewOrder } from '../api'
import { useUserStore } from '../store/user'

const userStore = useUserStore()
const orders = ref([])
const reviewVisible = ref(false)
const review = reactive({ orderId: null, rating: 5, content: '' })

const STATUS = { 0: '待收货', 1: '已完成', 2: '退货中', 3: '已退货' }
const statusText = (s) => STATUS[s] || '未知'
const isBuyer = (row) => row.buyerId === userStore.user?.id
const isMerchant = (row) => row.merchantId === userStore.user?.id

const load = async () => {
  const res = await getMyOrders()
  orders.value = res.data || []
}

const confirm = async (row) => {
  await confirmOrder(row.id)
  ElMessage.success('已确认收货')
  load()
}

const refund = async (row) => {
  const { value } = await ElMessageBox.prompt('请输入退货原因', '申请退货')
  await refundOrder(row.id, { reason: value || '' })
  ElMessage.success('退货申请已提交，等待商家审核')
  load()
}

const handleRefundAudit = async (row, approved) => {
  await auditRefundApi(row.id, approved)
  ElMessage.success(approved ? '已同意退货' : '已拒绝退货')
  load()
}

const openReview = (row) => {
  review.orderId = row.id
  review.rating = 5
  review.content = ''
  reviewVisible.value = true
}

const submitReview = async () => {
  await reviewOrder(review.orderId, { rating: review.rating, content: review.content })
  ElMessage.success('评价成功')
  reviewVisible.value = false
  load()
}

onMounted(load)
</script>
