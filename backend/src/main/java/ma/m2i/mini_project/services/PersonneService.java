package ma.m2i.mini_project.services;

import ma.m2i.mini_project.entities.Personne;
import ma.m2i.mini_project.dto.PersonneRequestDTO;
import ma.m2i.mini_project.dto.PersonneResponseDTO;
import java.util.List;

public interface PersonneService {

    // Méthode pour authentifier un utilisateur
    PersonneResponseDTO authenticate(PersonneRequestDTO personneRequestDTO);

    // Méthode pour récupérer toutes les personnes
    List<Personne> getAllPersonnes();

    PersonneResponseDTO addProfessor(PersonneRequestDTO personneRequestDTO);
    List<Personne> searchProfesseur(String query);
    PersonneResponseDTO updateEmailAndPassword(Long id, PersonneRequestDTO personneRequestDTO);



}
