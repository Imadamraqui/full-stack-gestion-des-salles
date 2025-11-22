package ma.m2i.mini_project.services;

import jakarta.transaction.Transactional;
import ma.m2i.mini_project.dao.DemandeReservationDao;
import ma.m2i.mini_project.dao.PersonneDao;
import ma.m2i.mini_project.dao.SalleDao;
import ma.m2i.mini_project.dto.DemandeReservationDto;
import ma.m2i.mini_project.dto.PersonneResponseDTO;
import ma.m2i.mini_project.dto.SalleDTO;
import ma.m2i.mini_project.entities.DemandeReservation;
import ma.m2i.mini_project.entities.Personne;
import ma.m2i.mini_project.entities.Salle;
import ma.m2i.mini_project.entities.DemandeReservation.Statut;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DemandeReservationServiceImpl implements DemandeReservationService {

    private final DemandeReservationDao demandeReservationDao;
    private final PersonneDao personneDao;
    private final SalleDao salleDao;
    private final ModelMapper modelMapper;

    @Autowired
    public DemandeReservationServiceImpl(DemandeReservationDao demandeReservationDao,
                                         PersonneDao personneDao,
                                         SalleDao salleDao,
                                         ModelMapper modelMapper) {
        this.demandeReservationDao = demandeReservationDao;
        this.personneDao = personneDao;
        this.salleDao = salleDao;
        this.modelMapper = modelMapper;
    }

    @Override
    public DemandeReservationDto reserverSalle(Long salleId, Long profId) {
        Salle salle = salleDao.findById(salleId)
                .orElseThrow(() -> new RuntimeException("Salle introuvable"));
        Personne prof = personneDao.findById(profId)
                .orElseThrow(() -> new RuntimeException("Professeur introuvable"));

        // Vérifier si le professeur a une réservation en attente ou approuvée pour cette salle
        boolean reservationExistante = demandeReservationDao.existsBySalleIdAndProfIdAndStatutNot(salleId, profId, Statut.refuse);

        if (reservationExistante) {
            throw new RuntimeException("⚠ Vous avez déjà une réservation en attente ou approuvée pour cette salle.");
        }

        // Créer une nouvelle demande de réservation
        DemandeReservation reservation = new DemandeReservation();
        reservation.setSalle(salle);
        reservation.setProf(prof);
        reservation.setDate(new Date());
        reservation.setStatut(Statut.enAttente);

        // Sauvegarder la réservation
        demandeReservationDao.save(reservation);

        return modelMapper.map(reservation, DemandeReservationDto.class);
    }



    @Override
    public List<DemandeReservationDto> getReservationsByProf(Long profId) {
        List<DemandeReservation> reservations = demandeReservationDao.findByProfId(profId);

        // Convertir les entités en DTO
        return reservations.stream()
                .map(reservation -> {
                    DemandeReservationDto dto = new DemandeReservationDto();
                    dto.setId(reservation.getId());
                    dto.setStatut(reservation.getStatut().name());
                    dto.setDate(reservation.getDate());
                    dto.setSalle(modelMapper.map(reservation.getSalle(), SalleDTO.class));
                    return dto;
                })
                .toList();
    }

    @Override
    @Transactional
    public DemandeReservationDto approuverReservation(Long reservationId) {
        DemandeReservation reservation = demandeReservationDao.findById(reservationId)
                .orElseThrow(() -> new RuntimeException("Demande de réservation non trouvée"));

        Long salleId = reservation.getSalle().getId();

        // Vérifier si la salle est déjà réservée
        boolean dejaReservee = demandeReservationDao.existsBySalleIdAndStatut(salleId, Statut.approuve);

        if (dejaReservee) {
            throw new IllegalStateException("Cette salle est déjà réservée pour un autre professeur.");
        }

        // Approuver la réservation
        reservation.setStatut(Statut.approuve);

        // ✅ Marquer la salle comme NON DISPONIBLE
        Salle salle = reservation.getSalle();
        salle.getDescriptionsSalle().setDisponibilite(false); // ✅ Met à jour la disponibilité

        salleDao.save(salle); // 🔥 Sauvegarde la salle mise à jour

        DemandeReservation savedReservation = demandeReservationDao.save(reservation);

        return modelMapper.map(savedReservation, DemandeReservationDto.class);
    }


    @Override
    public List<DemandeReservationDto> getAllReservations() {
        List<DemandeReservation> reservations = demandeReservationDao.findAll();

        return reservations.stream().map(reservation -> {
            DemandeReservationDto dto = new DemandeReservationDto();
            dto.setId(reservation.getId());
            dto.setStatut(reservation.getStatut().toString());
            dto.setSalle(modelMapper.map(reservation.getSalle(), SalleDTO.class));

            // ✅ Vérifie que chaque réservation a bien SON professeur
            if (reservation.getProf() != null) {
                dto.setProf(modelMapper.map(reservation.getProf(), PersonneResponseDTO.class));
            } else {
                dto.setProf(null);
            }

            return dto;
        }).collect(Collectors.toList());
    }


    @Override
    public DemandeReservationDto rejeterReservation(Long reservationId) {
        DemandeReservation demande = demandeReservationDao.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("La réservation spécifiée n'existe pas."));

        // Mettre à jour le statut de la réservation
        demande.setStatut(DemandeReservation.Statut.refuse);
        DemandeReservation updatedDemande = demandeReservationDao.save(demande);

        return modelMapper.map(updatedDemande, DemandeReservationDto.class);
    }
    // ✅ Nouvelle méthode : Obtenir les réservations approuvées
    @Override
    public List<DemandeReservation> getApprovedReservations() {
        return demandeReservationDao.findByStatut(DemandeReservation.Statut.approuve);
    }
    @Override
    public boolean existeReservation(Long salleId, Long profId) {
        return demandeReservationDao.existsBySalleIdAndProfId(salleId, profId);
    }





}
