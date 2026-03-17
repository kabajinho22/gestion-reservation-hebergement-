package com.pfa1.pfa1.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.pfa1.pfa1.enums.GenreEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Data // <-- TRÈS IMPORTANT : C'est Lombok qui génère automatiquement le getType() et setType()
@NoArgsConstructor
@AllArgsConstructor
public class Chambre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numero;

    private Integer etage;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private GenreEnum genre; // "HOMME" ou "FEMME"

    // ==========================================
    // NOUVEAU : Ajoute cette ligne pour corriger l'erreur !
    // ==========================================
    private String type;

    @ManyToOne
    @JoinColumn(name = "centre_id")
    private Centre centre;

    // Assure-toi d'avoir CascadeType.ALL pour que la suppression d'une chambre supprime ses lits
    @OneToMany(mappedBy = "chambre", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties("chambre")
    private List<Lit> lits;
}