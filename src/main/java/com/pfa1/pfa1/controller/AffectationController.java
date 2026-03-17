package com.pfa1.pfa1.controller;

import com.pfa1.pfa1.dto.request.AffectationSalleRequest;
import com.pfa1.pfa1.model.AffectationSalle;
import com.pfa1.pfa1.service.RessourceService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/affectations")
@CrossOrigin(origins = "http://localhost:4200") // Toujours penser à Angular
@RequiredArgsConstructor
public class AffectationController {

    private final RessourceService ressourceService;

    // Route POST pour créer une nouvelle affectation de salle
    @PostMapping("/salles")
    public ResponseEntity<?> affecterNouvelleSalle(@RequestBody AffectationSalleRequest request) {
        try {
            // On appelle notre service qui contient toute l'intelligence
            AffectationSalle nouvelleAffectation = ressourceService.affecterSalle(request);
            return new ResponseEntity<>(nouvelleAffectation, HttpStatus.CREATED);

        } catch (RuntimeException e) {
            // Si la salle est déjà prise, le service lance une erreur, on l'attrape et on renvoie un code 400 (Bad Request)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
    @PostMapping("/lits")
    public ResponseEntity<?> affecterNouveauLit(@RequestBody com.pfa1.pfa1.dto.request.AffectationLitRequest request) {
        try {
            com.pfa1.pfa1.model.AffectationLit nouvelleAffectation = ressourceService.affecterLit(request);
            return new ResponseEntity<>(nouvelleAffectation, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}