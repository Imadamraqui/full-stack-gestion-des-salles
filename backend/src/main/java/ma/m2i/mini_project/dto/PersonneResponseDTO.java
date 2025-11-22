package ma.m2i.mini_project.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.Date;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PersonneResponseDTO {
    private Long id; // ID de la personne
    private String email;
    private String nom;
    private String prenom;
    private String CIN; // Numéro CIN
    private Long telephone; // Numéro de téléphone
    private String adresse; // Adresse
    private String ville; // Ville
    private String codePostal; // Code postal
    private String banque; // Banque
    private String grade; // Grade
    private Long SOM; // SOM
    private String respo; // Responsabilité
    private Date birthday; // Ajout de la date de naissance
    private String password;

    // Constructeur partiel (5 champs)
    public PersonneResponseDTO(Long id, String email, String respo, String prenom, String nom) {
        this.id = id;
        this.email = email;
        this.respo = respo;
        this.prenom = prenom;
        this.nom = nom;

    }
    // ✅ Constructeur Partiel
    public PersonneResponseDTO(Long id, String email, String respo, String prenom, String nom,
                               String CIN, Long telephone, String ville, String codePostal,
                               String grade, Date birthday, String password, String banque,String adresse,Long SOM) {
        this.id = id;
        this.email = email;
        this.respo = respo;
        this.prenom = prenom;
        this.nom = nom;
        this.CIN = CIN;
        this.telephone = telephone;
        this.ville = ville;
        this.codePostal = codePostal;
        this.grade = grade;
        this.birthday = birthday;
        this.password=password;
        this.banque=banque;
        this.adresse=adresse;
        this.SOM=SOM;
    }
}
