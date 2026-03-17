package com.pfa1.pfa1.repository;

import com.pfa1.pfa1.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // VÉRIFICATION DE LA SALLE
    @Query("SELECT COUNT(r) > 0 FROM Reservation r WHERE r.salle.id = :salleId " +
            "AND r.besoinSalle = true " +
            "AND (:dateDebut <= r.dateFin AND :dateFin >= r.dateDebut)") // <-- CORRIGÉ ICI
    boolean isSalleOccupee(@Param("salleId") Long salleId,
                           @Param("dateDebut") Date dateDebut,
                           @Param("dateFin") Date dateFin);

    @Query("SELECT COUNT(r) > 0 FROM Reservation r WHERE r.centre.id = :centreId " +
            "AND r.besoinHebergement = true " +
            "AND (:dateDebut <= r.dateFin AND :dateFin >= r.dateDebut)") // <-- CORRIGÉ ICI
    boolean isHebergementOccupe(@Param("centreId") Long centreId,
                                @Param("dateDebut") Date dateDebut,
                                @Param("dateFin") Date dateFin);
}