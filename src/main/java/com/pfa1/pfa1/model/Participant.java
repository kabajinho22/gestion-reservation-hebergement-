package com.pfa1.pfa1.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.pfa1.pfa1.enums.GenreEnum;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class Participant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String matricule;
    private String nom;
    private String prenom;
    private String organisme;

    @Enumerated(EnumType.STRING)
    private GenreEnum genre;

    @ManyToOne
    @JoinColumn(name = "reservation_id")
    @JsonBackReference // AJOUTER CECI
    private Reservation reservation;
}