import axios from 'axios';

const api = axios.create({
  baseURL: 'http://localhost:8080/api/auth',
  withCredentials: true, // important for Spring Security session cookie
});

export const register = (data) => api.post('/register', data);
export const login = (data) => api.post('/login', data);
export const logout = () => api.post('/logout');
