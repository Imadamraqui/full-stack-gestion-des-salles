package ma.m2i.mini_project.controllers;

import ma.m2i.mini_project.dao.SalleDao;
import ma.m2i.mini_project.dto.DescriptionsSalleDTO;
import ma.m2i.mini_project.dto.MaterielDTO;
import ma.m2i.mini_project.dto.SalleDTO;
import ma.m2i.mini_project.entities.MaterielSalle;
import ma.m2i.mini_project.entities.Salle;
import ma.m2i.mini_project.services.SalleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/salles")
@CrossOrigin("http://localhost:8080/")
public class SalleController {

    private final SalleService salleService;
    private final SalleDao salleDao;
    @Autowired
    public SalleController(SalleService salleService,SalleDao salleDao) {
        this.salleService = salleService;
        this.salleDao =salleDao;
    }

    /**
     * Endpoint pour récupérer la liste des salles
     * @return Une réponse HTTP contenant la liste des salles
     */
    @GetMapping
    public ResponseEntity<List<SalleDTO>> getAllSalles() {
        List<Salle> salles = salleService.getAllSalles();

        List<SalleDTO> salleDTOs = salles.stream().map(salle -> {
            SalleDTO dto = new SalleDTO();
            dto.setId(salle.getId());
            dto.setNumeroSalle(salle.getNumeroSalle());
            dto.setMateriels(salle.getMateriels().stream()
                    .map(materiel -> {
                        MaterielDTO materielDTO = new MaterielDTO();
                        materielDTO.setId(materiel.getId());
                        materielDTO.setNomMateriel(materiel.getNomMateriel());
                        materielDTO.setQuantite(materiel.getQuantite()); // Assurez-vous que "quantite" est bien mappé
                        materielDTO.setDispoMateriel(materiel.isDispoMateriel());
                        return materielDTO;
                    })
                    .toList());
            if (salle.getDescriptionsSalle() != null) {
                DescriptionsSalleDTO descriptionsSalleDTO = new DescriptionsSalleDTO();
                descriptionsSalleDTO.setTypeSalle(salle.getDescriptionsSalle().getTypeSalle().name());
                descriptionsSalleDTO.setCapacite(salle.getDescriptionsSalle().getCapacite());
                descriptionsSalleDTO.setDisponibilite(salle.getDescriptionsSalle().isDisponibilite());
                dto.setDescriptionsSalle(descriptionsSalleDTO);
            }
            return dto;
        }).toList();

        return ResponseEntity.ok(salleDTOs);
    }
    @PostMapping("/{salleId}/materiels")
    public ResponseEntity<MaterielDTO> addMateriel(@PathVariable Long salleId, @RequestBody MaterielDTO materielDTO) {
        // Récupérer la salle via salleDao
        Salle salle = salleDao.findById(salleId)
                .orElseThrow(() -> new RuntimeException("Salle non trouvée"));

        // 🛑 Vérifier si la liste des matériels est null et l'initialiser
        if (salle.getMateriels() == null) {
            salle.setMateriels(new ArrayList<>()); // 📌 Initialisation de la liste
        }

        // Vérifier si le matériel existe déjà dans la salle
        Optional<MaterielSalle> existingMateriel = salle.getMateriels().stream()
                .filter(m -> m.getNomMateriel().equalsIgnoreCase(materielDTO.getNomMateriel()))
                .findFirst();

        MaterielSalle materiel;
        if (existingMateriel.isPresent()) {
            // Si le matériel existe, mettre à jour ses informations
            materiel = existingMateriel.get();
            materiel.setQuantite(materiel.getQuantite() + materielDTO.getQuantite());
            materiel.setDispoMateriel(materielDTO.isDispoMateriel());
        } else {
            // Sinon, créer un nouveau matériel et l'ajouter à la salle
            materiel = new MaterielSalle();
            materiel.setNomMateriel(materielDTO.getNomMateriel());
            materiel.setQuantite(materielDTO.getQuantite());
            materiel.setDispoMateriel(materielDTO.isDispoMateriel());
            materiel.setSalle(salle); // Assurez-vous de lier le matériel à la salle
            salle.getMateriels().add(materiel);
        }

        // Sauvegarder la salle avec le nouveau matériel
        salleDao.save(salle);

        // Préparer la réponse
        MaterielDTO response = new MaterielDTO(
                materiel.getId(),
                materiel.getNomMateriel(),
                materiel.isDispoMateriel(),
                materiel.getQuantite()
        );

        return ResponseEntity.ok(response);
    }






    /**
     * Endpoint pour ajouter une nouvelle salle
     * @param salleDTO Données de la salle à ajouter
     * @return La salle ajoutée
     */
    @PostMapping
    public ResponseEntity<SalleDTO> addSalle(@RequestBody SalleDTO salleDTO) {
        System.out.println("Données reçues pour l'ajout de salle : " + salleDTO);

        SalleDTO savedSalle = salleService.addSalle(salleDTO);
        return ResponseEntity.ok(savedSalle);
    }
//    @PostMapping("/{salleId}/materiels")
//    public ResponseEntity<MaterielDTO> addMateriel(
//            @PathVariable Long salleId,
//            @RequestBody MaterielDTO materielDTO) {
//        // Appeler le service pour ajouter le matériel
//        MaterielDTO savedMateriel = salleService.addMateriel(salleId, materielDTO);
//        return ResponseEntity.ok(savedMateriel);
//    }

    /**
     * Endpoint pour mettre à jour une salle existante
     * @param salleId ID de la salle à mettre à jour
     * @param salleDTO Données mises à jour
     * @return La salle mise à jour
     */
    @PutMapping("/{salleId}")
    public ResponseEntity<SalleDTO> updateSalle(@PathVariable Long salleId, @RequestBody SalleDTO salleDTO) {
        SalleDTO updatedSalle = salleService.updateSalle(salleId, salleDTO);
        return ResponseEntity.ok(updatedSalle);
    }

    /**
     * Endpoint pour supprimer une salle
     * @param salleId ID de la salle à supprimer
     * @return Un message de confirmation
     */
    @DeleteMapping("/{salleId}")
    public ResponseEntity<String> deleteSalle(@PathVariable Long salleId) {
        salleService.deleteSalle(salleId);
        return ResponseEntity.ok("Salle supprimée avec succès !");
    }
    @DeleteMapping("/{salleId}/materiels/{materielId}")
    public ResponseEntity<String> deleteMateriel(@PathVariable Long salleId, @PathVariable Long materielId) {
        // Récupérer la salle
        Salle salle = salleDao.findById(salleId)
                .orElseThrow(() -> new RuntimeException("Salle non trouvée"));

        // Récupérer le matériel spécifique
        Optional<MaterielSalle> materielOptional = salle.getMateriels().stream()
                .filter(m -> m.getId().equals(materielId))
                .findFirst();

        if (materielOptional.isPresent()) {
            MaterielSalle materiel = materielOptional.get();

            // Vérifier si la quantité est déjà à 0
            if (materiel.getQuantite() <= 0) {
                return ResponseEntity.badRequest().body("Impossible de supprimer : Quantité déjà égale à 0 !");
            }

            // Décrémenter la quantité
            materiel.setQuantite(materiel.getQuantite() - 1);

            // Si après décrémentation la quantité est 0, on peut choisir de le supprimer totalement
            if (materiel.getQuantite() == 0) {
                salle.getMateriels().remove(materiel);
            }

            // Sauvegarder les modifications
            salleDao.save(salle);
            return ResponseEntity.ok("Matériel mis à jour / supprimé avec succès.");
        } else {
            return ResponseEntity.badRequest().body("Matériel non trouvé dans cette salle.");
        }
    }
    @GetMapping("/search")
    public ResponseEntity<List<SalleDTO>> searchSalle(@RequestParam String query) {
        List<Salle> salles = salleService.searchSalle(query);
        List<SalleDTO> salleDTOs = salles.stream().map(salle -> {
            SalleDTO dto = new SalleDTO();
            dto.setId(salle.getId());
            dto.setNumeroSalle(salle.getNumeroSalle());
            if (salle.getDescriptionsSalle() != null) {
                DescriptionsSalleDTO descriptionsSalleDTO = new DescriptionsSalleDTO();
                descriptionsSalleDTO.setTypeSalle(salle.getDescriptionsSalle().getTypeSalle().name());
                dto.setDescriptionsSalle(descriptionsSalleDTO);
            }
            return dto;
        }).toList();
        return ResponseEntity.ok(salleDTOs);
    }
    @PostMapping("/{salleId}/liberer")
    public ResponseEntity<String> libererSalle(@PathVariable Long salleId) {
        try {
            salleService.libererSalle(salleId);
            return ResponseEntity.ok("Salle libérée avec succès !");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Erreur: " + e.getMessage());
        }
    }



}
