<template>
  <el-card>
    <el-tabs v-model="tab">
      <el-tab-pane label="用户管理" name="users">
        <el-table :data="users">
          <el-table-column label="ID" prop="id" width="70" />
          <el-table-column label="用户名" prop="username" />
          <el-table-column label="姓名" prop="name" />
          <el-table-column label="角色" width="90">
            <template #default="{ row }">{{ roleText(row.role) }}</template>
          </el-table-column>
          <el-table-column label="状态" width="90">
            <template #default="{ row }">{{ userStatus(row.status) }}</template>
          </el-table-column>
          <el-table-column label="余额" width="100">
            <template #default="{ row }">￥{{ row.balance }}</template>
          </el-table-column>
          <el-table-column label="积分" prop="points" width="80" />
          <el-table-column label="操作" width="300">
            <template #default="{ row }">
              <el-button v-if="row.status === 0" size="small" type="success" @click="audit(row, true)">通过</el-button>
              <el-button size="small" @click="recharge(row)">充值</el-button>
              <el-button v-if="row.role === 2" size="small" @click="setLevel(row)">设置等级</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="商品审核" name="products">
        <el-table :data="products">
          <el-table-column label="ID" prop="id" width="70" />
          <el-table-column label="名称" prop="name" />
          <el-table-column label="价格" width="100">
            <template #default="{ row }">￥{{ row.price }}</template>
          </el-table-column>
          <el-table-column label="库存" prop="stock" width="80" />
          <el-table-column label="操作" width="160">
            <template #default="{ row }">
              <el-button size="small" type="success" @click="auditProduct(row, true)">通过</el-button>
              <el-button size="small" type="danger" @click="auditProduct(row, false)">拒绝</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>
  </el-card>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminUsers, adminAuditUser, adminRecharge, adminSetLevel, adminProducts, adminAuditProduct } from '../api'

const tab = ref('users')
const users = ref([])
const products = ref([])

const roleText = (r) => ({ 1: '普通用户', 2: '商家', 3: '管理员' }[r] || '未知')
const userStatus = (s) => ({ 0: '待审核', 1: '正常', 2: '封禁' }[s] || '未知')

const loadUsers = async () => {
  const res = await adminUsers({ page: 1, size: 100 })
  users.value = res.data.records || []
}

const loadProducts = async () => {
  const res = await adminProducts({ page: 1, size: 100 })
  products.value = res.data.records || []
}

const audit = async (row, approved) => {
  await adminAuditUser(row.id, approved)
  ElMessage.success('已审核')
  loadUsers()
}

const recharge = async (row) => {
  const { value } = await ElMessageBox.prompt('充值金额', '充值', { inputValue: '100' })
  await adminRecharge(row.id, Number(value))
  ElMessage.success('充值成功')
  loadUsers()
}

const setLevel = async (row) => {
  const { value } = await ElMessageBox.prompt('商家等级（1-5）', '设置等级', { inputValue: String(row.merchantLevel || 1) })
  await adminSetLevel(row.id, Number(value))
  ElMessage.success('等级已更新')
  loadUsers()
}

const auditProduct = async (row, approved) => {
  await adminAuditProduct(row.id, approved)
  ElMessage.success('已审核')
  loadProducts()
}

onMounted(() => {
  loadUsers()
  loadProducts()
})
</script>
