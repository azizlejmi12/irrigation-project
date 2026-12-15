package tn.itbs.capteurs.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tn.itbs.capteurs.Capteur;

@Repository
public interface CapteurRepository extends JpaRepository<Capteur, Long> {
}