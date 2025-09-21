<template>
  <div class="container">
    <h2>Register</h2>
    <form @submit.prevent="handleRegister">
      <input v-model="name" placeholder="Name" required />
      <input v-model="email" type="email" placeholder="Email" required />
      <input v-model="password" type="password" placeholder="Password" required />
      <select v-model="role" required>
        <option disabled value="">Select Role</option>
        <option value="ADMIN">ADMIN</option>
        <option value="SEEKER">SEEKER</option>
      </select> 
      <button type="submit">Register</button>
    </form>
    <p v-if="success" class="message success">{{ success }}</p>
    <p v-if="error" class="message error">{{ error }}</p>
    <p class="message">
      Already have an account? <router-link to="/login">Login</router-link>
    </p>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { register } from '../api/auth';

const name = ref('');
const email = ref('');
const password = ref('');
const role = ref('');
const success = ref('');
const error = ref('');

const handleRegister = async () => {
  try {
    await register({
      name: name.value,
      email: email.value,
      password: password.value,
      role: role.value
    });
    success.value = "Registration successful! Please login.";
    error.value = '';
  } catch {
    error.value = "Failed to register. Try again.";
    success.value = '';
  }
};
</script>
