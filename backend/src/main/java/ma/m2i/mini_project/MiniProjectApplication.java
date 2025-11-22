package ma.m2i.mini_project;

import ma.m2i.mini_project.dto.PersonneRequestDTO;
import ma.m2i.mini_project.dto.PersonneResponseDTO;
import ma.m2i.mini_project.services.PersonneService;
import ma.m2i.mini_project.services.SalleService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.context.annotation.Bean;

import java.text.SimpleDateFormat;
import java.util.Date;

@SpringBootApplication
public class MiniProjectApplication {

	@Autowired
	private PersonneService personneService;

	@Autowired
	private SalleService salleService;

	@Autowired
	private BCryptPasswordEncoder passwordEncoder;

	@Autowired
	private ModelMapper modelMapper;

	public static void main(String[] args) {
		SpringApplication.run(MiniProjectApplication.class, args);
	}

//	@Bean
//	public CommandLineRunner run() {
//		return args -> {
//			try {
//
//					System.out.println("📌 Ajout d'un professeur en cours...");
//
//					// ✅ Format de la date
//					SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
//					Date birthday = dateFormat.parse("1985-07-20");
//
//					// ✅ Création du professeur via DTO
//					PersonneRequestDTO profDTO = new PersonneRequestDTO();
//					profDTO.setNom("Azizi");
//					profDTO.setPrenom("Mostafa");
//					profDTO.setEmail("aziz@mostafa.com");
//					profDTO.setPassword("azizi123");
//					profDTO.setCIN("D123456");
//					profDTO.setTelephone(123456789L);
//					profDTO.setAdresse("123 Rue Maroc");
//					profDTO.setVille("Oujda");
//					profDTO.setCodePostal("75001"); // Correction de "code_postal" → "codePostal"
//					profDTO.setBanque("Banque Populaire");
//					profDTO.setGrade("Professeur");
//					profDTO.setBirthday(birthday);
//					profDTO.setRespo("Professeur");
//					profDTO.setSOM(7777L);
//
//					System.out.println("📌 Données du professeur à insérer : " + profDTO);
//
//					// ✅ Appel du service `addProfessor()`
//					PersonneResponseDTO savedProf = personneService.addProfessor(profDTO);
//					System.out.println("✅ Professeur ajouté avec succès : " + savedProf.getId());
//
//			} catch (Exception e) {
//				System.err.println("❌ Erreur lors de l'ajout du professeur : " + e.getMessage());
//				e.printStackTrace(); // ✅ Ajout du `printStackTrace()` pour voir l'erreur complète
//			}
//		};
//	}

}
