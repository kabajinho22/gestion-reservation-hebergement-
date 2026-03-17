package com.pfa1.pfa1.model;


import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import java.util.List;

@Entity
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Collaborateur extends Utilisateur {

    private String departement;
    private String poste;

    // Un collaborateur peut soumettre plusieurs réservations
    @OneToMany(mappedBy = "collaborateur")
    private List<Reservation> reservationsSoumises;
}
