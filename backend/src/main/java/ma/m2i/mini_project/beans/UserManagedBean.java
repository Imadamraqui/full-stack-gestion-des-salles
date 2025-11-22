package ma.m2i.mini_project.beans;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;
import lombok.Getter;
import ma.m2i.mini_project.entities.Personne;
import ma.m2i.mini_project.services.PersonneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Named("userManagedBean") // 📌 Accessible en JSF via #{userManagedBean}
@RequestScoped // 📌 Recharge à chaque requête
@Component
public class UserManagedBean {

    @Autowired
    private PersonneService personneService;

    @Getter
    private List<Personne> utilisateurs;

    public void loadUsers() {
        utilisateurs = personneService.getAllPersonnes();

        // 🔍 Vérification dans la console
        System.out.println("🔍 Nombre d'utilisateurs trouvés : " + utilisateurs.size());
        for (Personne p : utilisateurs) {
            System.out.println("➡️ Utilisateur : " + p.getNom() + " " + p.getPrenom() + " | Email : " + p.getEmail());
        }
    }

}
