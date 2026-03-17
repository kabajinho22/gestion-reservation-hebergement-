package com.pfa1.pfa1.dto.request;

import lombok.Data;
import java.util.Date;

@Data
public class AffectationSalleRequest {

    // L'ID du dossier "parent" (ex: 1)
    private Long reservationId;

    // L'ID de la salle physique choisie (ex: 2 pour la "Salle Réunion A")
    private Long salleId;

    // Les dates exactes d'occupation de cette salle
    private Date dateDebut;
    private Date dateFin;

    // Pour l'historique (ex: 1 pour la première salle, 2 s'il y a un changement en cours de formation)
    private Integer ordre;

    // Optionnel : si on doit changer de salle en urgence (panne clim, etc.)
    private String motifChangement;
}