package ma.m2i.mini_project.services;

import jakarta.transaction.Transactional;
import ma.m2i.mini_project.dao.DemandeReservationDao;
import ma.m2i.mini_project.dao.SalleDao;
import ma.m2i.mini_project.dto.DescriptionsSalleDTO;
import ma.m2i.mini_project.dto.MaterielDTO;
import ma.m2i.mini_project.dto.SalleDTO;
import ma.m2i.mini_project.entities.DemandeReservation;
import ma.m2i.mini_project.entities.DescriptionsSalle;
import ma.m2i.mini_project.entities.MaterielSalle;
import ma.m2i.mini_project.entities.Salle;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SalleServiceImpl implements SalleService {

    private final SalleDao salleDao; // Remplace SalleRepository
    private final ModelMapper modelMapper;
    private  final  DemandeReservationDao demandeReservationDao;
    @Autowired
    public SalleServiceImpl(SalleDao salleDao, ModelMapper modelMapper ,DemandeReservationDao demandeReservationDao) {
        this.salleDao = salleDao;
        this.modelMapper = modelMapper;
        this.demandeReservationDao=demandeReservationDao;
    }

    @Override
    public List<Salle> getAllSalles() {
        return salleDao.findAll();
    }

    @Override
    public SalleDTO addSalle(SalleDTO salleDTO) {
        Salle salle = new Salle();
        salle.setNumeroSalle(salleDTO.getNumeroSalle());

        // Assurez-vous que les descriptions sont correctement mappées
        if (salleDTO.getDescriptionsSalle() != null) {
            DescriptionsSalle descriptions = new DescriptionsSalle();
            descriptions.setTypeSalle(DescriptionsSalle.TypeSalle.valueOf(salleDTO.getDescriptionsSalle().getTypeSalle()));
            descriptions.setCapacite(salleDTO.getDescriptionsSalle().getCapacite());
            descriptions.setDisponibilite(salleDTO.getDescriptionsSalle().isDisponibilite());
            descriptions.setSalle(salle);
            salle.setDescriptionsSalle(descriptions);
        }

        Salle savedSalle = salleDao.save(salle); // Sauvegarder la salle
        return modelMapper.map(savedSalle, SalleDTO.class); // Retourner le DTO de la salle
    }


    @Override
    public SalleDTO updateSalle(Long salleId, SalleDTO salleDTO) {
        Salle salle = salleDao.findById(salleId)
                .orElseThrow(() -> new IllegalArgumentException("Salle introuvable avec l'ID : " + salleId));

        // Mise à jour des champs de la salle
        salle.setNumeroSalle(salleDTO.getNumeroSalle());
        if (salleDTO.getDescriptionsSalle() != null) {
            DescriptionsSalle descriptionsSalle = salle.getDescriptionsSalle();
            descriptionsSalle.setCapacite(salleDTO.getDescriptionsSalle().getCapacite());
            descriptionsSalle.setDisponibilite(salleDTO.getDescriptionsSalle().isDisponibilite());

            // Conversion de String en Enum
            descriptionsSalle.setTypeSalle(
                    DescriptionsSalle.TypeSalle.valueOf(salleDTO.getDescriptionsSalle().getTypeSalle())
            );
        }

        // Mise à jour des matériels
        salle.getMateriels().clear();
        if (salleDTO.getMateriels() != null) {
            salleDTO.getMateriels().forEach(materielDTO -> {
                MaterielSalle materiel = new MaterielSalle();
                materiel.setNomMateriel(materielDTO.getNomMateriel());
                materiel.setDispoMateriel(materielDTO.isDispoMateriel());
                materiel.setSalle(salle);
                salle.getMateriels().add(materiel);
            });
        }

        Salle updatedSalle = salleDao.save(salle); // Sauvegarder les modifications
        return modelMapper.map(updatedSalle, SalleDTO.class); // Retourner le DTO mis à jour
    }

    @Override
    public void deleteSalle(Long salleId) {
        if (!salleDao.existsById(salleId)) {
            throw new IllegalArgumentException("Salle introuvable avec l'ID : " + salleId);
        }
        salleDao.deleteById(salleId); // Supprimer la salle
    }

    @Override
    public MaterielDTO addMateriel(Long salleId, MaterielDTO materielDTO) {
        // Trouver la salle par ID
        Salle salle = salleDao.findById(salleId)
                .orElseThrow(() -> new IllegalArgumentException("Salle non trouvée avec l'ID : " + salleId));

        // Créer un nouvel objet MaterielSalle
        MaterielSalle materiel = new MaterielSalle();
        materiel.setNomMateriel(materielDTO.getNomMateriel());
        materiel.setQuantite(materielDTO.getQuantite()); // Récupérer et affecter la quantité
        materiel.setDispoMateriel(materielDTO.isDispoMateriel());
        materiel.setSalle(salle); // Associer le matériel à la salle

        // Ajouter le matériel à la salle
        salle.getMateriels().add(materiel);
        salleDao.save(salle); // Sauvegarder la salle avec le nouveau matériel

        // Retourner le DTO du matériel ajouté
        return modelMapper.map(materiel, MaterielDTO.class);
    }
    @Override
    public List<Salle> searchSalle(String query) {
        try {
            Long numeroSalle = Long.parseLong(query);
            return salleDao.findByNumeroSalleOrDescriptionsSalle_TypeSalle(numeroSalle, null);
        } catch (NumberFormatException e) {
            // Convertir la chaîne en `TypeSalle` (Enum)
            DescriptionsSalle.TypeSalle typeSalle = null;
            try {
                typeSalle = DescriptionsSalle.TypeSalle.valueOf(query.toLowerCase());
            } catch (IllegalArgumentException ignored) {
                // Si la conversion échoue, la requête ne renverra aucun résultat
            }
            return salleDao.findByNumeroSalleOrDescriptionsSalle_TypeSalle(null, typeSalle);
        }
    }
    @Override
    @Transactional
    public void libererSalle(Long salleId) {
        Salle salle = salleDao.findById(salleId)
                .orElseThrow(() -> new RuntimeException("Salle non trouvée"));

        // ✅ Vérifier si la salle est déjà disponible
        if (salle.getDescriptionsSalle().isDisponibilite()) {
            throw new IllegalStateException("La salle est déjà disponible.");
        }

        // ✅ Libérer la salle
        salle.getDescriptionsSalle().setDisponibilite(true);
        salleDao.save(salle);  // 🔥 Sauvegarder en base

        // ✅ Récupérer la salle pour s'assurer que la mise à jour a été faite
        Salle salleMiseAJour = salleDao.findById(salleId)
                .orElseThrow(() -> new RuntimeException("Erreur après mise à jour"));

        // 🔥 Rejeter toutes les réservations approuvées pour cette salle
        List<DemandeReservation> reservations = demandeReservationDao.findBySalleIdAndStatut(salleId, DemandeReservation.Statut.approuve);
        for (DemandeReservation reservation : reservations) {
            reservation.setStatut(DemandeReservation.Statut.refuse);
            demandeReservationDao.save(reservation);
        }

        System.out.println("✅ Salle libérée avec succès : " + salleMiseAJour.getDescriptionsSalle().isDisponibilite());
    }







}
