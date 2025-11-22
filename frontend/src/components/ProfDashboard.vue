<template>
  <div class="dashboard-container">
    <div class="sidebar">
      <h3>Menu</h3>
      <ul class="menu-list">
  <li @click="showSection('viewRooms')">Visualiser les salles</li>
  <li @click="showSection('myReservations')">Mes réservations</li> <!-- Ajouté ici -->
  <li @click="showSection('search')">Rechercher un prof ou une salle</li>
  <li @click="showSection('editProfile')">Modifier le profil</li>
</ul>

    </div>
    <div class="content">
    <!-- 📋 Liste des salles -->
    <div v-if="currentSection === 'viewRooms'">
        <h3>Liste des salles</h3>
        <table class="table table-bordered table-striped">
          <thead>
            <tr>
              <th>Numéro</th>
              <th>Type</th>
              <th>Capacité</th>
              <th>Disponibilité</th>
              <th>Matériel</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="salle in salles" :key="salle.id">
              <td>{{ salle.numeroSalle }}</td>
              <td>{{ salle.descriptionsSalle?.typeSalle || 'Non défini' }}</td>
              <td>{{ salle.descriptionsSalle?.capacite || 'Non défini' }}</td>
              <td>{{ salle.descriptionsSalle?.disponibilite ? 'Disponible' : 'Non disponible' }}</td>
              <td>
                <ul>
                  <li v-for="materiel in salle.materiels" :key="materiel.id">
                    {{ materiel.nomMateriel }} ({{ materiel.dispoMateriel ? 'Disponible' : 'Non disponible' }})
                  </li>
                </ul>
              </td>
              <td>
                <button class="btn btn-primary"
                  :disabled="isSubmitting || !salle.descriptionsSalle?.disponibilite"
                  @click="reserverSalle(salle.id)">
                  Réserver
                </button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

<!-- 🔎 Section de recherche -->
<div v-if="currentSection === 'search'">
  <h3>🔍 Rechercher une Salle</h3>
  <input
    type="text"
    class="form-control"
    placeholder="Numéro de salle ou Type de salle..."
    v-model="searchQuerySalle"
    @input="performSearchSalle"
  />
  <ul v-if="searchResultsSalle.length">
    <li v-for="result in searchResultsSalle" :key="result.id">
      Salle {{ result.numeroSalle }} - {{ result.descriptionsSalle?.typeSalle || "Non défini" }}
    </li>
  </ul>

  <h3>🔍 Rechercher un Professeur</h3>
  <input
    type="text"
    class="form-control"
    placeholder="Nom, Prénom ou Email du professeur..."
    v-model="searchQueryProf"
    @input="performSearchProf"
  />
  <ul v-if="searchResultsProf.length">
    <li v-for="prof in searchResultsProf" :key="prof.id">
      {{ prof.nom }} {{ prof.prenom }} - {{ prof.email }}
    </li>
  </ul>
</div>



      <div v-if="currentSection === 'myReservations'">
  <h3>Mes réservations</h3>
  <table class="table table-bordered table-striped">
    <thead>
      <tr>
        <th>Numéro de salle</th>
        <th>Date de réservation</th>
        <th>Statut</th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="reservation in myReservations" :key="reservation.id">
        <td>{{ reservation.salle?.numeroSalle || 'Non défini' }}</td>
        <td>{{ formatDate(reservation.date) }}</td>
        <td>{{ reservation.statut || 'En attente' }}</td>
      </tr>
    </tbody>
  </table>
</div>

       <!-- ✏️ Modifier le profil -->
       <div v-if="currentSection === 'editProfile'">
        <h3>Modifier le profil</h3>
        <form @submit.prevent="updateProfile">
          <div class="form-group">
            <label for="email">Nouvel Email :</label>
            <input type="email" id="email" v-model="updatedProfile.email" class="form-control" required />
          </div>
          <div class="form-group">
            <label for="password">Nouveau Mot de Passe :</label>
            <input type="password" id="password" v-model="updatedProfile.password" class="form-control" required />
          </div>
          <button type="submit" class="btn btn-primary">Mettre à jour</button>
        </form>
      </div>


      <!-- Messagerie -->
      <div v-if="currentSection === 'messaging'">
        <h3>Messagerie</h3>
        <textarea v-model="message" placeholder="Tapez votre message..." class="form-control"></textarea>
        <button @click="sendMessage" class="btn btn-success mt-3">Envoyer</button>
      </div>
    </div>
  </div>
</template>

<script>
import Swal from "sweetalert2";

export default {
  name: "ProfDashboard",
  data() {
    return {
      currentSection: "viewRooms", // Section par défaut
      isSubmitting: false, // État pour éviter les clics multiples
      myReservations: [], // Liste des réservations du professeur
      salles: [], // Liste des salles
      searchQuery: "", // Champ de recherche
      searchResults: [], // Résultats de la recherche
        // ✅ Récupération dynamique du profil
    profile: {
      name: "",
      email: "",
    },
      message: "", // Message de la messagerie
      searchQuerySalle: "",
    searchResultsSalle: [],
    searchQueryProf: "",
    searchResultsProf: [],
    updatedProfile: {
      email: "",   // ✅ Évite l'erreur de lecture sur email
      password: "" // ✅ Évite l'erreur de lecture sur password
    },
    };
  },
  methods: {
    // Changer de section
    showSection(section) {
      this.currentSection = section;
      if (section === "myReservations") {
        this.fetchMyReservations();
      }
      if (section === "editProfile") {
      const user = JSON.parse(localStorage.getItem("user"));
      if (user) {
        this.updatedProfile.email = user.email;
        this.updatedProfile.password = "";
      }
    }
    },

    // Récupérer les réservations du professeur
    fetchMyReservations() {
  const profId = JSON.parse(localStorage.getItem("user")).id;

  fetch(`http://localhost:8081/api/reservations/prof/${profId}`)
    .then(response => response.json())
    .then(data => {
      this.myReservations = data.filter(res => res.statut !== "REFUSE"); // ✅ Supprime les rejets
    })
    .catch(error => {
      console.error("Erreur :", error);
      Swal.fire("Erreur", "Impossible de récupérer vos réservations.", "error");
    });
},



    // Récupération des salles
    fetchSalles() {
      fetch("http://localhost:8081/api/salles")
        .then((response) => {
          if (!response.ok) {
            throw new Error("Erreur lors de la récupération des salles.");
          }
          return response.json();
        })
        .then((data) => {
          console.log("Salles reçues :", data);
          this.salles = data;
        })
        .catch((error) => {
          console.error(error);
          Swal.fire({
            title: "Erreur",
            text: "Impossible de récupérer les salles.",
            icon: "error",
            confirmButtonText: "OK",
          });
        });
    },

    // Réserver une salle
    reserverSalle(salleId) {
  this.isSubmitting = true;
  const profId = JSON.parse(localStorage.getItem("user")).id; // Récupérer l'ID du professeur connecté

  fetch(`http://localhost:8081/api/reservations/${salleId}/${profId}`, {
    method: "POST",
  })
    .then(response => {
      this.isSubmitting = false;
      if (!response.ok) {
        return response.text().then(text => {
          throw new Error(text || "Erreur lors de la réservation.");
        });
      }
      return response.json();
    })
    .then(data => {
      Swal.fire({
        title: "Réservation en attente",
        text: `Votre demande pour la salle ${data.salle.numeroSalle} a été enregistrée et est en attente d'approbation.`,
        icon: "info",
        confirmButtonText: "OK",
      });
    })
    .catch(error => {
      this.isSubmitting = false;
      Swal.fire({
        title: "Erreur",
        text: error.message || "Vous avez déjà réservé cette salle.",
        icon: "error",
        confirmButtonText: "OK",
      });
    });
},



    // Formater une date pour un affichage lisible
    formatDate(date) {
      const options = {
        year: "numeric",
        month: "long",
        day: "numeric",
        hour: "2-digit",
        minute: "2-digit",
      };
      return new Date(date).toLocaleDateString("fr-FR", options);
    },

    // Rechercher des résultats dans les salles
    performSearch() {
      this.searchResults = this.salles.filter((item) =>
        item.nom.toLowerCase().includes(this.searchQuery.toLowerCase())
      );
    },

    // Mettre à jour le profil (exemple simplifié)
    updateProfile() {
    const userId = JSON.parse(localStorage.getItem("user")).id; // Récupérer l'ID de l'utilisateur connecté

    fetch(`http://localhost:8081/api/personnes/${userId}/update`, {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(this.updatedProfile),
    })
    .then(response => {
      if (!response.ok) throw new Error("Erreur lors de la mise à jour.");
      return response.json();
    })
    .then(data => {
      Swal.fire("Succès", "Profil mis à jour avec succès !", "success");
      localStorage.setItem("user", JSON.stringify(data)); // Mettre à jour les infos locales
    })
    .catch(error => {
      Swal.fire("Erreur", "Impossible de mettre à jour le profil.", "error");
      console.error(error);
    });
  },

    // Envoyer un message
    sendMessage() {
      Swal.fire({
        title: "Message envoyé",
        text: this.message,
        icon: "success",
        confirmButtonText: "OK",
      });
      this.message = "";
    },
    performSearchSalle() {
    if (this.searchQuerySalle.length < 2) {
      this.searchResultsSalle = [];
      return;
    }

    fetch(`http://localhost:8081/api/salles/search?query=${this.searchQuerySalle}`)
      .then((response) => response.json())
      .then((data) => {
        this.searchResultsSalle = data;
      })
      .catch((error) => {
        console.error("Erreur lors de la recherche des salles :", error);
      });
  },

  // 📌 Recherche d'un professeur par nom, prénom ou email
  performSearchProf() {
    if (this.searchQueryProf.length < 2) {
      this.searchResultsProf = [];
      return;
    }

    fetch(`http://localhost:8081/api/personnes/search?query=${this.searchQueryProf}`)
      .then((response) => response.json())
      .then((data) => {
        this.searchResultsProf = data;
      })
      .catch((error) => {
        console.error("Erreur lors de la recherche des professeurs :", error);
      });
  },
  },

  mounted() {
    const user = JSON.parse(localStorage.getItem("user")); // 📌 Récupère les infos stockées du profil

  if (user) {
    this.updatedProfile.email = user.email; // ✅ Remplit l'email avec les données existantes
    this.updatedProfile.password = ""; // ✅ Réinitialise le champ password
  }
    this.fetchSalles(); // Charge les salles dès le chargement de la page
  },
};
</script>

<style scoped>
h3 {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 20px;
  color: #2c3e50;
}

.table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 20px;
}

.table th,
.table td {
  padding: 15px;
  text-align: left;
  border: 1px solid #ddd;
}

.table th {
  background-color: #2c3e50;
  color: #fff;
}

.table tr:nth-child(even) {
  background-color: #f9f9f9;
}

.table tr:hover {
  background-color: #f1f1f1;
}

/* Conteneur principal pour le tableau de bord */
.dashboard-container {
  display: flex;
  min-height: 100vh;
  background-color: #f4f5f7; /* Couleur de fond douce */
  font-family: Arial, sans-serif;
}

/* Barre latérale */
.sidebar {
  width: 250px;
  background-color: #2c3e50; /* Couleur sombre */
  color: #ffffff;
  padding: 20px;
  border-right: 2px solid #34495e;
  box-shadow: 2px 0 5px rgba(0, 0, 0, 0.1);
}

.sidebar h3 {
  margin-bottom: 20px;
  font-size: 18px;
  text-align: center;
  color: #ecf0f1;
}

.menu-list {
  list-style: none;
  padding: 0;
  margin: 0;
}

.menu-list li {
  padding: 15px 10px;
  margin-bottom: 5px;
  background-color: #34495e;
  color: #ecf0f1;
  cursor: pointer;
  border-radius: 5px;
  text-align: center;
  transition: background-color 0.3s ease;
}

.menu-list li:hover {
  background-color: #1abc9c;
  color: #ffffff;
  text-decoration: none;
}

/* Section de contenu principal */
.content {
  flex-grow: 1;
  padding: 30px;
  background-color: #ffffff;
  border-radius: 10px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
}

/* Table */
.table {
  margin-top: 20px;
  width: 100%;
  border-collapse: collapse;
}

.table thead {
  background-color: #2c3e50;
  color: #ffffff;
}

.table thead th {
  padding: 10px;
  text-align: left;
  font-weight: bold;
}

.table tbody tr:nth-child(even) {
  background-color: #f9f9f9;
}

.table tbody tr:nth-child(odd) {
  background-color: #ffffff;
}

.table tbody td {
  padding: 10px;
  border: 1px solid #ddd;
}

.table tbody tr:hover {
  background-color: #f1f1f1;
}

.btn-primary {
  background-color: #3498db;
  border: none;
  color: white;
  padding: 8px 15px;
  border-radius: 5px;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.btn-primary:hover {
  background-color: #2980b9;
}

.btn-primary:disabled {
  background-color: #ccc;
  cursor: not-allowed;
}

/* Boutons supplémentaires */
.btn-success {
  background-color: #27ae60;
  border: none;
  color: white;
  padding: 8px 15px;
  border-radius: 5px;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.btn-success:hover {
  background-color: #219150;
}

/* Champs de formulaire */
.form-control {
  width: 100%;
  padding: 10px;
  margin-bottom: 15px;
  border: 1px solid #ccc;
  border-radius: 5px;
}

textarea.form-control {
  resize: none;
  height: 100px;
}

/* Titres */
h3 {
  font-size: 24px;
  font-weight: bold;
  color: #2c3e50;
  margin-bottom: 20px;
  border-bottom: 2px solid #eaeaea;
  padding-bottom: 10px;
}

/* Adaptatif pour mobiles */
@media (max-width: 768px) {
  .dashboard-container {
    flex-direction: column;
  }

  .sidebar {
    width: 100%;
    text-align: center;
    border-right: none;
    border-bottom: 2px solid #34495e;
  }

  .content {
    padding: 20px;
  }

  .table {
    font-size: 14px;
  }
}
</style>
