// src/api.js
import axios from "axios";
import { getToken } from "./auth"; // reuse your auth helper

const API = axios.create({
  baseURL: "http://localhost:8080", // your Spring Boot backend
});

// Add a request interceptor to include the token automatically
API.interceptors.request.use((config) => {
  const token = getToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export default API;
