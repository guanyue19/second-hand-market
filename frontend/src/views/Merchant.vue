<template>
  <el-card style="margin-bottom: 16px">
    <template #header>发布商品</template>
    <el-form :model="form" label-width="90px">
      <el-form-item label="商品名称">
        <el-input v-model="form.name" style="width: 400px" />
      </el-form-item>
      <el-form-item label="分类">
        <el-select v-model="form.categoryId" style="width: 200px">
          <el-option label="教材书籍" :value="1" />
          <el-option label="数码电子" :value="2" />
          <el-option label="生活用品" :value="3" />
          <el-option label="运动户外" :value="4" />
          <el-option label="服饰鞋包" :value="5" />
          <el-option label="图书文具" :value="6" />
          <el-option label="家电" :value="7" />
          <el-option label="美妆个护" :value="8" />
          <el-option label="乐器" :value="9" />
          <el-option label="宠物用品" :value="10" />
        </el-select>
      </el-form-item>
      <el-form-item label="原价 / 现价">
        <el-input-number v-model="form.originalPrice" :min="0" />
        <span style="margin: 0 8px">/</span>
        <el-input-number v-model="form.price" :min="0" />
      </el-form-item>
      <el-form-item label="库存">
        <el-input-number v-model="form.stock" :min="1" />
      </el-form-item>
      <el-form-item label="新旧程度">
        <el-select v-model="form.itemCondition" style="width: 200px">
          <el-option label="全新" value="全新" />
          <el-option label="九成新" value="九成新" />
          <el-option label="八成新" value="八成新" />
          <el-option label="七成新" value="七成新" />
        </el-select>
      </el-form-item>
      <el-form-item label="尺寸">
        <el-input v-model="form.size" style="width: 200px" />
      </el-form-item>
      <el-form-item label="允许议价">
        <el-switch v-model="form.allowBargain" :active-value="1" :inactive-value="0" />
      </el-form-item>
      <el-form-item label="使用说明">
        <el-input v-model="form.description" type="textarea" :rows="3" style="width: 500px" />
      </el-form-item>
      <el-form-item label="商品图片">
        <el-upload action="/api/upload" list-type="picture-card" :headers="headers" :on-success="onImg" :limit="5" multiple>
          <el-icon><Plus /></el-icon>
        </el-upload>
      </el-form-item>
      <el-button type="primary" @click="submit">提交（进入审核）</el-button>
    </el-form>
  </el-card>

  <el-card>
    <template #header>我的商品</template>
    <el-table :data="products">
      <el-table-column label="ID" prop="id" width="70" />
      <el-table-column label="名称" prop="name" />
      <el-table-column label="价格" width="100">
        <template #default="{ row }">￥{{ row.price }}</template>
      </el-table-column>
      <el-table-column label="库存" prop="stock" width="80" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">{{ pStatus(row.status) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="{ row }">
          <el-button v-if="row.status === 1" size="small" type="danger" text @click="off(row)">下架</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { publishProduct, getMyProducts, offProduct } from '../api'

const headers = computed(() => ({ Authorization: `Bearer ${localStorage.getItem('token')}` }))
const form = reactive({
  name: '', categoryId: 1, originalPrice: 0, price: 0, stock: 1,
  itemCondition: '九成新', size: '', description: '', allowBargain: 0, images: []
})
const products = ref([])

const P_STATUS = { 0: '待审核', 1: '已发布', 2: '锁定', 3: '已下架', 4: '交易完成', 5: '退货' }
const pStatus = (s) => P_STATUS[s] || '未知'

const onImg = (res) => {
  if (res && res.code === 0) {
    form.images.push(res.data.url)
  }
}

const load = async () => {
  const res = await getMyProducts()
  products.value = res.data || []
}

const submit = async () => {
  if (!form.name || !form.price || form.stock < 1) {
    ElMessage.warning('请填写商品名称、价格和库存')
    return
  }
  await publishProduct(form)
  ElMessage.success('发布成功，等待管理员审核')
  Object.assign(form, { name: '', originalPrice: 0, price: 0, stock: 1, description: '', images: [] })
  load()
}

const off = async (row) => {
  await offProduct(row.id)
  ElMessage.success('已下架')
  load()
}

onMounted(load)
</script>
