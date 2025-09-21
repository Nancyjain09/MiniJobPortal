import axios from "axios";

const API_URL = "http://localhost:8080/api/auth"; // adjust if needed

export const login = async (data) => {
  const response = await axios.post(`${API_URL}/login`, data);
  const token = response.data.token;
  localStorage.setItem("token", token);
  return response.data;
};

export const register = async (data) => {
  return await axios.post(`${API_URL}/register`, data);
};

export const logout = () => {
  localStorage.removeItem("token");
  localStorage.removeItem("role");
};

export const getToken = () => localStorage.getItem("token");
export const getRole = () => localStorage.getItem("role");
