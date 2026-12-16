package tn.itbs.capteurs.services;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import tn.itbs.capteurs.Capteur;
import tn.itbs.capteurs.EtatCapteur;
import tn.itbs.capteurs.Mesure;
import tn.itbs.capteurs.dtos.MesureDto;
import tn.itbs.capteurs.repositories.CapteurRepository;
import tn.itbs.capteurs.repositories.MesureRepository;
import tn.itbs.capteurs.config.RabbitConfig;
import tn.itbs.capteurs.dtos.MesureEvt;


@Service
public class MesureService {

	@Autowired
	private MesureRepository mesureRepository;

	@Autowired
	private CapteurRepository capteurRepository;

	@Autowired
	private RabbitTemplate rabbitTemplate;

	public ResponseEntity<String> ajouter(MesureDto mesureDto) {
		if (mesureDto.capteurId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "capteurId obligatoire");
		}
		Capteur capteur = capteurRepository.findById(mesureDto.capteurId())
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Capteur non trouvé"));
		if (capteur.getEtat() != EtatCapteur.ACTIF) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Capteur non actif");
		}
		Mesure mesure = mesureDto.toEntity();
		mesure.setCapteur(capteur);
		if (mesure.getDateMesure() == null) {
			mesure.setDateMesure(LocalDateTime.now());
		}
		Mesure enregistree = mesureRepository.save(mesure);

		MesureEvt evt = new MesureEvt(
			UUID.randomUUID().toString(),
			1,
			enregistree.getId(),
			capteur.getId(),
			enregistree.getValeur(),
			enregistree.getUnite(),
			enregistree.getDateMesure()
		);
		rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY, evt);
		return ResponseEntity.ok("Mesure ajoutée avec succès");
	}

	public MesureDto consulter(Long id) {
		Mesure mesure = mesureRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mesure non trouvée"));
		return MesureDto.toDto(mesure);
	}

	public List<MesureDto> consulterParCapteur(Long capteurId) {
		capteurRepository.findById(capteurId).orElseThrow(
			() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Capteur non trouvé")
		);
		return mesureRepository.findByCapteurIdOrderByDateMesureDesc(capteurId)
			.stream()
			.map(MesureDto::toDto)
			.collect(Collectors.toList());
	}

	public MesureDto derniereMesure(Long capteurId) {
		capteurRepository.findById(capteurId).orElseThrow(
			() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Capteur non trouvé")
		);
		Mesure mesure = mesureRepository.findFirstByCapteurIdOrderByDateMesureDesc(capteurId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucune mesure pour ce capteur"));
		return MesureDto.toDto(mesure);
	}

	public ResponseEntity<String> supprimer(Long id) {
		mesureRepository.findById(id).ifPresentOrElse(
			m -> mesureRepository.deleteById(id),
			() -> {
				throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Mesure n'existe pas");
			}
		);
		return ResponseEntity.ok("Mesure supprimée avec succès");
	}
}