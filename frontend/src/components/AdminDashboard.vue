<template>
  <div class="dashboard-container">
    <div class="sidebar">
      <h3>Menu Admin</h3>
      <ul class="menu-list">
        <li @click="showSection('reservations')">📌Demandes de réservation</li>
        <li @click="showSection('manageRooms')">📌Liste des salles</li>
    
      
        <li @click="showSection('ajoutSalles')">📌 ajouter des salles</li>
        <li @click="showSection('ajoutMateriels')">📌 Ajouter des matériels</li>
        <li @click="showSection('editSalles')" v-if="editingRoom">✏️ Modifier une salle</li>
        <li @click="showSection('listeMateriels')" v-if="fetchMateriels">✏️ Liste des materiels</li>
        <li @click="showSection('statistiques')">📊 Statistiques</li>



        

      </ul>
    </div>

    <div class="content">
      <!-- Section : Demandes de réservation -->
      <div v-if="currentSection === 'reservations'">
        <h3>Demandes de réservation</h3>
        <table class="table">
          <thead>
            <tr>
              <th>Numéro de salle</th>
              <th>Professeur</th>
              <th>Statut</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="reservation in reservations" :key="reservation.id">
              <td>{{ reservation.salle?.numeroSalle || 'Non défini' }}</td>
              <td>{{ reservation.prof?.nom || 'Non défini' }} {{ reservation.prof?.prenom || '' }}</td>
              <td>{{ reservation.statut || 'En attente' }}</td>
              <td>
                <button
                  v-if="reservation.statut === 'enAttente'"
                  class="btn btn-success"
                  @click="approveReservation(reservation.id)"
                >
                  Approuver
                </button>
                <button
                  v-if="reservation.statut === 'enAttente'"
                  class="btn btn-danger"
                  @click="rejectReservation(reservation.id)"
                >
                  Rejeter
                </button>
                <span v-if="reservation.statut === 'approuve'" class="badge badge-success">Approuvé</span>
                <span v-if="reservation.statut === 'refuse'" class="badge badge-danger">Rejeté</span>
              </td>
            </tr>
          </tbody>
        </table>
            <!-- Bouton pour générer le fichier PDF et CSV -->
            <div class="download-section">
          <h4>📂 Télécharger la liste des réservations approuvées</h4>
          <button class="btn btn-primary" @click="generateReport('pdf')">📄 Télécharger en PDF</button>
          <button class="btn btn-secondary" @click="generateReport('csv')">📜 Télécharger en CSV</button>
          
          <!-- Lien pour télécharger le fichier généré -->
          <div v-if="generatedFile">
            <a :href="generatedFile" download="reservations" class="download-link">📥 Télécharger le fichier généré</a>
          </div>
        </div>
      </div>

      <!-- Section Liste des Matériels -->
<div v-if="currentSection === 'listeMateriels'">
    <h3>🛠️ Liste des Matériels</h3>

    <table class="table table-bordered">
        <thead>
            <tr>
                <th>Numéro de salle</th>
                <th>Nom du matériel</th>
                <th>Quantité</th>
                <th>Actions</th>
            </tr>
        </thead>
        <tbody>
            <template v-for="room in rooms" :key="room.id">
                <tr v-for="materiel in room.materiels" :key="materiel.id">
                    <td>{{ room.numeroSalle }}</td>
                    <td>{{ materiel.nomMateriel }}</td>
                    <td>{{ materiel.quantite || 0 }}</td>
                    <td>
                        <button class="btn btn-danger" @click="deleteMateriel(room.id, materiel.id)">Supprimer</button>
                    </td>
                </tr>
            </template>
        </tbody>
    </table>
</div>

  

   <!-- Section : Modifier les salles -->
<div v-if="currentSection === 'manageRooms'">
  <h3>Liste des salles</h3>

  <!-- Liste des salles -->
  <table class="table table-bordered">
    <thead>
      <tr>
        <th>Numéro de salle</th>
        <th>Type</th>
        <th>Capacité</th>
        <th>Disponibilité</th>
        <th>Actions</th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="room in rooms" :key="room.id">
        <td>{{ room.numeroSalle }}</td>
        <td>{{ room.descriptionsSalle?.typeSalle || 'Non défini' }}</td>
        <td>{{ room.descriptionsSalle?.capacite || 'Non défini' }}</td>
        <td>
          <span v-if="room.descriptionsSalle?.disponibilite" class="badge badge-success">Disponible</span>
          <span v-else class="badge badge-danger">Occupée</span>
        </td>
        <td>
  <button class="btn btn-warning" @click="editRoom(room)">Modifier</button>
  <button class="btn btn-danger" @click="deleteRoom(room.id)">Supprimer</button>
  <button 
    class="btn btn-primary"
    @click="libererSalle(room.id)" 
    :disabled="room.descriptionsSalle?.disponibilite"
  >
    Libérer
  </button>
</td>

      </tr>
    </tbody>
  </table>
</div>

<!-- Section : Ajouter une salle -->
<div v-if="currentSection === 'ajoutSalles'" class="d-flex justify-content-center align-items-center vh-100">
  <div class="card shadow-lg p-4 w-50" style="border-radius: 12px; background-color: #e3f2fd;">
    <h3 class="text-center text-dark fw-bold mb-4">
      <span style="color: #ff4757;">📌</span> Ajouter une salle
    </h3>

    <form @submit.prevent="saveRoom">
      <!-- Numéro de salle -->
      <div class="mb-3">
        <label for="numeroSalle" class="form-label fw-bold">Numéro de salle :</label>
        <input type="text" id="numeroSalle" v-model="roomForm.numeroSalle"
               class="form-control border-dark" required />
      </div>

      <!-- Type de salle -->
      <div class="mb-3">
        <label for="typeSalle" class="form-label fw-bold">Type de salle :</label>
        <select id="typeSalle" v-model="roomForm.descriptionsSalle.typeSalle"
                class="form-select border-dark" required>
          <option value="mecanique">Mécanique</option>
          <option value="optique">Optique</option>
          <option value="thermodynamique">Thermodynamique</option>
        </select>
      </div>

      <!-- Capacité -->
      <div class="mb-3">
        <label for="capacite" class="form-label fw-bold">Capacité :</label>
        <input type="number" id="capacite" v-model="roomForm.descriptionsSalle.capacite"
               class="form-control border-dark" required />
      </div>

      <!-- Statut -->
      <div class="mb-4">
        <label for="dispoMateriel" class="form-label fw-bold">Statut :</label>
        <select id="dispoMateriel" v-model="roomForm.disponibilite"
                class="form-select border-dark" required>
          <option :value="true">✅ Disponible</option>
          <option :value="false">❌ Non disponible</option>
        </select>
      </div>

      <!-- Bouton Ajouter -->
      <div class="d-grid">
        <button type="submit" class="btn btn-primary fw-bold shadow-sm">
          ➕ Ajouter
        </button>
      </div>
    </form>
  </div>
</div>

<!-- Section Modifier une Salle -->
<div v-if="currentSection === 'editSalles'" class="d-flex justify-content-center align-items-center vh-100">
  <div class="card shadow-lg p-4 w-50" style="border-radius: 12px; background-color: #f8f9fa;">
    <h3 class="text-center text-dark fw-bold mb-4">
      <span style="color: #ff4757;">✏️</span> Modifier la salle
    </h3>

    <form @submit.prevent="saveRoom">
      <!-- Numéro de salle -->
      <div class="mb-3">
        <label for="numeroSalle" class="form-label fw-bold">Numéro de salle :</label>
        <input type="text" id="numeroSalle" v-model="roomForm.numeroSalle"
               class="form-control border-dark" required />
      </div>

      <!-- Type de salle -->
      <div class="mb-3">
        <label for="typeSalle" class="form-label fw-bold">Type de salle :</label>
        <select id="typeSalle" v-model="roomForm.descriptionsSalle.typeSalle"
                class="form-select border-dark" required>
          <option value="mecanique">Mécanique</option>
          <option value="optique">Optique</option>
          <option value="thermodynamique">Thermodynamique</option>
        </select>
      </div>

      <!-- Capacité -->
      <div class="mb-3">
        <label for="capacite" class="form-label fw-bold">Capacité :</label>
        <input type="number" id="capacite" v-model="roomForm.descriptionsSalle.capacite"
               class="form-control border-dark" required />
      </div>

      <!-- Disponibilité -->
      <div class="mb-4">
        <label for="disponibilite" class="form-label fw-bold">Disponibilité :</label>
        <select id="disponibilite" v-model="roomForm.descriptionsSalle.disponibilite"
                class="form-select border-dark" required>
          <option :value="true">✅ Disponible</option>
          <option :value="false">❌ Non disponible</option>
        </select>
      </div>

      <!-- Boutons Modifier / Annuler -->
      <div class="d-flex justify-content-between">
        <button type="submit" class="btn btn-success fw-bold shadow-sm">
          ✅ Modifier
        </button>
        <button type="button" class="btn btn-secondary fw-bold shadow-sm" @click="showSection('manageRooms')">
          ❌ Annuler
        </button>
      </div>
    </form>
  </div>
</div>


<div v-if="currentSection === 'ajoutMateriels'" class="d-flex justify-content-center align-items-center vh-100">
  <div class="card shadow-lg p-4 w-50" style="border-radius: 12px; background-color: #e3f2fd;">
    <h3 class="text-center text-dark fw-bold mb-4">
      <span style="color: #ff4757;">📌</span> Ajouter un matériel
    </h3>

    <form @submit.prevent="addMateriel">
      <!-- Numéro de salle -->
      <div class="mb-3">
        <label for="roomId" class="form-label fw-bold">Numéro de salle :</label>
        <select id="roomId" v-model="materielForm.roomId" class="form-select border-dark" required>
          <option v-for="room in rooms" :key="room.id" :value="room.id">{{ room.numeroSalle }}</option>
        </select>
      </div>

      <!-- Nom du matériel -->
      <div class="mb-3">
        <label for="nomMateriel" class="form-label fw-bold">Nom du matériel :</label>
        <input type="text" id="nomMateriel" v-model="materielForm.nomMateriel"
               class="form-control border-dark" required />
      </div>

      <!-- Quantité -->
      <div class="mb-3">
        <label for="quantite" class="form-label fw-bold">Quantité :</label>
        <input type="number" id="quantite" v-model="materielForm.quantite"
               class="form-control border-dark" required />
      </div>

      <!-- Statut -->
      <div class="mb-4">
        <label for="dispoMateriel" class="form-label fw-bold">Statut :</label>
        <select id="dispoMateriel" v-model="materielForm.dispoMateriel" class="form-select border-dark" required>
          <option :value="true">✅ Disponible</option>
          <option :value="false">❌ Non disponible</option>
        </select>
      </div>

      <!-- Bouton Ajouter -->
      <div class="d-grid">
        <button type="submit" class="btn btn-primary fw-bold shadow-sm">
          ➕ Ajouter
        </button>
      </div>
    </form>
  </div>
</div>



    
<div v-if="currentSection === 'listeUtilisateurs'">
    <h3>📌 Liste des Utilisateurs</h3>
    <table class="table">
      <thead>
        <tr>
          <th>ID</th>
          <th>Nom</th>
          <th>Prénom</th>
          <th>Email</th>
          <th>Rôle</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="user in utilisateurs" :key="user.id">
          <td>{{ user.id }}</td>
          <td>{{ user.nom }}</td>
          <td>{{ user.prenom }}</td>
          <td>{{ user.email }}</td>
          <td>{{ user.respo }}</td>
        </tr>
      </tbody>
    </table>
  </div>

  <div v-if="currentSection === 'statistiques'">
  <h3>📊 Statistiques d'utilisation des locaux</h3>

  <p><strong>📌 Taux d'occupation des salles :</strong> {{ statistiques.tauxOccupation.toFixed(2) }}%</p>

  <h4>📌 Répartition des réservations :</h4>
  <ul>
    <li>🟠 En attente : {{ statistiques.reservationsParStatut?.enAttente || 0 }}</li>
    <li>🟢 Approuvées : {{ statistiques.reservationsParStatut?.approuvees || 0 }}</li>
    <li>🔴 Refusées : {{ statistiques.reservationsParStatut?.refusees || 0 }}</li>
  </ul>

  <h4>📌 Top 5 des Professeurs les plus actifs :</h4>
  <table class="table">
    <thead>
      <tr>
        <th>Professeur</th>
        <th>Total Réservations</th>
      </tr>
    </thead>
    <tbody>
      <tr v-for="prof in statistiques.topProfesseurs" :key="prof.nom">
        <td>{{ prof.nom }} {{ prof.prenom }}</td>
        <td>{{ prof.totalReservations }}</td>
      </tr>
    </tbody>
  </table>
</div>
    </div>
  </div>
  
</template>
  
  
<script>
import Swal from "sweetalert2";

export default {
  data() {
    return {
      currentSection: "reservations", // Section affichée par défaut
      utilisateurs: [],
      reservations: [], 
      generatedFile: null,// Liste des réservations
      rooms: [], // Liste des salles
      showAddRoomForm: false, // Affiche le formulaire d'ajout/modification de salle
      editingRoom: false, // Indique si une salle est en cours de modification
      statistiques: {
  tauxOccupation: 0,
  reservationsParStatut: { enAttente: 0, approuvees: 0, refusees: 0 },
  topProfesseurs: [],
},
      roomForm: {
        id: null,
        numeroSalle: "",
        descriptionsSalle: {
          typeSalle: "",
          capacite: 0,
          disponibilite: true, // Par défaut, une salle est disponible
        },
      },
      materielForm: {
        roomId: null,
        nomMateriel: "",
        quantite: 0,
        dispoMateriel: true,
      },
      newProfessor: {
        nom: "",
        prenom: "",
        email: "",
        CIN: "",
        telephone: "",
        ville: "",
        codePostal: "",
        grade: "",
        respo: "",
        banque: "",
        password: "",
        adresse: "",
        birthday: "",
        SOM: "",

      },
    };
  },
  methods: {
    // Changer la section affichée
    showSection(section) {
    this.currentSection = section;
    
    if (section === "reservations") this.fetchReservations();
    if (section === "manageRooms") this.fetchRooms();
    if (section === "statistiques") this.fetchStatistiques();
    
    // S'assurer qu'une salle est sélectionnée pour l'édition
    if (section === "editSalles" && !this.roomForm.id) {
        console.warn("Aucune salle sélectionnée pour modification !");
        return;
    }
},


    fetchUtilisateurs() {
      fetch("http://localhost:8081/api/utilisateurs")
        .then(response => response.json())
        .then(data => {
          this.utilisateurs = data;
        })
        .catch(error => console.error("Erreur lors de la récupération :", error));
    
  },
    generateReport(format) {
      fetch(`http://localhost:8081/api/reservations/export?format=${format}`)
        .then(response => response.blob())
        .then(blob => {
          this.generatedFile = window.URL.createObjectURL(blob);
          Swal.fire("Succès", `Le fichier ${format.toUpperCase()} est prêt !`, "success");
        })
        .catch(() => {
          Swal.fire("Erreur", "Impossible de générer le fichier.", "error");
        });
    },
    fetchStatistiques() {
  fetch("http://localhost:8081/api/statistiques")
    .then(response => response.json())
    .then(data => {
      console.log("📊 Statistiques reçues :", data);
      this.statistiques = data; // Stocke les statistiques récupérées
    })
    .catch(error => {
      console.error("Erreur :", error);
      Swal.fire("Erreur", "Impossible de récupérer les statistiques.", "error");
    });
},
libererSalle(salleId) {
  fetch(`http://localhost:8081/api/salles/${salleId}/liberer`, {
    method: "POST",
  })
    .then(response => {
      if (!response.ok) throw new Error("Erreur lors de la libération de la salle.");
      return response.text();
    })
    .then(() => {
      Swal.fire("Succès", "Salle libérée avec succès !", "success");
      this.fetchRooms();         // ✅ Rafraîchir la liste des salles
      this.fetchReservations();  // ✅ Mettre à jour la liste des réservations
    })
    .catch(error => {
      Swal.fire("Erreur", "Impossible de libérer la salle.", "error");
      console.error(error);
    });
},



    // Récupérer les réservations
    fetchReservations() {
      fetch("http://localhost:8081/api/reservations")
        .then((response) => {
          if (!response.ok) throw new Error("Erreur lors de la récupération des réservations.");
          return response.json();
        })
        .then((data) => {
          this.reservations = data;
        })
        .catch((error) => {
          Swal.fire("Erreur", error.message, "error");
        });
    },

    // Approuver une réservation
    approveReservation(reservationId) {
  fetch(`http://localhost:8081/api/reservations/approve/${reservationId}`, {
    method: "POST",
  })
    .then(response => {
      if (!response.ok) {
        return response.text().then(text => {
          throw new Error(text || "Erreur lors de l'approbation.");
        });
      }
      return response.json();
    })
    .then(() => {
      Swal.fire("Succès", "Réservation approuvée avec succès !", "success");
      this.fetchReservations();
      this.fetchRooms(); // ✅ Rafraîchir la liste des salles
    })
    .catch(error => {
      Swal.fire("Erreur", error.message || "Cette salle est déjà réservée pour un autre professeur.", "error");
    });
},


    // Rejeter une réservation
    rejectReservation(reservationId) {
  fetch(`http://localhost:8081/api/reservations/reject/${reservationId}`, {
    method: "POST",
  })
    .then(() => {
      Swal.fire("Succès", "Réservation rejetée avec succès !", "success");
      this.fetchReservations();  // ✅ Mettre à jour la liste dans l'Admin
      this.fetchRooms();         // ✅ Rafraîchir l’état des salles
    })
    .catch(error => {
      Swal.fire("Erreur", "Une erreur est survenue lors du rejet.", "error");
      console.error(error);
    });
},


    // Ajouter un professeur
    addProfessor() {
  // 🔍 Vérification et conversion de la date de naissance
  if (this.newProfessor.birthday) {
    let dateParts = this.newProfessor.birthday.split("-");
    this.newProfessor.birthday = `${dateParts[0]}-${dateParts[1]}-${dateParts[2]}`; // Forcer YYYY-MM-DD
  }

  console.log("🔍 Données envoyées :", JSON.stringify(this.newProfessor, null, 2));

  fetch("http://localhost:8081/api/professors", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(this.newProfessor),
  })
    .then((response) => {
      if (!response.ok) {
        return response.text().then((text) => {
          throw new Error(text || "Erreur lors de l'ajout du professeur.");
        });
      }
      return response.json();
    })
    .then((data) => {
      console.log("✅ Réponse API :", data);
      Swal.fire("Succès", "Professeur ajouté avec succès !", "success");
      this.newProfessor = {}; // Réinitialiser le formulaire après l'ajout
    })
    .catch((error) => {
      console.error("❌ Erreur :", error);
      Swal.fire("Erreur", error.message || "Une erreur est survenue lors de l'ajout du professeur.", "error");
    });
},



    // Récupérer les salles
    fetchRooms() {
      fetch("http://localhost:8081/api/salles")
        .then((response) => {
          if (!response.ok) throw new Error("Erreur lors de la récupération des salles.");
          return response.json();
        })
        .then((data) => {
          this.rooms = data;
        })
        .catch((error) => {
          Swal.fire("Erreur", error.message, "error");
        });
    },

    // Ajouter ou mettre à jour une salle
    saveRoom() {
      const url = this.editingRoom
        ? `http://localhost:8081/api/salles/${this.roomForm.id}`
        : "http://localhost:8081/api/salles";
      const method = this.editingRoom ? "PUT" : "POST";

      fetch(url, {
        method,
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(this.roomForm),
      })
        .then((response) => {
          if (!response.ok) throw new Error("Erreur lors de la sauvegarde de la salle.");
          Swal.fire(
            "Succès",
            this.editingRoom ? "Salle mise à jour avec succès !" : "Salle ajoutée avec succès !",
            "success"
          );
          this.fetchRooms(); // Rafraîchit la liste des salles
          this.resetRoomForm();
        })
        .catch((error) => {
          Swal.fire("Erreur", "Une erreur est survenue.", "error");
          console.error(error);
        });
    },

    // Réinitialiser le formulaire des salles
    resetRoomForm() {
      this.roomForm = {
        id: null,
        numeroSalle: "",
        descriptionsSalle: {
          typeSalle: "",
          capacite: 0,
          disponibilite: true,
        },
      };
      this.showAddRoomForm = false;
      this.editingRoom = false;
    },

    // Modifier une salle
    editRoom(room) {
      this.roomForm = { ...room };
      this.showAddRoomForm = true;
      this.editingRoom = true;
    },
  


    // Supprimer une salle
    deleteRoom(roomId) {
      Swal.fire({
        title: "Confirmation",
        text: "Êtes-vous sûr de vouloir supprimer cette salle ?",
        icon: "warning",
        showCancelButton: true,
        confirmButtonText: "Oui, supprimer",
        cancelButtonText: "Annuler",
      }).then((result) => {
        if (result.isConfirmed) {
          fetch(`http://localhost:8081/api/salles/${roomId}`, {
            method: "DELETE",
          })
            .then(() => {
              Swal.fire("Succès", "Salle supprimée avec succès !", "success");
              this.fetchRooms();
            })
            .catch((error) => {
              Swal.fire("Erreur", "Une erreur est survenue lors de la suppression.", "error");
              console.error(error);
            });
        }
      });
    },

    // Ajouter un matériel
    addMateriel() {
  const { roomId, nomMateriel, quantite, dispoMateriel } = this.materielForm;

  fetch(`http://localhost:8081/api/salles/${roomId}/materiels`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ nomMateriel, quantite, dispoMateriel }),
  })
    .then((response) => {
      if (!response.ok) throw new Error("Erreur lors de l'ajout du matériel.");
      return response.json();
    })
    .then(() => {
      Swal.fire("Succès", "Matériel ajouté avec succès !", "success");
      this.fetchRooms(); // Rafraîchir toutes les salles
      this.resetMaterielForm();
    })
    .catch((error) => {
      Swal.fire("Erreur", "Impossible d'ajouter le matériel.", "error");
      console.error(error);
    });
},

deleteMateriel(salleId, materielId) {
  fetch(`http://localhost:8081/api/salles/${salleId}/materiels/${materielId}`, {
    method: "DELETE",
  })
    .then((response) => response.text()) // Lire la réponse en texte
    .then((message) => {
      if (message.includes("Impossible de supprimer")) {
        Swal.fire("Erreur", message, "error");
      } else {
        Swal.fire("Succès", "Quantité mise à jour / Matériel supprimé.", "success");
        this.fetchRooms(); // Rafraîchir les données
      }
    })
    .catch((error) => {
      Swal.fire("Erreur", "Une erreur s'est produite.", "error");
      console.error(error);
    });
},

async fetchMateriels() {
        try {
            const response = await fetch("http://localhost:8081/api/materiels");
            if (!response.ok) throw new Error("Erreur lors du chargement des matériels");
            this.rooms = await response.json();
        } catch (error) {
            console.error("Erreur:", error);
        }
    },

    // Réinitialiser le formulaire des matériels
    resetMaterielForm() {
      this.materielForm = {
        roomId: null,
        nomMateriel: "",
        quantite: 0,
        dispoMateriel: true,
      };
    },
   
  },
  mounted() {
    this.fetchReservations();
    this.fetchRooms();
    this.fetchStatistiques();
    this.fetchUtilisateurs();

  },
};
</script>


  


  <style scoped>
/* Conteneur principal */
div {
  padding: 20px;
  background-color: #f9f9f9;
  font-family: Arial, sans-serif;
  border-radius: 10px;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
}

/* Titre */
h3 {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 20px;
  color: #2c3e50;
  text-align: center;
  border-bottom: 2px solid #e0e0e0;
  padding-bottom: 10px;
}

/* Tableau */
.table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 20px;
  background-color: #ffffff;
}

.table th,
.table td {
  padding: 15px;
  text-align: left;
  border: 1px solid #ddd;
  vertical-align: middle;
}

.table th {
  background-color: #2c3e50;
  color: #ffffff;
  font-weight: bold;
}

.table tr:nth-child(even) {
  background-color: #f9f9f9;
}

.table tr:hover {
  background-color: #f1f1f1;
}

/* Boutons */
.btn {
  padding: 8px 12px;
  font-size: 14px;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.btn-success {
  background-color: #27ae60;
  color: #ffffff;
}

.btn-success:hover {
  background-color: #219150;
}

.btn-danger {
  background-color: #e74c3c;
  color: #ffffff;
}

.btn-danger:hover {
  background-color: #c0392b;
}

/* Responsive */
@media (max-width: 768px) {
  .table th,
  .table td {
    padding: 10px;
    font-size: 14px;
  }

  .btn {
    padding: 6px 10px;
    font-size: 12px;
  }
}
.dashboard-container {
  display: flex;
  min-height: 100vh;
}

.sidebar {
  width: 250px;
  background-color: #2c3e50;
  color: #fff;
  padding: 20px;
}

.sidebar h3 {
  text-align: center;
}

.menu-list {
  list-style: none;
  padding: 0;
}

.menu-list li {
  padding: 10px 0;
  cursor: pointer;
  color: #1abc9c;
}

.menu-list li:hover {
  background-color: #1abc9c;
  color: #fff;
  border-radius: 5px;
}

.content {
  flex: 1;
  padding: 20px;
  background-color: #f4f4f4;
}
</style>

