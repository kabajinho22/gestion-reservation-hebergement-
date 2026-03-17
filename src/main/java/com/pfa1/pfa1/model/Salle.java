package com.pfa1.pfa1.model;

import com.pfa1.pfa1.enums.TypeSalleEnum;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class Salle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    @Enumerated(EnumType.STRING)
    private TypeSalleEnum type;

    private Integer capacite;
    private String equipements;
    private Boolean disponible;

    @ManyToOne
    @JoinColumn(name = "centre_id")
    private Centre centre;
}