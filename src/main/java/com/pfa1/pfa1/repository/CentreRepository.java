package com.pfa1.pfa1.repository;

import com.pfa1.pfa1.model.Centre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CentreRepository extends JpaRepository<Centre, Long> {

    // Si tu veux filtrer les centres par ville plus tard
    List<Centre> findByVille(String ville);
}
