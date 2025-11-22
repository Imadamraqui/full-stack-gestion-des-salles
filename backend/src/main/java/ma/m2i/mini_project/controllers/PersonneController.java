package ma.m2i.mini_project.controllers;

import ma.m2i.mini_project.dto.LoginRequestDTO;
import ma.m2i.mini_project.dto.PersonneRequestDTO;
import ma.m2i.mini_project.dto.PersonneResponseDTO;
import ma.m2i.mini_project.entities.Personne;
import ma.m2i.mini_project.services.PersonneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/personnes")
@CrossOrigin("http://localhost:8080/")
public class PersonneController {

    private final PersonneService personneService;
    private final BCryptPasswordEncoder passwordEncoder;

    @Autowired
    public PersonneController(PersonneService personneService, BCryptPasswordEncoder passwordEncoder) {
        this.personneService = personneService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Méthode pour l'authentification de l'utilisateur.
     *
     //* @param personneRequestDTO les informations de l'utilisateur pour l'authentification
     * @return un DTO contenant les informations de réponse après authentification
     */
    @PostMapping("/login")
    public ResponseEntity<PersonneResponseDTO> authenticate(@RequestBody PersonneRequestDTO personneRequestDTO) {
        PersonneResponseDTO responseDTO = personneService.authenticate(personneRequestDTO);
        return ResponseEntity.ok(responseDTO);
    }



    /**
     * Méthode pour ajouter une nouvelle personne 
     *
//     * @param personneRequestDTO les informations de l'utilisateur à ajouter
     * @return un DTO contenant les informations de la personne ajoutée
     */
// Ajouter un professeur
    @PostMapping("/professors")
    public ResponseEntity<?> addProfessor(@RequestBody PersonneRequestDTO personneRequestDTO) {
        try {
            System.out.println("✅ Données reçues : " + personneRequestDTO);

            PersonneResponseDTO professor = personneService.addProfessor(personneRequestDTO);
            return ResponseEntity.ok(professor);
        } catch (IllegalArgumentException e) {
            System.err.println("❌ Erreur lors de l'ajout du professeur : " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<PersonneResponseDTO>> getAllPersonnes() {
        List<Personne> personnes = personneService.getAllPersonnes();
        List<PersonneResponseDTO> responseDTOs = personnes.stream()
                .map(personne -> new PersonneResponseDTO(
                        personne.getId(),
                        personne.getEmail(),
                        personne.getNom(),
                        personne.getPrenom(),
                        personne.getCIN(),
                        personne.getTelephone(),
                        personne.getAdresse(),
                        personne.getVille(),
                        personne.getCodePostal(),
                        personne.getBanque(),
                        personne.getGrade(),
                        personne.getSOM(),
                        personne.getRespo() != null ? personne.getRespo().toString() : null,
                        personne.getBirthday(),
                        personne.getPassword()
                ))
                .toList();

        return ResponseEntity.ok(responseDTOs);
    }

    @GetMapping("/search")
    public ResponseEntity<List<PersonneResponseDTO>> searchProfesseur(@RequestParam String query) {
        List<Personne> profs = personneService.searchProfesseur(query);
        List<PersonneResponseDTO> responseDTOs = profs.stream()
                .map(prof -> new PersonneResponseDTO(
                        prof.getId(),
                        prof.getEmail(),
                        prof.getRespo() != null ? prof.getRespo().toString() : null,
                        prof.getPrenom(),
                        prof.getNom()
                )).toList();
        return ResponseEntity.ok(responseDTOs);
    }
    @PutMapping("/{id}/update")
    public ResponseEntity<?> updateEmailAndPassword(@PathVariable Long id, @RequestBody PersonneRequestDTO personneRequestDTO) {
        try {
            PersonneResponseDTO updatedPerson = personneService.updateEmailAndPassword(id, personneRequestDTO);
            return ResponseEntity.ok(updatedPerson);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }



}
