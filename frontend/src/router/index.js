import { createRouter, createWebHistory } from "vue-router";
import Login from "../pages/Login.vue";
import Register from "../pages/Register.vue";
import AdminDashboard from "../pages/AdminDashboard.vue";
import SeekerDashboard from "../pages/SeekerDashboard.vue";
import AdminReportDashboard from "../pages/AdminReportDashboard.vue";

const routes = [
  {
    path: "/login",
    name: "Login",
    component: Login,
  },
  {
    path: "/register",
    name: "Register",
    component: Register,
  },
  {
    path: "/admin-dashboard",
    name: "AdminDashboard",
    component: AdminDashboard,
    meta: { requiresAuth: true, role: "ADMIN" }, // 👈 restrict to ADMIN
  },
  {
    path: "/seeker-dashboard",
    name: "SeekerDashboard",
    component: SeekerDashboard,
    meta: { requiresAuth: true, role: "SEEKER" }, // 👈 restrict to SEEKER
  },
  {
  path: "/admin-reports",
  name: "AdminReportDashboard",
  component: AdminReportDashboard,
  meta: { requiresAuth: true, role: "ADMIN" },
},
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

// ✅ Global Navigation Guard
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem("token");
  const role = localStorage.getItem("role");

  if (to.meta.requiresAuth) {
    if (!token) {
      // Not logged in
      return next("/login");
    }
    if (to.meta.role && to.meta.role !== role) {
      // Role mismatch → redirect to own dashboard
      if (role === "ADMIN") return next("/admin-dashboard");
      if (role === "SEEKER") return next("/seeker-dashboard");
      return next("/login");
    }
  }

  next();
});

export default router;
