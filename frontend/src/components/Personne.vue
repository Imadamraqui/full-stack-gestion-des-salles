<template>
    <div class="container">
      <h1 class="text-center">Liste des Personnes</h1>
      <table class="table table-striped">
        <thead>
          <tr>
            <th>ID</th>
            <th>Nom</th>
            <th>Prénom</th>
            <th>Email</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="personne in personnes" :key="personne.id">
            <td>{{ personne.id }}</td>
            <td>{{ personne.nom }}</td>
            <td>{{ personne.prenom }}</td>
            <td>{{ personne.email }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </template>
  
  <script>
  export default {
    name: 'PersonneList', // Nom multi-mot pour respecter les bonnes pratiques
    data() {
      return {
        personnes: []
      };
    },
    methods: {
      getPersonnes() {
        fetch('http://localhost:8081/api/personnes') // Utilisation de l'API backend réelle
          .then(response => response.json())
          .then(data => {
            this.personnes = data;
          })
          .catch(error => {
            console.error('Erreur lors de la récupération des données:', error);
          });
      }
    },
    mounted() {
      this.getPersonnes(); // Appeler la méthode lors du montage du composant
    }
  };
  </script>
  
  <style scoped>
  .container {
    margin: 20px auto;
    max-width: 800px;
  }
  .text-center {
    text-align: center;
  }
  .table {
    width: 100%;
    border: 1px solid #ddd;
  }
  </style>
  