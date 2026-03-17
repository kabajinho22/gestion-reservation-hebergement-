package com.pfa1.pfa1.controller;

import com.pfa1.pfa1.dto.request.ReservationCreateRequest;
import com.pfa1.pfa1.enums.StatutEnum;
import com.pfa1.pfa1.model.Reservation;
import com.pfa1.pfa1.repository.AffectationLitRepository;
import com.pfa1.pfa1.repository.CentreRepository;
import com.pfa1.pfa1.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // Indique que cette classe répond aux requêtes web avec du JSON
@RequestMapping("/api/reservations") // L'URL de base pour cette ressource
@CrossOrigin(origins = "http://localhost:4200") // TRES IMPORTANT : Autorise ton application Angular à appeler cette API
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;
    @Autowired
    private AffectationLitRepository affectationLitRepository; // Ajoute ça en haut si tu ne l'as pas
    @Autowired
    private CentreRepository centreRepository;

    // Cette méthode intercepte les requêtes POST (création) venant d'Angular
    @PostMapping("/creer")
    public ResponseEntity<Reservation> creerReservation(@RequestBody ReservationCreateRequest request) {

        // On passe le DTO (le JSON envoyé par Angular) au Service
        Reservation nouvelleReservation = reservationService.creerNouvelleReservation(request);

        // On renvoie un code 201 (CREATED) et la réservation sauvegardée
        return new ResponseEntity<>(nouvelleReservation, HttpStatus.CREATED);
    }

    // Cette méthode intercepte les requêtes GET venant d'Angular
    @GetMapping("/toutes")
    public ResponseEntity<List<Reservation>> listerToutesLesReservations() {

        List<Reservation> liste = reservationService.getAllReservations();

        // On renvoie un code 200 (OK) avec la liste des dossiers
        return new ResponseEntity<>(liste, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        reservationService.supprimer(id);
    }

    // NOUVELLE ROUTE : Obtenir la capacité d'hébergement d'un centre
    @GetMapping("/capacite/{centreId}")
    public ResponseEntity<java.util.Map<String, Integer>> getCapacite(@PathVariable Long centreId) {
        java.util.Map<String, Integer> capacite = reservationService.getCapaciteHebergement(centreId);
        return ResponseEntity.ok(capacite);
    }

    @PutMapping("/{id}/valider")
    public ResponseEntity<?> validerReservation(@PathVariable Long id) {
        try {
            Reservation res = reservationService.getReservationById(id);
            res.setStatut(StatutEnum.VALIDEE);

            // 1. On lance l'algorithme des lits (si besoin)
            reservationService.affecterLitsAutomatiquement(res);

            // 2. On lance l'algorithme des salles (si besoin) 👇
            reservationService.affecterSalleAutomatiquement(res);

            // 3. On sauvegarde le changement de statut final
            reservationService.sauvegarder(res);

            return ResponseEntity.ok("Réservation approuvée ! Les affectations (salles/lits) ont été générées.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // NOUVELLE ROUTE : REFUSER UNE DEMANDE
    @PutMapping("/{id}/refuser")
    public ResponseEntity<?> refuserReservation(@PathVariable Long id) {
        try {
            Reservation res = reservationService.getReservationById(id);
            res.setStatut(StatutEnum.REFUSEE);

            // On sauvegarde simplement le nouveau statut
            reservationService.sauvegarder(res);

            return ResponseEntity.ok("La demande a été refusée avec succès.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // NOUVELLE ROUTE : Voir les détails des lits attribués
    @GetMapping("/{id}/lits")
    public ResponseEntity<?> getLitsAffectes(@PathVariable Long id) {
        return ResponseEntity.ok(affectationLitRepository.findByReservationId(id));
    }

    @GetMapping("/centres")
    public ResponseEntity<?> getTousLesCentres() {
        try {
            return ResponseEntity.ok(centreRepository.findAll());
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur lors de la récupération des centres.");
        }
    }
}