package com.pfa1.pfa1.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.pfa1.pfa1.enums.StatutEnum;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.util.Date;

@Entity
@Data
@NoArgsConstructor
public class AffectationSalle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Date dateDebut;
    private Date dateFin;
    private Integer ordre;
    private String motifChangement;
    @Enumerated(EnumType.STRING)
    private StatutEnum statut;

    // Lien vers le dossier global
    @ManyToOne
    @JoinColumn(name = "reservation_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JsonIgnore
    private Reservation reservation;

    // Lien vers la salle physique concernée
    @ManyToOne
    @JoinColumn(name = "salle_id")
    private Salle salle;
}