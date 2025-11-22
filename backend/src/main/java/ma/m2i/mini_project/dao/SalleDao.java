package ma.m2i.mini_project.dao;

import ma.m2i.mini_project.entities.DescriptionsSalle;
import ma.m2i.mini_project.entities.Salle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface SalleDao extends JpaRepository<Salle, Long> {
//    Salle findByNumeroSalle(Long numeroSalle); // Pour authentification
List<Salle> findByNumeroSalleOrDescriptionsSalle_TypeSalle(Long numero, DescriptionsSalle.TypeSalle type);

}
