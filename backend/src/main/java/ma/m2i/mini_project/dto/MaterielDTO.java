package ma.m2i.mini_project.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO pour représenter un matériel dans une salle.
 */
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MaterielDTO {
    private Long id;               // Identifiant du matériel
    private String nomMateriel;    // Nom du matériel
    private boolean dispoMateriel; // Disponibilité du matériel (true = disponible, false = non disponible)
    private int quantite;
}
