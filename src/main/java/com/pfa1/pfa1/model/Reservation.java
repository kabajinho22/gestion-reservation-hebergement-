package com.pfa1.pfa1.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.pfa1.pfa1.enums.SourceEnum;
import com.pfa1.pfa1.enums.StatutEnum;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Date;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String reference;

    private Date dateDebut;
    private Date dateFin;
    private Date dateCreation;

    @Enumerated(EnumType.STRING)
    private StatutEnum statut;

    @Enumerated(EnumType.STRING)
    private SourceEnum source;

    private Boolean besoinSalle;
    private Boolean besoinHebergement;
    private String motif;
    private String motifRefus;

    @ManyToOne
    @JoinColumn(name = "collaborateur_id")
    private Collaborateur collaborateur;

    @ManyToOne
    @JoinColumn(name = "centre_id")
    private Centre centre;

    // CHANGEMENT ICI : On enlève JsonIgnore et on met ManagedReference
    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<Participant> participants;

    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AffectationSalle> affectationsSalles;

    @ManyToOne
    @JoinColumn(name = "salle_id")
    private Salle salle;
}