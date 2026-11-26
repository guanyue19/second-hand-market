<template>
  <div class="app">
    <header class="nav">
      <router-link to="/" class="logo">校园二手市场</router-link>
      <nav class="links">
        <router-link to="/">首页</router-link>
        <router-link to="/cart">购物车</router-link>
        <router-link to="/orders">我的订单</router-link>
        <template v-if="userStore.isLogin">
          <router-link v-if="userStore.role === 2" to="/merchant">商家中心</router-link>
          <router-link v-if="userStore.role === 3" to="/admin">后台管理</router-link>
          <router-link to="/profile">个人中心</router-link>
          <a href="javascript:;" @click="logout">退出</a>
        </template>
        <template v-else>
          <router-link to="/login">登录</router-link>
          <router-link to="/register">注册</router-link>
        </template>
      </nav>
    </header>
    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<script setup>
import { useUserStore } from './store/user'
import { useRouter } from 'vue-router'

const userStore = useUserStore()
const router = useRouter()

const logout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style>
* { box-sizing: border-box; }
body { margin: 0; font-family: "Microsoft YaHei", sans-serif; background: #f5f6f8; color: #333; }
.app { min-height: 100vh; }
.nav {
  display: flex; align-items: center; justify-content: space-between;
  background: #409eff; color: #fff; padding: 0 24px; height: 56px;
}
.logo { color: #fff; font-size: 20px; font-weight: bold; text-decoration: none; }
.links a { color: #fff; text-decoration: none; margin-left: 18px; font-size: 15px; }
.links a:hover { opacity: 0.8; }
.main { max-width: 1200px; margin: 20px auto; padding: 0 16px; }
</style>
