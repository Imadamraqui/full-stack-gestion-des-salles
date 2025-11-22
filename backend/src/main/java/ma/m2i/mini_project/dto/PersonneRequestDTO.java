package ma.m2i.mini_project.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.Date;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PersonneRequestDTO {
    private String id;
    private String email;
    private String password;
    private String nom;
    private String prenom;
    private String CIN;
    private Long telephone;
    private String adresse;
    private String ville;
    private String codePostal;
    private String banque;
    private String grade; // Grade (ex: Professeur, Chef Département)
    private Long SOM; // SOM (Matricule unique)
    private String respo; // Responsabilité (ex: Professeur, Admin)
    private Date birthday;

}
