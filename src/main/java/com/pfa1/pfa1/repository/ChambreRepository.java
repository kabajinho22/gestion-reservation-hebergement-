package com.pfa1.pfa1.repository;

import com.pfa1.pfa1.enums.GenreEnum;
import com.pfa1.pfa1.model.Chambre;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChambreRepository extends JpaRepository<Chambre, Long> {
    // Permet de récupérer les chambres d'un centre filtrées par genre et triées par numéro (pour la cascade)
    List<Chambre> findByCentreIdAndGenreOrderByNumeroAsc(Long centreId, GenreEnum genre);
    List<Chambre> findByCentreIdAndGenreOrderByNumeroAsc(Long centreId, String genre);

}