package ma.m2i.mini_project.services;

import ma.m2i.mini_project.dao.DemandeReservationDao;
import ma.m2i.mini_project.dao.SalleDao;
import ma.m2i.mini_project.entities.DemandeReservation;
import ma.m2i.mini_project.entities.Personne;
import ma.m2i.mini_project.entities.Salle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatistiquesService {

    private final DemandeReservationDao reservationDao;
    private final SalleDao salleDao;

    @Autowired
    public StatistiquesService(DemandeReservationDao reservationDao, SalleDao salleDao) {
        this.reservationDao = reservationDao;
        this.salleDao = salleDao;
    }

    public Map<String, Object> calculerStatistiques() {
        Map<String, Object> stats = new HashMap<>();

        // 1️⃣ Calcul du taux d'occupation des salles
        long totalSalles = salleDao.count();
        long totalReservationsApprouvees = reservationDao.countByStatut(DemandeReservation.Statut.approuve);
        double tauxOccupation = totalSalles > 0 ? ((double) totalReservationsApprouvees / totalSalles) * 100 : 0;

        // 2️⃣ Répartition des réservations par statut
        long enAttente = reservationDao.countByStatut(DemandeReservation.Statut.enAttente);
        long approuvees = totalReservationsApprouvees;
        long refusees = reservationDao.countByStatut(DemandeReservation.Statut.refuse);

        // 3️⃣ Top 5 des professeurs qui réservent le plus
        List<Object[]> topProfs = reservationDao.findTopProfesseurs();
        List<Map<String, Object>> topProfesseurs = new ArrayList<>();
        for (Object[] row : topProfs) {
            Map<String, Object> profData = new HashMap<>();
            profData.put("nom", row[0]);
            profData.put("prenom", row[1]);
            profData.put("totalReservations", row[2]);
            topProfesseurs.add(profData);
        }

        // Ajouter toutes les stats au Map
        stats.put("tauxOccupation", tauxOccupation);
        stats.put("reservationsParStatut", Map.of("enAttente", enAttente, "approuvees", approuvees, "refusees", refusees));
        stats.put("topProfesseurs", topProfesseurs);

        return stats;
    }

}
