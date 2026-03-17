package com.pfa1.pfa1;

import com.pfa1.pfa1.model.Centre;
import com.pfa1.pfa1.model.Utilisateur;
import com.pfa1.pfa1.repository.CentreRepository;
import com.pfa1.pfa1.repository.UtilisateurRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class Pfa1Application {

	public static void main(String[] args) {
		SpringApplication.run(Pfa1Application.class, args);
	}

	@Bean
	CommandLineRunner initUsers(UtilisateurRepository repo, CentreRepository centreRepo, PasswordEncoder passwordEncoder) {
		return args -> {
			if(repo.count() == 0) {
				// 1. On crée un Centre de test d'abord
				Centre centreRabat = new Centre();
				centreRabat.setNom("Centre de Formation Rabat");
				centreRabat.setVille("Rabat");
				centreRepo.save(centreRabat);

				// 2. Le SUPER ADMIN (Direction)
				Utilisateur superAdmin = new Utilisateur();
				superAdmin.setUsername("superadmin");
				superAdmin.setPassword(passwordEncoder.encode("super123"));
				superAdmin.setRole("SUPERADMIN");
				superAdmin.setNomComplet("Direction Centrale ONCF");
				repo.save(superAdmin);

				// 3. L'ADMIN (Réceptionniste du centre de Rabat)
				Utilisateur admin = new Utilisateur();
				admin.setUsername("admin");
				admin.setPassword(passwordEncoder.encode("admin123"));
				admin.setRole("ADMIN");
				admin.setNomComplet("Réceptionniste Rabat");
				admin.setCentre(centreRabat); // On l'affecte au centre
				repo.save(admin);

				// 4. LE COLLABORATEUR (Employé standard)
				Utilisateur collab = new Utilisateur();
				collab.setUsername("test1");
				collab.setPassword(passwordEncoder.encode("test123"));
				collab.setRole("COLLABORATEUR");
				collab.setNomComplet("Employé Test");
				repo.save(collab);

				System.out.println("✅ Hiérarchie SuperAdmin > Admin > Collab créée avec succès !");
			}
		};
	}
}