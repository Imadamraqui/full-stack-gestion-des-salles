package ma.m2i.mini_project.controllers;

import ma.m2i.mini_project.entities.Personne;
import ma.m2i.mini_project.services.PersonneService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/utilisateurs")
@CrossOrigin("http://localhost:8080") // Permettre Vue.js d'accéder aux données
public class UtilisateurController {

    @Autowired
    private PersonneService personneService;

    @GetMapping
    public List<Personne> getAllUtilisateurs() {
        return personneService.getAllPersonnes();
    }
}
