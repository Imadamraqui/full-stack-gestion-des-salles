<template>
  <div id="app">
    <nav v-if="isAuthenticated">
    
    </nav>
    <router-view /> <!-- Affiche le contenu en fonction de la route -->
  </div>
</template>

<script>
export default {
  name: "App",
  data() {
    return {
      isAuthenticated: !!localStorage.getItem("user"),
      userRole: JSON.parse(localStorage.getItem("user"))?.respo || "",
    };
  },
  methods: {
    logout() {
      localStorage.clear();
      this.$router.push("/");
    },
  },
};
</script>