package tn.itbs.irrigation.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.itbs.irrigation.StatutIrrigation;
import tn.itbs.irrigation.dtos.ActionIrrigationDto;
import tn.itbs.irrigation.services.ActionIrrigationService;

@RestController
@RequestMapping("/api/irrigations")
public class ActionIrrigationController {

	@Autowired
	private ActionIrrigationService actionService;

	@PostMapping
	public ResponseEntity<String> ajouter(@RequestBody ActionIrrigationDto actionDto) {
		return actionService.ajouter(actionDto);
	}

	@GetMapping("/{id}")
	public ActionIrrigationDto consulter(@PathVariable Long id) {
		return actionService.consulter(id);
	}

	@GetMapping("/parcelle/{parcelleId}")
	public List<ActionIrrigationDto> consulterParParcelle(@PathVariable Long parcelleId) {
		return actionService.consulterParParcelle(parcelleId);
	}

	@PutMapping("/{id}/statut")
	public ResponseEntity<String> updateStatut(@PathVariable Long id, @RequestParam StatutIrrigation statut) {
		return actionService.updateStatut(id, statut);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> supprimer(@PathVariable Long id) {
		return actionService.supprimer(id);
	}
}