package tn.itbs.irrigation.services;

import java.util.List;
import java.util.stream.Collectors;
import feign.FeignException;
import tn.itbs.irrigation.dtos.MesureDto;
import tn.itbs.irrigation.feign.CapteurFeign;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.Duration;
import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;

import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import tn.itbs.irrigation.dtos.DerniereMesureDto;
import tn.itbs.irrigation.exceptions.CapteursIndisponibleException;
import tn.itbs.irrigation.exceptions.CircuitOuvertException;
import tn.itbs.irrigation.Parcelle;
import tn.itbs.irrigation.dtos.ParcelleDto;
import tn.itbs.irrigation.repositories.ParcelleRepository;

@Service
public class ParcelleService {

	@Autowired
	private ParcelleRepository parcelleRepository;

	@Autowired
	private CapteurFeign capteurFeign;

	
	private static final Logger log = LoggerFactory.getLogger(ParcelleService.class);

	@Value("${irrigation.mesure.validite-minutes:10}")
	private long validiteMinutes;

	private final Retry retry = creerRetry();

	private Retry creerRetry() {
		RetryConfig config = RetryConfig.custom()
			.maxAttempts(3)
			.waitDuration(Duration.ofMillis(500))
			.retryExceptions(CapteursIndisponibleException.class)
			.ignoreExceptions(CircuitOuvertException.class)
			.build();
		Retry r = Retry.of("capteurs-service", config);
		r.getEventPublisher().onRetry(event ->
			log.warn("Capteurs indisponible : tentative {} echouee, nouvelle tentative dans 500 ms",
					event.getNumberOfRetryAttempts()));
		return r;
	}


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
		public DerniereMesureDto derniereMesure(Long id) {
		Parcelle parcelle = parcelleRepository.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parcelle non trouvée"));
		if (parcelle.getCapteurId() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Aucun capteur associé à cette parcelle");
		}
		try {
			MesureDto mesure = Retry
				.decorateSupplier(retry, () -> capteurFeign.derniereMesure(parcelle.getCapteurId()))
				.get();
			return new DerniereMesureDto(parcelle.getId(), mesure.capteurId(), mesure.valeur(),
					mesure.unite(), mesure.dateMesure(), "CAPTEURS");
		} catch (FeignException.NotFound e) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND,
				"Aucune mesure disponible (capteur introuvable ou sans mesure)");
		} catch (CapteursIndisponibleException e) {
			return mesureDeSecours(parcelle);
		}
	}

	private DerniereMesureDto mesureDeSecours(Parcelle parcelle) {
		if (parcelle.getDerniereHumidite() == null || parcelle.getDateDerniereMesure() == null) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"Capteurs indisponible et aucune mesure connue pour cette parcelle");
		}
		long age = Duration.between(parcelle.getDateDerniereMesure(), LocalDateTime.now()).toMinutes();
		if (age > validiteMinutes) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
				"Capteurs indisponible et derniere mesure trop ancienne (" + age + " min)");
		}
		log.warn("Fiabilite degradee : derniere mesure connue utilisee pour la parcelle {} (age {} min)",
				parcelle.getNom(), age);
		return new DerniereMesureDto(parcelle.getId(), parcelle.getCapteurId(),
				parcelle.getDerniereHumidite(), "%", parcelle.getDateDerniereMesure(), "DERNIERE_MESURE_CONNUE");
	}
	}
