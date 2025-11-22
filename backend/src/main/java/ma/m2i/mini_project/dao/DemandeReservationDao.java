package ma.m2i.mini_project.dao;

import ma.m2i.mini_project.entities.DemandeReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DemandeReservationDao extends JpaRepository<DemandeReservation, Long> {
    boolean existsBySalleIdAndProfIdAndStatut(Long salleId, Long profId, DemandeReservation.Statut statut);
    List<DemandeReservation> findByProfId(Long profId);
    // ✅ Récupérer uniquement les réservations approuvées
    List<DemandeReservation> findByStatut(DemandeReservation.Statut statut);
    @Query("SELECT d.prof.nom, d.prof.prenom, COUNT(d) FROM DemandeReservation d GROUP BY d.prof ORDER BY COUNT(d) DESC LIMIT 5")
    List<Object[]> findTopProfesseurs();

    long countByStatut(DemandeReservation.Statut statut);
    boolean existsBySalleIdAndProfId(Long salleId, Long profId);
    boolean existsBySalleIdAndStatut(Long salleId, DemandeReservation.Statut statut);
    List<DemandeReservation> findBySalleIdAndStatut(Long salleId, DemandeReservation.Statut statut);

    boolean existsBySalleIdAndProfIdAndStatutNot(Long salleId, Long profId, DemandeReservation.Statut statut);





}
