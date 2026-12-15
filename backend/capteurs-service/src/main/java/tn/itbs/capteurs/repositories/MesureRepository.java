package tn.itbs.capteurs.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tn.itbs.capteurs.Mesure;

@Repository
public interface MesureRepository extends JpaRepository<Mesure, Long> {

	List<Mesure> findByCapteurIdOrderByDateMesureDesc(Long capteurId);

	Optional<Mesure> findFirstByCapteurIdOrderByDateMesureDesc(Long capteurId);
}