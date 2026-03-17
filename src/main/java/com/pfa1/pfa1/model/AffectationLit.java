package com.pfa1.pfa1.model;

import com.pfa1.pfa1.enums.StatutEnum;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;

@Entity
@Data
@NoArgsConstructor
public class AffectationLit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Les dates utilisées par tes services
    private Date dateDebut;
    private Date dateFin;

    // Le statut utilisé dans ton RessourceService
    @Enumerated(EnumType.STRING)
    private StatutEnum statut;

    // La liaison avec la réservation (utilisée dans tes deux services)
    @ManyToOne
    @JoinColumn(name = "reservation_id")
    private Reservation reservation;

    // La chambre/lit concerné
    @ManyToOne
    @JoinColumn(name = "lit_id")
    private Lit lit;

    // Le participant qui occupe le lit
    @OneToOne
    @JoinColumn(name = "participant_id")
    private Participant participant;
}