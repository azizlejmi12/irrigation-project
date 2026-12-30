package tn.itbs.irrigation.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tn.itbs.irrigation.Parcelle;

@Repository
public interface ParcelleRepository extends JpaRepository<Parcelle, Long> {

	List<Parcelle> findByCapteurId(Long capteurId);
}