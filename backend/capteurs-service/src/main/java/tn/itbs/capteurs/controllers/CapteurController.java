package tn.itbs.capteurs.controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.itbs.capteurs.Capteur;
import tn.itbs.capteurs.dtos.CapteurDto;
import tn.itbs.capteurs.services.CapteurService;

@RestController
@RequestMapping("/api/capteurs")
public class CapteurController {

	@Autowired
	private CapteurService capteurService;

	@PostMapping
	public ResponseEntity<String> ajouter(@RequestBody Capteur capteur) {
		return capteurService.ajouter(capteur);
	}

	@GetMapping
	public List<CapteurDto> lister() {
		return capteurService.lister();
	}

	@GetMapping("/{id}")
	public CapteurDto consulter(@PathVariable Long id) {
		return capteurService.consulter(id);
	}

	@PutMapping("/{id}")
	public ResponseEntity<String> update(@PathVariable Long id, @RequestBody Capteur capteur) {
		return capteurService.update(id, capteur);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> supprimer(@PathVariable Long id) {
		return capteurService.supprimer(id);
	}
}