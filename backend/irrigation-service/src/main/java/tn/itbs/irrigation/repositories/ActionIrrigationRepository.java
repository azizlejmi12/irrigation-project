package tn.itbs.irrigation.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import tn.itbs.irrigation.ActionIrrigation;

@Repository
public interface ActionIrrigationRepository extends JpaRepository<ActionIrrigation, Long> {

	List<ActionIrrigation> findByParcelleIdOrderByDateDebutDesc(Long parcelleId);
}