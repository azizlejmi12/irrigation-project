package tn.itbs.irrigation.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import tn.itbs.irrigation.ActionIrrigation;
import tn.itbs.irrigation.Parcelle;
import tn.itbs.irrigation.StatutIrrigation;
import tn.itbs.irrigation.dtos.ActionIrrigationDto;
import tn.itbs.irrigation.repositories.ActionIrrigationRepository;
import tn.itbs.irrigation.repositories.ParcelleRepository;

@Service
public class ActionIrrigationService {

	@Autowired
	private ActionIrrigationRepository actionRepository;

	@Autowired
	private ParcelleRepository parcelleRepository;

	public ResponseEntity<String> ajouter(ActionIrrigationDto actionDto) {
		if (actionDto.parcelleId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "parcelleId obligatoire");
		}
		Parcelle parcelle = parcelleRepository.findById(actionDto.parcelleId())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parcelle non trouvée"));
		ActionIrrigation action = actionDto.toEntity();
		action.setParcelle(parcelle);
		if (action.getDateDebut() == null) {
			action.setDateDebut(LocalDateTime.now());
		}
		if (action.getStatut() == null) {
			action.setStatut(StatutIrrigation.PLANIFIEE);
		}
		actionRepository.save(action);
		return ResponseEntity.ok("Action d'irrigation ajoutée avec succès");
	}

	public ActionIrrigationDto consulter(Long id) {
		ActionIrrigation action = actionRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Action d'irrigation non trouvée"));
		return ActionIrrigationDto.toDto(action);
	}

	public List<ActionIrrigationDto> consulterParParcelle(Long parcelleId) {
		parcelleRepository.findById(parcelleId).orElseThrow(
			() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parcelle non trouvée")
		);
		return actionRepository.findByParcelleIdOrderByDateDebutDesc(parcelleId)
			.stream()
			.map(ActionIrrigationDto::toDto)
			.collect(Collectors.toList());
	}

	public ResponseEntity<String> updateStatut(Long id, StatutIrrigation statut) {
		actionRepository.findById(id).ifPresentOrElse(
			a -> {
				a.setStatut(statut);
				actionRepository.save(a);
			},
			() -> {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Action d'irrigation n'existe pas");
			}
		);
		return ResponseEntity.ok("Statut mis à jour avec succès");
	}

	public ResponseEntity<String> supprimer(Long id) {
		actionRepository.findById(id).ifPresentOrElse(
			a -> actionRepository.deleteById(id),
			() -> {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Action d'irrigation n'existe pas");
			}
		);
		return ResponseEntity.ok("Action d'irrigation supprimée avec succès");
	}
}