<template>
  <div class="auth-card">
    <h2>注册</h2>
    <el-form :model="form" label-width="90px">
      <el-form-item label="用户名">
        <el-input v-model="form.username" placeholder="用户名" />
      </el-form-item>
      <el-form-item label="密码">
        <el-input v-model="form.password" type="password" show-password placeholder="密码" />
      </el-form-item>
      <el-form-item label="姓名">
        <el-input v-model="form.name" placeholder="姓名" />
      </el-form-item>
      <el-form-item label="手机号">
        <el-input v-model="form.phone" placeholder="手机号" />
      </el-form-item>
      <el-form-item label="邮箱">
        <el-input v-model="form.email" placeholder="邮箱" />
      </el-form-item>
      <el-form-item label="城市">
        <el-input v-model="form.city" placeholder="城市" />
      </el-form-item>
      <el-form-item label="性别">
        <el-radio-group v-model="form.gender">
          <el-radio :value="0">男</el-radio>
          <el-radio :value="1">女</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="银行账号">
        <el-input v-model="form.bankAccount" maxlength="16" placeholder="16 位数字" />
      </el-form-item>
      <el-form-item label="角色">
        <el-radio-group v-model="form.role">
          <el-radio :value="1">普通用户</el-radio>
          <el-radio :value="2">商家</el-radio>
        </el-radio-group>
      </el-form-item>
      <template v-if="form.role === 2">
        <el-form-item label="营业执照">
          <UploadImage v-model="form.businessLicenseUrl" />
        </el-form-item>
        <el-form-item label="身份证">
          <UploadImage v-model="form.idCardUrl" />
        </el-form-item>
      </template>
      <el-form-item label="验证码">
        <div class="captcha-row">
          <el-input v-model="form.captchaCode" placeholder="验证码" />
          <img class="captcha" :src="captchaImg" @click="refresh" alt="验证码" />
        </div>
      </el-form-item>
      <el-button type="primary" style="width: 100%" @click="submit">注册</el-button>
    </el-form>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCaptcha, register } from '../api'
import UploadImage from '../components/UploadImage.vue'

const router = useRouter()
const form = reactive({
  username: '', password: '', name: '', phone: '', email: '', city: '',
  gender: 0, bankAccount: '', role: 1, businessLicenseUrl: '', idCardUrl: '',
  captchaKey: '', captchaCode: ''
})
const captchaImg = ref('')

const refresh = async () => {
  const res = await getCaptcha()
  form.captchaKey = res.data.captchaKey
  captchaImg.value = res.data.captchaImage
}

const submit = async () => {
  if (!form.username || !form.password || !form.name || !form.captchaCode) {
    ElMessage.warning('请填写必填项')
    return
  }
  await register(form)
  ElMessage.success('注册成功，请等待管理员审核')
  router.push('/login')
}

onMounted(refresh)
</script>

<style scoped>
.auth-card { max-width: 480px; margin: 40px auto; background: #fff; padding: 32px; border-radius: 8px; }
.captcha-row { display: flex; gap: 10px; width: 100%; }
.captcha { height: 40px; width: 120px; cursor: pointer; border: 1px solid #dcdfe6; border-radius: 4px; }
</style>
