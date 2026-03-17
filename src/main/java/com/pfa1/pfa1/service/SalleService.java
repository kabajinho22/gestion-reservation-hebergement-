package com.pfa1.pfa1.service;

import com.pfa1.pfa1.model.Salle;
import com.pfa1.pfa1.enums.TypeSalleEnum;
import com.pfa1.pfa1.repository.SalleRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SalleService {

    private final SalleRepository salleRepository;

    public List<Salle> chercherSallesDisponibles(Long centreId, Date dateDebut, Date dateFin, int capacite, TypeSalleEnum type) {
        return salleRepository.findSallesLibres(centreId, dateDebut, dateFin, capacite, type);
    }

    public List<Salle> getAllSalles() {
        return salleRepository.findAll();
    }

    @Transactional
    public Salle sauvegarderSalle(Salle salle) {
        return salleRepository.save(salle);
    }

    @Transactional
    public void supprimerSalle(Long id) {
        salleRepository.deleteById(id);
    }
}