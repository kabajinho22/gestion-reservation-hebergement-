package com.pfa1.pfa1.repository;

import com.pfa1.pfa1.model.Lit;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LitRepository extends JpaRepository<Lit, Long> {

    // On récupère simplement la liste des lits d'une chambre
    List<Lit> findByChambreId(Long chambreId);

}