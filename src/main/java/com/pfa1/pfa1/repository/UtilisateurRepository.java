package com.pfa1.pfa1.repository;

import com.pfa1.pfa1.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    // Cette méthode va permettre à Spring de chercher un utilisateur par son login
    Optional<Utilisateur> findByUsername(String username);
}