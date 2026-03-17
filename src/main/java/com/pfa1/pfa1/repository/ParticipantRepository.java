package com.pfa1.pfa1.repository;

import com.pfa1.pfa1.model.Participant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ParticipantRepository extends JpaRepository<Participant, Long> {

    // Permet de retrouver un participant grâce à son matricule ONCF
    Optional<Participant> findByMatricule(String matricule);
}