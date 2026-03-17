package com.pfa1.pfa1.service;

import com.pfa1.pfa1.dto.request.ReservationCreateRequest;
import com.pfa1.pfa1.enums.GenreEnum;
import com.pfa1.pfa1.enums.SourceEnum;
import com.pfa1.pfa1.enums.StatutEnum;
import com.pfa1.pfa1.model.*;
import com.pfa1.pfa1.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CentreRepository centreRepository;
    private final SalleRepository salleRepository;
    private final ChambreRepository chambreRepository;
    private final AffectationLitRepository affectationLitRepository;
    private final AffectationSalleRepository affectationSalleRepository;

    @Transactional
    public Reservation creerNouvelleReservation(ReservationCreateRequest request) {

        final Long idDuCentre = (request.getCentreId() != null) ? request.getCentreId() : 1L;

        // On vérifie la disponibilité de la salle SEULEMENT si c'est une nouvelle réservation
        if (request.getId() == null && Boolean.TRUE.equals(request.getBesoinSalle()) && request.getSalleId() != null) {
            if (reservationRepository.isSalleOccupee(request.getSalleId(), request.getDateDebut(), request.getDateFin())) {
                throw new RuntimeException("La salle sélectionnée est déjà réservée pour ces dates.");
            }
        }

        Reservation reservation;

        if (request.getId() != null) {
            // =====================================
            // 🔄 C'EST UNE MODIFICATION
            // =====================================
            reservation = reservationRepository.findById(request.getId())
                    .orElseThrow(() -> new RuntimeException("Réservation introuvable pour modification"));

            reservation.setStatut(StatutEnum.EN_ATTENTE);

            if (reservation.getParticipants() != null) {
                reservation.getParticipants().clear();
            }

            // Nettoyage des anciennes affectations si on modifie une demande déjà validée
            List<AffectationLit> litsOccupes = affectationLitRepository.findAll().stream()
                    .filter(aff -> aff.getReservation() != null && aff.getReservation().getId().equals(request.getId()))
                    .collect(Collectors.toList());
            if (!litsOccupes.isEmpty()) {
                affectationLitRepository.deleteAll(litsOccupes);
            }

            List<AffectationSalle> sallesOccupees = affectationSalleRepository.findAll().stream()
                    .filter(aff -> aff.getReservation() != null && aff.getReservation().getId().equals(request.getId()))
                    .collect(Collectors.toList());
            if (!sallesOccupees.isEmpty()) {
                affectationSalleRepository.deleteAll(sallesOccupees);
            }

        } else {
            // =====================================
            // 🆕 C'EST UNE NOUVELLE CRÉATION
            // =====================================
            reservation = new Reservation();
            reservation.setReference("RES-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            reservation.setDateCreation(new Date());
            reservation.setStatut(StatutEnum.EN_ATTENTE);
            reservation.setSource(SourceEnum.INTERFACE);
        }

        // --- Mise à jour des champs ---
        reservation.setDateDebut(request.getDateDebut());
        reservation.setDateFin(request.getDateFin());
        reservation.setBesoinSalle(request.getBesoinSalle());
        reservation.setBesoinHebergement(request.getBesoinHebergement());
        reservation.setMotif(request.getMotif());

        Centre centre = centreRepository.findById(idDuCentre)
                .orElseThrow(() -> new RuntimeException("Centre introuvable"));
        reservation.setCentre(centre);

        if (request.getSalleId() != null) {
            Salle salle = salleRepository.findById(request.getSalleId())
                    .orElseThrow(() -> new RuntimeException("Salle introuvable"));
            reservation.setSalle(salle);
        } else {
            reservation.setSalle(null);
        }

        // --- TRAITEMENT DES PARTICIPANTS ---
        List<Participant> listeParticipants = new ArrayList<>();

        if (request.getParticipants() != null && !request.getParticipants().isEmpty()) {
            listeParticipants = request.getParticipants().stream().map(dto -> {
                Participant p = new Participant();
                p.setMatricule(dto.getMatricule());
                p.setNom(dto.getNom());
                p.setPrenom(dto.getPrenom());
                p.setOrganisme(dto.getOrganisme());
                if (dto.getGenre() != null) {
                    p.setGenre(GenreEnum.valueOf(dto.getGenre().toUpperCase()));
                }
                p.setReservation(reservation);
                return p;
            }).collect(Collectors.toList());
        }

        if (Boolean.TRUE.equals(request.getBesoinHebergement()) && listeParticipants.isEmpty()) {
            Participant reserviste = new Participant();
            reserviste.setNom("RÉSERVISTE");
            reserviste.setPrenom("Auto");
            reserviste.setMatricule("AUTO-GEN");
            reserviste.setReservation(reservation);
            listeParticipants.add(reserviste);
        }

        if (reservation.getParticipants() != null) {
            reservation.getParticipants().addAll(listeParticipants);
        } else {
            reservation.setParticipants(listeParticipants);
        }

        return reservationRepository.save(reservation);
    }

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    // ==========================================
    // SUPPRESSION ET LIBÉRATION DES PLACES
    // ==========================================
    @Transactional
    public void supprimer(Long id) {
        // 1. Libérer les lits occupés
        List<AffectationLit> litsOccupes = affectationLitRepository.findAll().stream()
                .filter(aff -> aff.getReservation() != null && aff.getReservation().getId().equals(id))
                .collect(Collectors.toList());
        if (!litsOccupes.isEmpty()) {
            affectationLitRepository.deleteAll(litsOccupes);
        }

        // 2. Libérer la salle occupée
        List<AffectationSalle> sallesOccupees = affectationSalleRepository.findAll().stream()
                .filter(aff -> aff.getReservation() != null && aff.getReservation().getId().equals(id))
                .collect(Collectors.toList());
        if (!sallesOccupees.isEmpty()) {
            affectationSalleRepository.deleteAll(sallesOccupees);
        }

        // 3. Supprimer la réservation
        reservationRepository.deleteById(id);
    }

    @Transactional
    public void affecterLitsAutomatiquement(Reservation res) {
        if (!Boolean.TRUE.equals(res.getBesoinHebergement())) return;

        List<Participant> participants = res.getParticipants();

        for (Participant participant : participants) {
            boolean litTrouve = false;

            // CORRECTION ICI : On utilise directement le GenreEnum
            List<Chambre> chambresDuMemeGenre = chambreRepository
                    .findByCentreIdAndGenreOrderByNumeroAsc(res.getCentre().getId(), participant.getGenre());

            for (Chambre chambre : chambresDuMemeGenre) {
                for (Lit lit : chambre.getLits()) {
                    long occupations = affectationLitRepository.countOccupationsPourLitEtDates(
                            lit.getId(), res.getDateDebut(), res.getDateFin());

                    if (occupations == 0) {
                        AffectationLit affectation = new AffectationLit();
                        affectation.setParticipant(participant);
                        affectation.setLit(lit);
                        affectation.setDateDebut(res.getDateDebut());
                        affectation.setDateFin(res.getDateFin());
                        affectation.setReservation(res);
                        affectation.setStatut(StatutEnum.VALIDEE);

                        affectationLitRepository.save(affectation);
                        litTrouve = true;
                        break;
                    }
                }
                if (litTrouve) break;
            }

            if (!litTrouve) {
                throw new RuntimeException("Capacité insuffisante : Aucun lit libre trouvé pour "
                        + participant.getNom() + " (Genre: " + participant.getGenre() + ")");
            }
        }
    }

    @Transactional
    public void affecterSalleAutomatiquement(Reservation res) {
        if (!Boolean.TRUE.equals(res.getBesoinSalle()) || res.getSalle() == null) {
            return;
        }

        int chevauchements = affectationSalleRepository.countChevauchements(
                res.getSalle().getId(), res.getDateDebut(), res.getDateFin());

        if (chevauchements > 0) {
            throw new RuntimeException("Erreur : La salle " + res.getSalle().getNom() + " vient d'être prise par une autre réservation !");
        }

        AffectationSalle affectationSalle = new AffectationSalle();
        affectationSalle.setReservation(res);
        affectationSalle.setSalle(res.getSalle());
        affectationSalle.setDateDebut(res.getDateDebut());
        affectationSalle.setDateFin(res.getDateFin());
        affectationSalle.setStatut(StatutEnum.VALIDEE);

        affectationSalleRepository.save(affectationSalle);
    }

    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Erreur : Réservation introuvable avec l'ID " + id));
    }

    @Transactional
    public Reservation sauvegarder(Reservation reservation) {
        return reservationRepository.save(reservation);
    }

    public java.util.Map<String, Integer> getCapaciteHebergement(Long centreId) {
        java.util.Map<String, Integer> capacite = new java.util.HashMap<>();
        int totalHommes = 0;
        int totalFemmes = 0;

        List<Chambre> chambresHommes = chambreRepository.findByCentreIdAndGenreOrderByNumeroAsc(centreId, GenreEnum.HOMME);
        for (Chambre c : chambresHommes) {
            if (c.getLits() != null) totalHommes += c.getLits().size();
        }

        List<Chambre> chambresFemmes = chambreRepository.findByCentreIdAndGenreOrderByNumeroAsc(centreId, GenreEnum.FEMME);
        for (Chambre c : chambresFemmes) {
            if (c.getLits() != null) totalFemmes += c.getLits().size();
        }

        int occupesHommes = 0;
        int occupesFemmes = 0;
        Date aujourdhui = new Date();

        List<AffectationLit> affectations = affectationLitRepository.findAll();
        for (AffectationLit aff : affectations) {
            if (aff.getDateFin() != null && aff.getDateFin().after(aujourdhui)
                    && aff.getStatut() == StatutEnum.VALIDEE && aff.getLit() != null) {

                if (aff.getLit().getChambre().getCentre().getId().equals(centreId)) {
                    if (aff.getLit().getChambre().getGenre() == GenreEnum.HOMME) {
                        occupesHommes++;
                    } else if (aff.getLit().getChambre().getGenre() == GenreEnum.FEMME) {
                        occupesFemmes++;
                    }
                }
            }
        }

        capacite.put("hommesMax", totalHommes);
        capacite.put("femmesMax", totalFemmes);
        capacite.put("hommesDispo", Math.max(0, totalHommes - occupesHommes));
        capacite.put("femmesDispo", Math.max(0, totalFemmes - occupesFemmes));
        return capacite;
    }
}