package ma.m2i.mini_project.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;
import java.util.List;
@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Personne implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String prenom;

    @Temporal(TemporalType.DATE)
    @Column(name = "date_de_naissance")
    private Date birthday;

    private String email;
    private String CIN;
    private Long telephone;
    private String adresse;
    private String ville;
    private String codePostal;

    @Column(name = "nom_du_banque")
    private String banque;

    private String grade;
    private Long SOM;

    @Column(name = "mot_de_passe")
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "responsabilite")
    private Responsabilite respo;

    @OneToMany(mappedBy = "prof", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DemandeReservation> demandeReservations;



    public enum Responsabilite {
        Professeur,
        ChefDepartement,
        Adjoint
    }
}
