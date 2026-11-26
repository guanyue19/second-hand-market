<template>
  <div class="auth-card">
    <h2>登录</h2>
    <el-form :model="form" label-width="80px">
      <el-form-item label="用户名">
        <el-input v-model="form.username" placeholder="用户名" />
      </el-form-item>
      <el-form-item label="密码">
        <el-input v-model="form.password" type="password" show-password placeholder="密码" />
      </el-form-item>
      <el-form-item label="验证码">
        <div class="captcha-row">
          <el-input v-model="form.captchaCode" placeholder="验证码" />
          <img class="captcha" :src="captchaImg" @click="refresh" alt="验证码" />
        </div>
      </el-form-item>
      <el-button type="primary" style="width: 100%" @click="submit">登录</el-button>
      <p class="tip">还没有账号？<router-link to="/register">去注册</router-link></p>
    </el-form>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getCaptcha, login } from '../api'
import { useUserStore } from '../store/user'

const router = useRouter()
const userStore = useUserStore()
const form = reactive({ username: '', password: '', captchaKey: '', captchaCode: '' })
const captchaImg = ref('')

const refresh = async () => {
  const res = await getCaptcha()
  form.captchaKey = res.data.captchaKey
  captchaImg.value = res.data.captchaImage
}

const submit = async () => {
  if (!form.username || !form.password || !form.captchaCode) {
    ElMessage.warning('请填写完整信息')
    return
  }
  const res = await login(form)
  userStore.setLogin(res.data.token, res.data.user)
  ElMessage.success('登录成功')
  router.push('/')
}

onMounted(refresh)
</script>

<style scoped>
.auth-card { max-width: 420px; margin: 60px auto; background: #fff; padding: 32px; border-radius: 8px; }
.captcha-row { display: flex; gap: 10px; width: 100%; }
.captcha { height: 40px; width: 120px; cursor: pointer; border: 1px solid #dcdfe6; border-radius: 4px; }
.tip { margin-top: 12px; text-align: center; color: #888; }
</style>
