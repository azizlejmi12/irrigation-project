package tn.itbs.irrigation.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.itbs.irrigation.dtos.DerniereMesureDto;
import tn.itbs.irrigation.dtos.MesureDto;

import tn.itbs.irrigation.Parcelle;
import tn.itbs.irrigation.dtos.ParcelleDto;
import tn.itbs.irrigation.services.ParcelleService;

@RestController
@RequestMapping("/api/parcelles")
public class ParcelleController {

	@Autowired
	private ParcelleService parcelleService;

	@PostMapping
	public ResponseEntity<String> ajouter(@RequestBody Parcelle parcelle) {
		return parcelleService.ajouter(parcelle);
	}

	@GetMapping
	public List<ParcelleDto> lister() {
		return parcelleService.lister();
	}

	@GetMapping("/{id}")
	public ParcelleDto consulter(@PathVariable Long id) {
		return parcelleService.consulter(id);
	}

	@PutMapping("/{id}")
	public ResponseEntity<String> update(@PathVariable Long id, @RequestBody Parcelle parcelle) {
		return parcelleService.update(id, parcelle);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> supprimer(@PathVariable Long id) {
		return parcelleService.supprimer(id);
	}
	@GetMapping("/{id}/derniere-mesure")
	public DerniereMesureDto derniereMesure(@PathVariable Long id) {
		return parcelleService.derniereMesure(id);
	}
}