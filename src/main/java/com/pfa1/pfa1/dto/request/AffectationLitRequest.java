package com.pfa1.pfa1.dto.request;

import lombok.Data;
import java.util.Date;

@Data
public class AffectationLitRequest {

    private Long reservationId;

    // NOUVEAUTÉ : On doit savoir QUEL agent de l'ONCF va dormir dans ce lit
    private Long participantId;

    private Long litId;

    private Date dateArrivee;
    private Date dateDepart;
}