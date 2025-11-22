package ma.m2i.mini_project.services;

import ma.m2i.mini_project.dto.DemandeReservationDto;
import ma.m2i.mini_project.entities.DemandeReservation;

import java.util.List;

public interface DemandeReservationService {
    DemandeReservationDto reserverSalle(Long salleId, Long profId);
    DemandeReservationDto approuverReservation(Long reservationId);
    List<DemandeReservationDto> getAllReservations();
    List<DemandeReservationDto> getReservationsByProf(Long profId);
    DemandeReservationDto rejeterReservation(Long reservationId);
    List<DemandeReservation> getApprovedReservations();
    boolean existeReservation(Long salleId, Long profId);

}


