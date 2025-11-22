import { createRouter, createWebHistory } from "vue-router";
import LoginPage from "../components/login.vue";
import DashboardPage from "../components/Dashboard.vue";
import ProfDashboard from "../components/ProfDashboard.vue";
import AdminDashboard from "../components/AdminDashboard.vue";

const routes = [
  { path: "/", name: "Login", component: LoginPage },
  { path: "/dashboard", name: "Dashboard", component: DashboardPage, meta: { requiresAuth: true } },
  { path: "/ProfDashboard", name: "ProfDashboard", component: ProfDashboard, meta: { requiresAuth: true, role: "Professeur" } },
  { path: "/AdminDashboard", name: "AdminDashboard", component: AdminDashboard, meta: { requiresAuth: true, role: "ChefDepartement" } },
];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

// 🚀 Vérification des accès AVANT la navigation
router.beforeEach((to, from, next) => {
  const user = JSON.parse(localStorage.getItem("user"));

  if (to.meta.requiresAuth && !user) {
    next("/"); // 🔴 Redirige vers login si non connecté
  } else if (to.meta.role && user?.respo !== to.meta.role) {
    next("/"); // 🔴 Redirige vers dashboard si rôle non autorisé
  } else {
    next(); // ✅ Autorise la navigation
  }
});

export default router;
