package tn.itbs.capteurs.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.itbs.capteurs.dtos.MesureDto;
import tn.itbs.capteurs.services.MesureService;

@RestController
@RequestMapping("/api/mesures")
public class MesureController {

	@Autowired
	private MesureService mesureService;

	@PostMapping
	public ResponseEntity<String> ajouter(@RequestBody MesureDto mesureDto) {
		return mesureService.ajouter(mesureDto);
	}

	@GetMapping("/{id}")
	public MesureDto consulter(@PathVariable Long id) {
		return mesureService.consulter(id);
	}

	@GetMapping("/capteur/{capteurId}")
	public List<MesureDto> consulterParCapteur(@PathVariable Long capteurId) {
		return mesureService.consulterParCapteur(capteurId);
	}

	@GetMapping("/capteur/{capteurId}/derniere")
	public MesureDto derniereMesure(@PathVariable Long capteurId) {
		return mesureService.derniereMesure(capteurId);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> supprimer(@PathVariable Long id) {
		return mesureService.supprimer(id);
	}
}