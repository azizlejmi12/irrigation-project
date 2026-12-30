package tn.itbs.irrigation.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tn.itbs.irrigation.EvenementTraite;

@Repository
public interface EvenementTraiteRepository extends JpaRepository<EvenementTraite, String> {
}