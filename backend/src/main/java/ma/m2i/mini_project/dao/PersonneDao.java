package ma.m2i.mini_project.dao;

import ma.m2i.mini_project.entities.Personne;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface PersonneDao extends JpaRepository<Personne, Long> {
   Personne findByEmail(String email); // Pour authentification
   List<Personne> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrEmailContainingIgnoreCase(String nom, String prenom, String email);

}



//@Repository
//public interface MaterielSalleRepository extends JpaRepository<MaterielSalle, Long> {}
//
//@Repository
//public interface DemandeReservationRepository extends JpaRepository<DemandeReservation, Long> {}
//
//@Repository
//public interface DescriptionsSalleRepository extends JpaRepository<DescriptionsSalle, Long> {}