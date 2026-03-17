package com.pfa1.pfa1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class Lit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numero; // Ex: "Lit A", "Lit B"

    private Boolean disponible = true;

    @ManyToOne
    @JoinColumn(name = "chambre_id")
    @JsonIgnoreProperties("lits")
    private Chambre chambre;
}