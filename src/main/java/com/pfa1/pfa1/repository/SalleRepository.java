package com.pfa1.pfa1.repository;

import com.pfa1.pfa1.model.Salle;
import com.pfa1.pfa1.enums.TypeSalleEnum; // <-- L'IMPORT EST IMPORTANT
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository
public interface SalleRepository extends JpaRepository<Salle, Long> {

    @Query("SELECT s FROM Salle s WHERE s.centre.id = :centreId " +
            "AND s.capacite >= :capacite " +
            "AND s.type = :type " +
            "AND s.id NOT IN (" +
            "  SELECT r.salle.id FROM Reservation r WHERE r.salle IS NOT NULL " +
            "  AND (:dateDebut <= r.dateFin AND :dateFin >= r.dateDebut)" +
            ")")
    List<Salle> findSallesLibres(@Param("centreId") Long centreId,
                                 @Param("dateDebut") Date dateDebut,
                                 @Param("dateFin") Date dateFin,
                                 @Param("capacite") int capacite,
                                 @Param("type") TypeSalleEnum type); // <-- CORRIGÉ ICI
}