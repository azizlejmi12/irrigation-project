package tn.itbs.capteurs.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import tn.itbs.capteurs.Capteur;
import tn.itbs.capteurs.dtos.CapteurDto;
import tn.itbs.capteurs.repositories.CapteurRepository;

@Service
public class CapteurService {

	@Autowired
	private CapteurRepository capteurRepository;

	public ResponseEntity<String> ajouter(Capteur capteur) {
		if (capteur.getId() != null && capteurRepository.existsById(capteur.getId())) {
			throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "Capteur existant");
		}
		capteurRepository.save(capteur);
		return ResponseEntity.ok("Capteur ajouté avec succès");
	}

	public CapteurDto consulter(Long id) {
		Capteur capteur = capteurRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Capteur non trouvé"));
		return CapteurDto.toDto(capteur);
	}

	public List<CapteurDto> lister() {
		return capteurRepository.findAll()
			.stream()
			.map(CapteurDto::toDto)
			.collect(Collectors.toList());
	}

	public ResponseEntity<String> update(Long id, Capteur cap) {
		capteurRepository.findById(id).ifPresentOrElse(
			c -> {
				c.setType(cap.getType());
				c.setLocalisation(cap.getLocalisation());
				c.setEtat(cap.getEtat());
				c.setDateInstallation(cap.getDateInstallation());
				capteurRepository.save(c);
			},
			() -> {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Capteur n'existe pas");
			}
		);
		return ResponseEntity.ok("Capteur mis à jour avec succès");
	}

	public ResponseEntity<String> supprimer(Long id) {
		capteurRepository.findById(id).ifPresentOrElse(
			c -> capteurRepository.deleteById(id),
			() -> {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Capteur n'existe pas");
			}
		);
		return ResponseEntity.ok("Capteur supprimé avec succès");
	}
}