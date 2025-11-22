<template>
  <div class="login-wrapper">
    <div class="login-container">
      <div class="left-panel">
        <div class="logo-container">
          <img src="@/assets/ump.jpg" alt="Logo" class="logo" />
        </div>
      </div>

      <div class="right-panel">
        <div class="form-container">
          <h1 class="text-center mb-4">Connexion</h1>
          <form @submit.prevent="handleLogin">
            <div class="mb-3">
              <label for="email" class="form-label">Email :</label>
              <input type="email" id="email" v-model="email" class="form-control input-field" required />
            </div>
            <div class="mb-3">
              <label for="password" class="form-label">Mot de passe :</label>
              <input type="password" id="password" v-model="password" class="form-control input-field" required />
            </div>
            <button type="submit" class="btn btn-custom w-100">Se connecter</button>
          </form>
          <p v-if="errorMessage" class="error text-center mt-3">{{ errorMessage }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: "LoginPage",
  data() {
    return {
      email: "",
      password: "",
      errorMessage: "",
    };
  },
  methods: {
    async handleLogin() {
      try {
        const response = await fetch("http://localhost:8081/api/personnes/login", {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({ email: this.email, password: this.password }),
        });

        if (!response.ok) {
          let errorData;
          try {
            errorData = await response.json();
          } catch (e) {
            errorData = await response.text();
          }
          throw new Error(errorData.message || "Email ou mot de passe incorrect.");
        }

        const data = await response.json();
        localStorage.setItem("user", JSON.stringify(data));

        // 🔐 Sécurisation des redirections selon le rôle
        if (data.respo === "Professeur") {
          this.$router.push("/ProfDashboard");
        } else if (data.respo === "ChefDepartement") {
          this.$router.push("/AdminDashboard");
        } else {
          this.$router.push("/");
        }
      } catch (error) {
        this.errorMessage = error.message || "Une erreur s'est produite.";
      }
    },
  },
};
</script>

<style scoped>
/* Conteneur principal */
.login-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100vh; /* Utiliser toute la hauteur de l'écran */
  background: linear-gradient(135deg, #d9f2ff, #fafafb);
  padding: 0;
  margin: 0;
}

/* Conteneur du formulaire */
.login-container {
  display: flex;
  width: 950px;
  height: 550px;
  border-radius: 15px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.2);
}

/* Partie gauche : Logo */
.left-panel {
  flex: 1;
  background: linear-gradient(135deg, #ffffff, #ffffff);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  padding: 30px;
}

.logo {
  width: 180px;
  margin-bottom: 25px;
}

.app-name {
  font-size: 22px;
  font-weight: bold;
  color: white;
}

/* Partie droite : Formulaire */
.right-panel {
  flex: 1;
  background: #22303f;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px;
}

.form-container {
  width: 80%;
  text-align: center;
  color: white;
}

/* Champs de formulaire */
.input-field {
  width: 100%;
  padding: 12px;
  font-size: 16px;
  border-radius: 5px;
  background: transparent;
  border: 1px solid #ccc;
  color: white;
  transition: border 0.3s ease-in-out;
}

.input-field:focus {
  border-color: #00c6ff;
  box-shadow: 0 0 8px rgba(0, 198, 255, 0.5);
  outline: none;
}

/* Bouton stylisé */
.btn-custom {
  background: linear-gradient(135deg, #7fe6e6, #c4c9ee);
  color: rgb(85, 141, 255);
  font-weight: bold;
  padding: 12px;
  border-radius: 5px;
  transition: transform 0.2s, background 0.3s;
  font-size: 16px;
}

.btn-custom:hover {
  transform: scale(1.05);
  background: linear-gradient(135deg, #ffffff, #ffffff);
}

/* Message d'erreur */
.error {
  color: #ff6b6b;
  font-weight: bold;
}
</style>
