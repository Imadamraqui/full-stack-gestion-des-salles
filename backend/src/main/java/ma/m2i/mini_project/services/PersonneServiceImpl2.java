package ma.m2i.mini_project.services;

import jakarta.transaction.Transactional;
import ma.m2i.mini_project.dao.PersonneDao;
import ma.m2i.mini_project.entities.Personne;
import ma.m2i.mini_project.dto.PersonneRequestDTO;
import ma.m2i.mini_project.dto.PersonneResponseDTO;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PersonneServiceImpl2 implements PersonneService {

    private final PersonneDao personneRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;

    @Autowired
    public PersonneServiceImpl2(PersonneDao personneRepository, BCryptPasswordEncoder passwordEncoder, ModelMapper modelMapper) {
        this.personneRepository = personneRepository;
        this.passwordEncoder = passwordEncoder;
        this.modelMapper = modelMapper;
    }

    @Override
    public PersonneResponseDTO authenticate(PersonneRequestDTO personneRequestDTO) {
        // Recherche de l'utilisateur avec l'email
        Personne personne = personneRepository.findByEmail(personneRequestDTO.getEmail());

        if (personne != null && passwordEncoder.matches(personneRequestDTO.getPassword(), personne.getPassword())) {
            // Authentification réussie
            return new PersonneResponseDTO(personne.getId(),
                    personne.getEmail(),
                    personne.getRespo().toString(),
                    personne.getPrenom(),
                    personne.getNom());
        } else {
            // Authentification échouée, retour d'une exception ou d'une erreur appropriée
            throw new RuntimeException("Email ou mot de passe incorrect");
        }
    }




    @Override
    @Transactional
    public PersonneResponseDTO addProfessor(PersonneRequestDTO personneRequestDTO) {
        // Vérifier si un utilisateur existe déjà avec cet email
        if (personneRepository.findByEmail(personneRequestDTO.getEmail()) != null) {
            throw new IllegalArgumentException("Un utilisateur avec cet email existe déjà.");
        }

        // Création du professeur
        Personne professeur = new Personne();
        professeur.setNom(personneRequestDTO.getNom());
        professeur.setPrenom(personneRequestDTO.getPrenom());
        professeur.setEmail(personneRequestDTO.getEmail());
        professeur.setPassword(passwordEncoder.encode(personneRequestDTO.getPassword())); // Crypter le mot de passe
        professeur.setCIN(personneRequestDTO.getCIN());
        professeur.setTelephone(personneRequestDTO.getTelephone());
        professeur.setVille(personneRequestDTO.getVille());
        professeur.setCodePostal(personneRequestDTO.getCodePostal());
        professeur.setGrade(personneRequestDTO.getGrade());
        professeur.setBirthday(personneRequestDTO.getBirthday()); // Ajout de la date de naissance
        professeur.setRespo(Personne.Responsabilite.Professeur); // Définir le rôle comme "Professeur"
        professeur.setSOM(personneRequestDTO.getSOM());
        professeur.setAdresse(personneRequestDTO.getAdresse());
        // Sauvegarde en base
        Personne savedProfessor = personneRepository.save(professeur);

        // Conversion en DTO pour la réponse
        return new PersonneResponseDTO(
                savedProfessor.getId(),
                savedProfessor.getEmail(),
                savedProfessor.getRespo().toString(),
                savedProfessor.getPrenom(),
                savedProfessor.getNom(),
                savedProfessor.getCIN(),
                savedProfessor.getTelephone(),
                savedProfessor.getVille(),
                savedProfessor.getCodePostal(),
                savedProfessor.getGrade(),
                savedProfessor.getBirthday(),
                savedProfessor.getPassword(),
                savedProfessor.getBanque(),
                savedProfessor.getAdresse(),
                savedProfessor.getSOM()// Ajout de la date de naissance
        );
    }

    @Override
    public List<Personne> searchProfesseur(String query) {
        return personneRepository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCaseOrEmailContainingIgnoreCase(query, query, query);
    }
    @Override
    @Transactional
    public PersonneResponseDTO updateEmailAndPassword(Long id, PersonneRequestDTO personneRequestDTO) {
        // Vérifier si l'utilisateur existe
        Personne personne = personneRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Utilisateur non trouvé"));

        // Vérifier si l'email est déjà utilisé par un autre utilisateur
        if (!personne.getEmail().equals(personneRequestDTO.getEmail()) &&
                personneRepository.findByEmail(personneRequestDTO.getEmail()) != null) {
            throw new IllegalArgumentException("Cet email est déjà utilisé.");
        }

        // Mettre à jour les champs
        personne.setEmail(personneRequestDTO.getEmail());
        personne.setPassword(passwordEncoder.encode(personneRequestDTO.getPassword())); // Crypter le mot de passe

        // Sauvegarder la mise à jour
        Personne updatedPerson = personneRepository.save(personne);

        // Retourner la réponse DTO
        return new PersonneResponseDTO(
                updatedPerson.getId(),
                updatedPerson.getEmail(),
                updatedPerson.getRespo().toString(),
                updatedPerson.getPrenom(),
                updatedPerson.getNom()
        );
    }


    @Override
    public List<Personne> getAllPersonnes() {
        // Récupère toutes les personnes de la base de données
        return personneRepository.findAll();
    }
}
