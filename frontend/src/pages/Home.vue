<template>
  <div class="container">
    <h1>Welcome to My Hospital 👋</h1>
    <p>You are logged in as: <strong>{{ role }}</strong></p>

    <button @click="logout" class="btn">Logout</button>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'

const router = useRouter()
const role = ref('')

onMounted(() => {
  role.value = localStorage.getItem('role') || 'GUESTUSER'
})

const logout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('role')
  router.push('/login')
}
</script>

<style scoped>
.container {
  max-width: 500px;
  margin: 3rem auto;
  text-align: center;
}
.btn {
  margin-top: 2rem;
  background-color: #ef4444;
  color: white;
  border: none;
  padding: 0.6rem 1rem;
  border-radius: 6px;
  cursor: pointer;
}
</style>
