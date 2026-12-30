package tn.itbs.irrigation.services;
import tn.itbs.irrigation.EvenementTraite;
import tn.itbs.irrigation.repositories.EvenementTraiteRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.itbs.irrigation.ActionIrrigation;
import tn.itbs.irrigation.Parcelle;
import tn.itbs.irrigation.StatutIrrigation;
import tn.itbs.irrigation.dtos.MesureEvt;
import tn.itbs.irrigation.repositories.ActionIrrigationRepository;
import tn.itbs.irrigation.repositories.ParcelleRepository;

@Service
public class DecisionService {

	private static final Logger log = LoggerFactory.getLogger(DecisionService.class);

	// Valeurs par defaut d'un arrosage automatique (simplifiees)
	private static final int DUREE_PAR_DEFAUT = 30;
	private static final double LITRES_PAR_HECTARE_MINUTE = 50.0;

	@Autowired
	private ParcelleRepository parcelleRepository;

	@Autowired
	private ActionIrrigationRepository actionRepository;

	@Autowired
	private EvenementTraiteRepository evenementRepository;

	@Transactional
	public void traiterMesure(MesureEvt evt) {
		if (evt.getValeur() == null) {
			log.warn("Mesure sans valeur ignoree (evenement {})", evt.getEventId());
			return;
		}
		// Idempotence : un evenement deja traite est ignore
		if (evenementRepository.existsById(evt.getEventId())) {
			log.info("Evenement {} deja traite : doublon ignore", evt.getEventId());
			return;
		}
		List<Parcelle> parcelles = parcelleRepository.findByCapteurId(evt.getCapteurId());
		for (Parcelle parcelle : parcelles) {
			decider(parcelle, evt);
		}
		// On note l'evenement comme traite, dans la meme transaction que les decisions
		evenementRepository.save(new EvenementTraite(evt.getEventId(), LocalDateTime.now()));
	}

	private void decider(Parcelle parcelle, MesureEvt evt) {
		double humidite = evt.getValeur();

		// On garde en memoire la derniere mesure connue
		parcelle.setDerniereHumidite(humidite);
		parcelle.setDateDerniereMesure(evt.getDateMesure());
		parcelleRepository.save(parcelle);

		// L'etat = existe-t-il un arrosage EN_COURS pour cette parcelle ?
		Optional<ActionIrrigation> enCours = actionRepository
			.findFirstByParcelleIdAndStatut(parcelle.getId(), StatutIrrigation.EN_COURS);

		if (enCours.isEmpty() && humidite < parcelle.getSeuilHumiditeMin()) {
			demarrer(parcelle, humidite);
		} else if (enCours.isPresent() && humidite >= parcelle.getSeuilHumiditeMax()) {
			arreter(enCours.get(), parcelle, humidite);
		} else {
			log.info("Parcelle {} : humidite {} (seuils {} - {}), arrosage {} -> aucun changement",
					parcelle.getNom(), humidite, parcelle.getSeuilHumiditeMin(),
					parcelle.getSeuilHumiditeMax(), enCours.isPresent() ? "en cours" : "arrete");
		}
	}

	private void demarrer(Parcelle parcelle, double humidite) {
		double superficie = parcelle.getSuperficie() != null ? parcelle.getSuperficie() : 0.0;

		ActionIrrigation action = new ActionIrrigation();
		action.setParcelle(parcelle);
		action.setDateDebut(LocalDateTime.now());
		action.setDuree(DUREE_PAR_DEFAUT);
		action.setVolumeEau(superficie * LITRES_PAR_HECTARE_MINUTE * DUREE_PAR_DEFAUT);
		action.setStatut(StatutIrrigation.EN_COURS);
		actionRepository.save(action);

		log.info("ARROSAGE DEMARRE : parcelle {} (humidite {} < seuil min {})",
				parcelle.getNom(), humidite, parcelle.getSeuilHumiditeMin());
	}

	private void arreter(ActionIrrigation action, Parcelle parcelle, double humidite) {
		action.setStatut(StatutIrrigation.TERMINEE);
		actionRepository.save(action);

		log.info("ARROSAGE ARRETE : parcelle {} (humidite {} >= seuil max {})",
				parcelle.getNom(), humidite, parcelle.getSeuilHumiditeMax());
	}
}