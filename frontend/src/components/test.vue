<template>
    <div class="dashboard-container">
      <div class="sidebar">
        <h3>Menu Admin</h3>
        <ul class="menu-list">
          <li @click="showSection('reservations')">Demandes de réservation</li>
          <li @click="showSection('addProfessor')">Ajouter un professeur</li>
          <li @click="showSection('manageRooms')">Modifier les salles</li>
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
  
        <!-- Section : Ajouter un professeur -->
        <div v-if="currentSection === 'addProfessor'">
    <h3>Ajouter un professeur</h3>
    <form @submit.prevent="addProfessor">
      <div class="form-group">
        <label for="nom">Nom :</label>
        <input type="text" id="nom" v-model="newProfessor.nom" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="prenom">Prénom :</label>
        <input type="text" id="prenom" v-model="newProfessor.prenom" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="email">Email :</label>
        <input type="email" id="email" v-model="newProfessor.email" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="cin">CIN :</label>
        <input type="text" id="cin" v-model="newProfessor.CIN" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="telephone">Téléphone :</label>
        <input type="text" id="telephone" v-model="newProfessor.telephone" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="ville">Ville :</label>
        <input type="text" id="ville" v-model="newProfessor.ville" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="birthday">Date de naissance :</label>
        <input type="date" id="birthday" v-model="newProfessor.birthday" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="codePostal">Code Postal :</label>
        <input type="text" id="codePostal" v-model="newProfessor.codePostal" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="grade">Grade :</label>
        <input type="text" id="grade" v-model="newProfessor.grade" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="responsabilite">Responsabilité :</label>
        <input type="text" id="responsabilite" v-model="newProfessor.respo" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="banque">Nom de la banque :</label>
        <input type="text" id="banque" v-model="newProfessor.banque" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="password">Mot de passe :</label>
        <input type="password" id="password" v-model="newProfessor.password" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="adresse">Adresse :</label>
        <input type="text" id="adresse" v-model="newProfessor.adresse" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="som">SOM :</label>
        <input type="text" id="som" v-model="newProfessor.SOM" class="form-control" required />
      </div>
      <button type="submit" class="btn btn-primary">Ajouter</button>
    </form>
  </div>
  
  
        <!-- Section : Modifier les salles -->
        <div v-if="currentSection === 'manageRooms'">
          <h3>Modifier les salles</h3>
          <button class="btn btn-primary mb-3" @click="showAddRoomForm = true">Ajouter une salle</button>
  
          <!-- Liste des salles -->
          <table class="table table-bordered">
            <thead>
              <tr>
                <th>Numéro de salle</th>
                <th>Type</th>
                <th>Capacité</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="room in rooms" :key="room.id">
                <td>{{ room.numeroSalle }}</td>
                <td>{{ room.descriptionsSalle?.typeSalle || 'Non défini' }}</td>
                <td>{{ room.descriptionsSalle?.capacite || 'Non défini' }}</td>
                <td>
                  <button class="btn btn-warning" @click="editRoom(room)">Modifier</button>
                  <button class="btn btn-danger" @click="deleteRoom(room.id)">Supprimer</button>
                </td>
              </tr>
            </tbody>
          </table>
  
          <!-- Liste des matériels -->
          <h3>Liste des Matériels</h3>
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
  
  <!-- Formulaire pour ajouter un matériel -->
  <div class="add-materiel-form">
    <h4>Ajouter un matériel</h4>
    <form @submit.prevent="addMateriel">
      <div class="form-group">
        <label for="roomId">Numéro de salle :</label>
        <select id="roomId" v-model="materielForm.roomId" class="form-control" required>
          <option v-for="room in rooms" :key="room.id" :value="room.id">{{ room.numeroSalle }}</option>
        </select>
      </div>
      <div class="form-group">
        <label for="nomMateriel">Nom du matériel :</label>
        <input
          type="text"
          id="nomMateriel"
          v-model="materielForm.nomMateriel"
          class="form-control"
          required
        />
      </div>
      <div class="form-group">
        <label for="quantite">Quantité :</label>
        <input type="number" id="quantite" v-model="materielForm.quantite" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="dispoMateriel">Statut :</label>
        <select id="dispoMateriel" v-model="materielForm.dispoMateriel" class="form-control" required>
          <option :value="true">Disponible</option>
          <option :value="false">Non disponible</option>
        </select>
      </div>
      <button type="submit" class="btn btn-primary">Ajouter</button>
    </form>
  </div>
  
  
          <!-- Formulaire pour ajouter/modifier une salle -->
          <div v-if="showAddRoomForm">
            <h4 v-if="editingRoom">Modifier la salle</h4>
            <h4 v-else>Ajouter une salle</h4>
            <form @submit.prevent="saveRoom">
              <div class="form-group">
                <label for="numeroSalle">Numéro de salle :</label>
                <input type="text" id="numeroSalle" v-model="roomForm.numeroSalle" class="form-control" required />
              </div>
              <div class="form-group">
                <label for="typeSalle">Type de salle :</label>
                <select id="typeSalle" v-model="roomForm.descriptionsSalle.typeSalle" class="form-control" required>
                  <option value="mecanique">Mécanique</option>
                  <option value="optique">Optique</option>
                  <option value="thermodynamique">Thermodynamique</option>
                </select>
              </div>
              <div class="form-group">
                <label for="capacite">Capacité :</label>
                <input type="number" id="capacite" v-model="roomForm.descriptionsSalle.capacite" class="form-control" required />
              </div>
              <button type="submit" class="btn btn-primary">{{ editingRoom ? 'Modifier' : 'Ajouter' }}</button>
            </form>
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
    </div>
    
  </template>

<template>
    <div class="dashboard-container">
      <div class="sidebar">
        <h3>Menu Admin</h3>
        <ul class="menu-list">
          <li @click="showSection('reservations')">Demandes de réservation</li>
          <li @click="showSection('addProfessor')">Ajouter un professeur</li>
          <li @click="showSection('manageRooms')">Modifier les salles</li>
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
  
        <!-- Section : Ajouter un professeur -->
        <div v-if="currentSection === 'addProfessor'">
    <h3>Ajouter un professeur</h3>
    <form @submit.prevent="addProfessor">
      <div class="form-group">
        <label for="nom">Nom :</label>
        <input type="text" id="nom" v-model="newProfessor.nom" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="prenom">Prénom :</label>
        <input type="text" id="prenom" v-model="newProfessor.prenom" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="email">Email :</label>
        <input type="email" id="email" v-model="newProfessor.email" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="cin">CIN :</label>
        <input type="text" id="cin" v-model="newProfessor.CIN" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="telephone">Téléphone :</label>
        <input type="text" id="telephone" v-model="newProfessor.telephone" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="ville">Ville :</label>
        <input type="text" id="ville" v-model="newProfessor.ville" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="birthday">Date de naissance :</label>
        <input type="date" id="birthday" v-model="newProfessor.birthday" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="codePostal">Code Postal :</label>
        <input type="text" id="codePostal" v-model="newProfessor.codePostal" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="grade">Grade :</label>
        <input type="text" id="grade" v-model="newProfessor.grade" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="responsabilite">Responsabilité :</label>
        <input type="text" id="responsabilite" v-model="newProfessor.respo" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="banque">Nom de la banque :</label>
        <input type="text" id="banque" v-model="newProfessor.banque" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="password">Mot de passe :</label>
        <input type="password" id="password" v-model="newProfessor.password" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="adresse">Adresse :</label>
        <input type="text" id="adresse" v-model="newProfessor.adresse" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="som">SOM :</label>
        <input type="text" id="som" v-model="newProfessor.SOM" class="form-control" required />
      </div>
      <button type="submit" class="btn btn-primary">Ajouter</button>
    </form>
  </div>
  
        <!-- Section : Modifier les salles -->
        <div v-if="currentSection === 'manageRooms'">
            <h3>Modifier les salles</h3>
          <button class="btn btn-primary mb-3" @click="showAddRoomForm = true">Ajouter une salle</button>
  
          <!-- Liste des salles -->
          <table class="table table-bordered">
            <thead>
              <tr>
                <th>Numéro de salle</th>
                <th>Type</th>
                <th>Capacité</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="room in rooms" :key="room.id">
                <td>{{ room.numeroSalle }}</td>
                <td>{{ room.descriptionsSalle?.typeSalle || 'Non défini' }}</td>
                <td>{{ room.descriptionsSalle?.capacite || 'Non défini' }}</td>
                <td>
                  <button class="btn btn-warning" @click="editRoom(room)">Modifier</button>
                  <button class="btn btn-danger" @click="deleteRoom(room.id)">Supprimer</button>
                </td>
              </tr>
            </tbody>
          </table>
  
          <!-- Liste des matériels -->
          <h3>Liste des Matériels</h3>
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
  
  <!-- Formulaire pour ajouter un matériel -->
  <div class="add-materiel-form">
    <h4>Ajouter un matériel</h4>
    <form @submit.prevent="addMateriel">
      <div class="form-group">
        <label for="roomId">Numéro de salle :</label>
        <select id="roomId" v-model="materielForm.roomId" class="form-control" required>
          <option v-for="room in rooms" :key="room.id" :value="room.id">{{ room.numeroSalle }}</option>
        </select>
      </div>
      <div class="form-group">
        <label for="nomMateriel">Nom du matériel :</label>
        <input
          type="text"
          id="nomMateriel"
          v-model="materielForm.nomMateriel"
          class="form-control"
          required
        />
      </div>
      <div class="form-group">
        <label for="quantite">Quantité :</label>
        <input type="number" id="quantite" v-model="materielForm.quantite" class="form-control" required />
      </div>
      <div class="form-group">
        <label for="dispoMateriel">Statut :</label>
        <select id="dispoMateriel" v-model="materielForm.dispoMateriel" class="form-control" required>
          <option :value="true">Disponible</option>
          <option :value="false">Non disponible</option>
        </select>
      </div>
      <button type="submit" class="btn btn-primary">Ajouter</button>
    </form>
  </div>
  
  
          <!-- Formulaire pour ajouter/modifier une salle -->
          <div v-if="showAddRoomForm">
            <h4 v-if="editingRoom">Modifier la salle</h4>
            <h4 v-else>Ajouter une salle</h4>
            <form @submit.prevent="saveRoom">
              <div class="form-group">
                <label for="numeroSalle">Numéro de salle :</label>
                <input type="text" id="numeroSalle" v-model="roomForm.numeroSalle" class="form-control" required />
              </div>
              <div class="form-group">
                <label for="typeSalle">Type de salle :</label>
                <select id="typeSalle" v-model="roomForm.descriptionsSalle.typeSalle" class="form-control" required>
                  <option value="mecanique">Mécanique</option>
                  <option value="optique">Optique</option>
                  <option value="thermodynamique">Thermodynamique</option>
                </select>
              </div>
              <div class="form-group">
                <label for="capacite">Capacité :</label>
                <input type="number" id="capacite" v-model="roomForm.descriptionsSalle.capacite" class="form-control" required />
              </div>
              <button type="submit" class="btn btn-primary">{{ editingRoom ? 'Modifier' : 'Ajouter' }}</button>
            </form>
          </div>        
  
        <!-- Section : Statistiques (DÉPLACÉE EN DEHORS DE manageRooms) -->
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