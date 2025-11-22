package ma.m2i.mini_project.controllers;

import ma.m2i.mini_project.services.StatistiquesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/statistiques")
@CrossOrigin("http://localhost:8080/")
public class StatistiquesController {

    private final StatistiquesService statistiquesService;

    @Autowired
    public StatistiquesController(StatistiquesService statistiquesService) {
        this.statistiquesService = statistiquesService;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getStatistiques() {
        Map<String, Object> stats = statistiquesService.calculerStatistiques();
        return ResponseEntity.ok(stats);
    }

}
