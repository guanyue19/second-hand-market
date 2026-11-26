<template>
  <el-card style="margin-bottom: 16px">
    <template #header>我的钱包</template>
    <p class="balance">余额：￥{{ wallet.balance }}</p>
    <el-table :data="wallet.transactions">
      <el-table-column label="类型" width="120">
        <template #default="{ row }">{{ typeText(row.type) }}</template>
      </el-table-column>
      <el-table-column label="金额" width="140">
        <template #default="{ row }">{{ row.amount }}</template>
      </el-table-column>
      <el-table-column label="状态" width="100">
        <template #default="{ row }">{{ row.status === 0 ? '冻结' : '可用' }}</template>
      </el-table-column>
      <el-table-column label="备注" prop="remark" />
      <el-table-column label="时间" prop="createdAt" width="180" />
    </el-table>
  </el-card>

  <el-card>
    <template #header>我的积分</template>
    <p class="balance">积分：{{ points.points }}（100 积分 = 1 元）</p>
    <el-table :data="points.logs">
      <el-table-column label="变动" prop="changeValue" width="120" />
      <el-table-column label="原因" prop="reason" />
      <el-table-column label="时间" prop="createdAt" width="180" />
    </el-table>
  </el-card>
</template>

<script setup>
import { onMounted, reactive } from 'vue'
import { getWallet, getPoints } from '../api'

const wallet = reactive({ balance: 0, transactions: [] })
const points = reactive({ points: 0, logs: [] })

const typeText = (t) => ({ 1: '充值', 2: '消费冻结', 3: '货款收入', 4: '退款', 5: '手续费' }[t] || '未知')

onMounted(async () => {
  const w = await getWallet()
  wallet.balance = w.data.balance
  wallet.transactions = w.data.transactions || []
  const p = await getPoints()
  points.points = p.data.points
  points.logs = p.data.logs || []
})
</script>

<style scoped>
.balance { font-size: 18px; color: #409eff; font-weight: bold; }
</style>
