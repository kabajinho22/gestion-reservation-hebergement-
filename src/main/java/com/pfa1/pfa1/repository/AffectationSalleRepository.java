package com.pfa1.pfa1.repository;

import com.pfa1.pfa1.model.AffectationSalle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface AffectationSalleRepository extends JpaRepository<AffectationSalle, Long> {
    // Récupérer toutes les salles utilisées pour une réservation spécifique (pour ton historique)
    List<AffectationSalle> findByReservationIdOrderByOrdreAsc(Long reservationId);
    @Query("SELECT COUNT(a) FROM AffectationSalle a WHERE a.salle.id = :salleId " +
            "AND (a.dateDebut <= :dateFin AND a.dateFin >= :dateDebut)")
    int countChevauchements(
            @Param("salleId") Long salleId,
            @Param("dateDebut") Date dateDebut,
            @Param("dateFin") Date dateFin
    );
}