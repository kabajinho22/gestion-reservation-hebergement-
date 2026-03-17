package com.pfa1.pfa1.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username; // Le login (ex: matricule ou nom)

    @Column(nullable = false)
    private String password; // Le mot de passe crypté

    private String nomComplet;

    private String role; // "ADMIN" ou "COLLABORATEUR"
    @ManyToOne
    @JoinColumn(name = "centre_id")
    private Centre centre;
}