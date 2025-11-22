package ma.m2i.mini_project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DemandeReservationDto {
    private Long id;
    private SalleDTO salle;         // DTO pour la salle
    private PersonneResponseDTO prof; // DTO pour le professeur
    private Date date;             // Date de la demande
    private String statut;         // Statut (enAttente, approuve, refuse)
}
