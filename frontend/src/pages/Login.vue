<template>
  <div class="container">
    <h2>Login</h2>
    <form @submit.prevent="handleLogin">
      <input v-model="email" type="email" placeholder="Email" required />
      <input v-model="password" type="password" placeholder="Password" required />
      <button type="submit">Login</button>
    </form>
    <p v-if="error" class="message error">{{ error }}</p>
    <p class="message">
      Don’t have an account? <router-link to="/register">Register</router-link>
    </p>
  </div>
</template>

<script setup>
import { ref } from "vue";
import { login } from "../api/auth";
import { useRouter } from "vue-router";

const router = useRouter();
const email = ref("");
const password = ref("");
const error = ref("");

const handleLogin = async () => {
  try {
    const response = await login({
      email: email.value,
      password: password.value,
    });

    // Save token and role in localStorage
    localStorage.setItem("token", response.token);
    localStorage.setItem("role", response.role);


    // Redirect based on role
    if (response.role === "ADMIN") {
      router.push("/admin-dashboard");
    } else if (response.role === "SEEKER") {
      router.push("/seeker-dashboard");
    } else {
      error.value = "Unknown role. Please contact support.";
    }
  } catch {
    error.value = "Invalid email or password.";
  }
};
</script>
