package ma.m2i.mini_project.entities;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DescriptionsSalle implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private TypeSalle typeSalle;

    private int capacite;

    @Column(name = "disponibilite")
    private boolean disponibilite;

    @OneToOne
    @JoinColumn(name = "salle_id")
    private Salle salle;

    public enum TypeSalle {
        mecanique,
        optique,
        thermodynamique
    }
}
