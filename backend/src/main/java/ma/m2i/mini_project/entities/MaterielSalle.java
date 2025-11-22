package ma.m2i.mini_project.entities;


import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MaterielSalle implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nom_du_materiel")
    private String nomMateriel;

    @Column(name = "diponibilite du materiel")
    private boolean dispoMateriel;

    private int quantite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "salle_id", nullable = false)
    @JsonIgnore // Empêche la sérialisation de la salle dans MaterielSalle

    private Salle salle;

}

