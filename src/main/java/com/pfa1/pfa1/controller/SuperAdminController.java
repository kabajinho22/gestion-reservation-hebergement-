package com.pfa1.pfa1.controller;

import com.pfa1.pfa1.model.Centre;
import com.pfa1.pfa1.model.Utilisateur;
import com.pfa1.pfa1.repository.CentreRepository;
import com.pfa1.pfa1.repository.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/superadmin")
@CrossOrigin("*")
public class SuperAdminController {

    @Autowired
    private CentreRepository centreRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // 1. Ajouter un nouveau Centre
    @PostMapping("/centres")
    public Centre creerCentre(@RequestBody Centre centre) {
        return centreRepository.save(centre);
    }

    // 2. Ajouter un nouveau Réceptionniste
    @PostMapping("/receptionnistes")
    public Utilisateur creerReceptionniste(@RequestBody Utilisateur_DTO dto) {
        Utilisateur admin = new Utilisateur();
        admin.setUsername(dto.getUsername());
        admin.setPassword(passwordEncoder.encode(dto.getPassword())); // On crypte le mot de passe !
        admin.setNomComplet(dto.getNomComplet());
        admin.setRole("ADMIN"); // Forcé en Admin

        // On récupère le centre choisi et on l'affecte
        if (dto.getCentreId() != null) {
            Centre c = centreRepository.findById(dto.getCentreId()).orElse(null);
            admin.setCentre(c);
        }

        return utilisateurRepository.save(admin);
    }

    // Petite classe DTO interne pour récupérer les infos de la requête
    static class Utilisateur_DTO {
        private String username;
        private String password;
        private String nomComplet;
        private Long centreId;

        // Getters
        public String getUsername() { return username; }
        public String getPassword() { return password; }
        public String getNomComplet() { return nomComplet; }
        public Long getCentreId() { return centreId; }
    }
}