package com.pfa1.pfa1.dto.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;
import java.util.List;

@Data
public class ReservationCreateRequest {

    private Long id;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date dateDebut;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date dateFin;
    private Boolean besoinSalle;
    private Boolean besoinHebergement;
    private String motif;
    private Long salleId;           // L'ID de la salle choisie dans la liste déroulante


    private Long centreId;          // L'ID du centre choisi dans la liste déroulante
    private Long collaborateurId;   // L'ID de celui qui fait la demande

    // La liste des participants saisis dans le formulaire React
    private List<ParticipantDto> participants;

    // Sous-classe pour représenter un participant venant du formulaire
    @Data
    public static class ParticipantDto {
        private String matricule;
        private String nom;
        private String prenom;
        private String genre; // "HOMME" ou "FEMME"
        private String organisme;
    }
}