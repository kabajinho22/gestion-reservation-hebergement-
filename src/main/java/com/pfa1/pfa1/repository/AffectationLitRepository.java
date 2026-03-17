package com.pfa1.pfa1.repository;

import com.pfa1.pfa1.model.AffectationLit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Date;
import java.util.List;

public interface AffectationLitRepository extends JpaRepository<AffectationLit, Long> {

    // 1. Requête utilisée par ton ReservationService (Algorithme automatique)
    @Query("SELECT COUNT(a) FROM AffectationLit a WHERE a.lit.id = :litId AND a.dateDebut < :dateFin AND a.dateFin > :dateDebut")
    long countOccupationsPourLitEtDates(@Param("litId") Long litId, @Param("dateDebut") Date dateDebut, @Param("dateFin") Date dateFin);

    // 2. Requête utilisée par ton RessourceService (Affectation manuelle)
    @Query("SELECT COUNT(a) FROM AffectationLit a WHERE a.lit.id = :litId AND a.dateDebut < :dateFin AND a.dateFin > :dateDebut")
    long countChevauchementsLit(@Param("litId") Long litId, @Param("dateDebut") Date dateDebut, @Param("dateFin") Date dateFin);
    // Récupère les lits attribués pour une demande spécifique
    List<AffectationLit> findByReservationId(Long reservationId);
}