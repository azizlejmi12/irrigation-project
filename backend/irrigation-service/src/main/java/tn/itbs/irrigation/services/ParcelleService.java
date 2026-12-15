package tn.itbs.irrigation.services;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import tn.itbs.irrigation.Parcelle;
import tn.itbs.irrigation.dtos.ParcelleDto;
import tn.itbs.irrigation.repositories.ParcelleRepository;

@Service
public class ParcelleService {

	@Autowired
	private ParcelleRepository parcelleRepository;

	private void verifierSeuils(Parcelle parcelle) {
		if (parcelle.getSeuilHumiditeMin() == null || parcelle.getSeuilHumiditeMax() == null
				|| parcelle.getSeuilHumiditeMin() >= parcelle.getSeuilHumiditeMax()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
				"seuilHumiditeMin doit être inférieur à seuilHumiditeMax");
		}
	}

	public ResponseEntity<String> ajouter(Parcelle parcelle) {
		if (parcelle.getId() != null && parcelleRepository.existsById(parcelle.getId())) {
			throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "Parcelle existante");
		}
		verifierSeuils(parcelle);
		parcelleRepository.save(parcelle);
		return ResponseEntity.ok("Parcelle ajoutée avec succès");
	}

	public ParcelleDto consulter(Long id) {
		Parcelle parcelle = parcelleRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parcelle non trouvée"));
		return ParcelleDto.toDto(parcelle);
	}

	public List<ParcelleDto> lister() {
		return parcelleRepository.findAll()
			.stream()
			.map(ParcelleDto::toDto)
			.collect(Collectors.toList());
	}

	public ResponseEntity<String> update(Long id, Parcelle parc) {
		verifierSeuils(parc);
		parcelleRepository.findById(id).ifPresentOrElse(
			p -> {
				p.setNom(parc.getNom());
				p.setSuperficie(parc.getSuperficie());
				p.setSeuilHumiditeMin(parc.getSeuilHumiditeMin());
				p.setSeuilHumiditeMax(parc.getSeuilHumiditeMax());
				p.setCapteurId(parc.getCapteurId());
				parcelleRepository.save(p);
			},
			() -> {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Parcelle n'existe pas");
			}
		);
		return ResponseEntity.ok("Parcelle mise à jour avec succès");
	}

	public ResponseEntity<String> supprimer(Long id) {
		parcelleRepository.findById(id).ifPresentOrElse(
			p -> parcelleRepository.deleteById(id),
			() -> {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Parcelle n'existe pas");
			}
		);
		return ResponseEntity.ok("Parcelle supprimée avec succès");
	}
}