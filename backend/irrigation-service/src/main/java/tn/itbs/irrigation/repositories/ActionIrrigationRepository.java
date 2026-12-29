package tn.itbs.irrigation.repositories;
import tn.itbs.irrigation.StatutIrrigation;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tn.itbs.irrigation.ActionIrrigation;
import tn.itbs.irrigation.StatutIrrigation;

import java.util.Optional;

@Repository
public interface ActionIrrigationRepository extends JpaRepository<ActionIrrigation, Long> {

	List<ActionIrrigation> findByParcelleIdOrderByDateDebutDesc(Long parcelleId);

	Optional<ActionIrrigation> findFirstByParcelleIdAndStatut(Long parcelleId, StatutIrrigation statut);
}