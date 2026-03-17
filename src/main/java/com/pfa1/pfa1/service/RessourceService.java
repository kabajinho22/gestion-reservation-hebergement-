package com.pfa1.pfa1.service;

import com.pfa1.pfa1.dto.request.AffectationLitRequest;
import com.pfa1.pfa1.dto.request.AffectationSalleRequest;
import com.pfa1.pfa1.model.*;
import com.pfa1.pfa1.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RessourceService {

    private final AffectationSalleRepository affectationSalleRepository;
    private final ReservationRepository reservationRepository;
    private final SalleRepository salleRepository;
    private final AffectationLitRepository affectationLitRepository;
    private final ParticipantRepository participantRepository;
    private final LitRepository litRepository;
    private final ChambreRepository chambreRepository;

    @Transactional
    public AffectationSalle affecterSalle(AffectationSalleRequest request) {

        // 1. On cherche le dossier de réservation parent et la salle dans la base
        Reservation reservation = reservationRepository.findById(request.getReservationId())
                .orElseThrow(() -> new RuntimeException("Dossier de réservation introuvable"));

        Salle salle = salleRepository.findById(request.getSalleId())
                .orElseThrow(() -> new RuntimeException("Salle introuvable"));

        // 2. LA RÈGLE D'OR : On vérifie que la salle est libre grâce à ta nouvelle requête SQL !
        int conflits = affectationSalleRepository.countChevauchements(
                salle.getId(), request.getDateDebut(), request.getDateFin()
        );

        if (conflits > 0) {
            // S'il y a un conflit, on bloque l'affectation et on lance une erreur
            throw new RuntimeException("Erreur : La salle " + salle.getNom() + " est déjà occupée sur ces dates !");
        }

        // 3. Si tout est bon, on crée la ligne dans l'historique
        AffectationSalle affectation = new AffectationSalle();
        affectation.setReservation(reservation);
        affectation.setSalle(salle);
        affectation.setDateDebut(request.getDateDebut());
        affectation.setDateFin(request.getDateFin());
        affectation.setOrdre(request.getOrdre());
        affectation.setMotifChangement(request.getMotifChangement());

        // 4. On sauvegarde dans la base de données
        return affectationSalleRepository.save(affectation);
    }
    @Transactional
    public com.pfa1.pfa1.model.AffectationLit affecterLit(AffectationLitRequest request) {

        // 1. On cherche la réservation, le participant et le lit
        Reservation reservation = reservationRepository.findById(request.getReservationId())
                .orElseThrow(() -> new RuntimeException("Dossier introuvable"));

        com.pfa1.pfa1.model.Participant participant = participantRepository.findById(request.getParticipantId())
                .orElseThrow(() -> new RuntimeException("Participant introuvable"));

        com.pfa1.pfa1.model.Lit lit = litRepository.findById(request.getLitId())
                .orElseThrow(() -> new RuntimeException("Lit introuvable"));

        // 2. Vérification du chevauchement (Le lit est-il libre ?)
        long conflits = affectationLitRepository.countChevauchementsLit(
                lit.getId(), request.getDateArrivee(), request.getDateDepart()
        );

        if (conflits > 0) {
            throw new RuntimeException("Erreur : Le lit " + lit.getNumero() + " est déjà occupé à ces dates !");
        }

        // 3. Création de l'affectation
        com.pfa1.pfa1.model.AffectationLit affectation = new com.pfa1.pfa1.model.AffectationLit();
        affectation.setReservation(reservation);
        affectation.setParticipant(participant);
        affectation.setLit(lit);
        affectation.setDateDebut(request.getDateArrivee());
        affectation.setDateFin(request.getDateDepart());
        affectation.setStatut(com.pfa1.pfa1.enums.StatutEnum.VALIDEE);

        return affectationLitRepository.save(affectation);
    }
    public List<Chambre> getAllChambres() {
        return chambreRepository.findAll();
    }

    @Transactional
    public Chambre sauvegarderChambre(Chambre chambre) {
        return chambreRepository.save(chambre);
    }

    @Transactional
    public void supprimerChambre(Long id) {
        // Attention : Assure-toi d'avoir cascade = CascadeType.ALL sur la liste des lits dans Chambre.java
        chambreRepository.deleteById(id);
    }

    @Transactional
    public Lit sauvegarderLit(Lit lit) {
        Chambre chambre = chambreRepository.findById(lit.getChambre().getId())
                .orElseThrow(() -> new RuntimeException("Chambre introuvable"));

        lit.setChambre(chambre);

        // 1. On force l'insertion immédiate dans la table 'lit'
        Lit litSauvegarde = litRepository.saveAndFlush(lit);

        // 2. On s'assure que la liste n'est pas nulle pour éviter les bugs
        if (chambre.getLits() == null) {
            chambre.setLits(new java.util.ArrayList<>());
        }

        if (!chambre.getLits().contains(litSauvegarde)) {
            chambre.getLits().add(litSauvegarde);
        }

        // 3. Mise à jour du type (ton code actuel qui fonctionne déjà)
        int nbLits = chambre.getLits().size();
        if (nbLits == 1) chambre.setType("SINGLE");
        else if (nbLits == 2) chambre.setType("DOUBLE");
        else if (nbLits == 3) chambre.setType("TRIPLE");
        else chambre.setType("DORTOIR");

        // 4. On force la mise à jour de la chambre
        chambreRepository.saveAndFlush(chambre);

        return litSauvegarde;
    }

    @Transactional
    public void supprimerLit(Long id) {
        Lit lit = litRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Lit introuvable"));

        Chambre chambre = lit.getChambre();

        // 1. On retire le lit de la liste en mémoire AVANT de recompter
        chambre.getLits().removeIf(l -> l.getId().equals(id));

        // 2. On supprime de MySQL
        litRepository.delete(lit);

        // 3. On recompte la VRAIE taille de la liste
        int nbLits = chambre.getLits().size();

        if (nbLits == 0) chambre.setType("VIDE");
        else if (nbLits == 1) chambre.setType("SINGLE");
        else if (nbLits == 2) chambre.setType("DOUBLE");
        else if (nbLits == 3) chambre.setType("TRIPLE");
        else chambre.setType("DORTOIR");

        chambreRepository.save(chambre);
    }
}