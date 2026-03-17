package com.pfa1.pfa1.controller;

import com.pfa1.pfa1.model.Chambre;
import com.pfa1.pfa1.model.Lit;
import com.pfa1.pfa1.model.Salle;
import com.pfa1.pfa1.service.RessourceService;
import com.pfa1.pfa1.service.SalleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin("*") // Autorise Angular à communiquer avec cette API
@RequiredArgsConstructor
public class AdminRessourceController {

    private final RessourceService ressourceService;
    private final SalleService salleService;

    // ================= CHAMBRES =================
    @GetMapping("/chambres")
    public List<Chambre> getAllChambres() {
        return ressourceService.getAllChambres();
    }

    @PostMapping("/chambres")
    public Chambre creerChambre(@RequestBody Chambre chambre) {
        return ressourceService.sauvegarderChambre(chambre);
    }

    @DeleteMapping("/chambres/{id}")
    public void supprimerChambre(@PathVariable Long id) {
        ressourceService.supprimerChambre(id);
    }

    // ================= LITS =================
    @PostMapping("/lits")
    public Lit creerLit(@RequestBody Lit lit) {
        return ressourceService.sauvegarderLit(lit);
    }

    @DeleteMapping("/lits/{id}")
    public void supprimerLit(@PathVariable Long id) {
        ressourceService.supprimerLit(id);
    }

    // ================= SALLES =================
    @PostMapping("/salles")
    public Salle creerSalle(@RequestBody Salle salle) {
        return salleService.sauvegarderSalle(salle);
    }

    @DeleteMapping("/salles/{id}")
    public void supprimerSalle(@PathVariable Long id) {
        salleService.supprimerSalle(id);
    }
}