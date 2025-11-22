package ma.m2i.mini_project.services;

import ma.m2i.mini_project.dao.SalleDao;
import ma.m2i.mini_project.dto.MaterielDTO;
import ma.m2i.mini_project.dto.SalleDTO;
import ma.m2i.mini_project.entities.Salle;
import java.util.List;

public interface SalleService {

    List<Salle> getAllSalles();

    SalleDTO addSalle(SalleDTO salleDTO);

    SalleDTO updateSalle(Long salleId, SalleDTO salleDTO);

    void deleteSalle(Long salleId);

    MaterielDTO addMateriel(Long salleId, MaterielDTO materielDTO);

    List<Salle> searchSalle(String query);

    void libererSalle(Long salleId);



}