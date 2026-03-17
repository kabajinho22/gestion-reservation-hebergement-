package com.pfa1.pfa1.controller;

import com.pfa1.pfa1.model.Salle;
import com.pfa1.pfa1.enums.TypeSalleEnum; // <-- IMPORT
import com.pfa1.pfa1.service.SalleService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/salles")
@RequiredArgsConstructor
@CrossOrigin("*")
public class SalleController {

    private final SalleService salleService;

        @GetMapping("/recherche")
    public ResponseEntity<List<Salle>> rechercherSalles(
            @RequestParam Long centreId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateDebut,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date dateFin,
            @RequestParam int capacite,
            @RequestParam TypeSalleEnum type) { // <-- CORRIGÉ ICI

        List<Salle> sallesLibres = salleService.chercherSallesDisponibles(centreId, dateDebut, dateFin, capacite, type);
        return ResponseEntity.ok(sallesLibres);
    }
    @GetMapping
    public List<Salle> getAllSalles() {
        // On renvoie TOUTES les salles de la base de données à Angular
        return salleService.getAllSalles();
    }
}