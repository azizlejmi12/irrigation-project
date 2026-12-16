package tn.itbs.irrigation.services;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import tn.itbs.irrigation.Parcelle;
import tn.itbs.irrigation.config.RabbitConfig;
import tn.itbs.irrigation.dtos.MesureEvt;
import tn.itbs.irrigation.repositories.ParcelleRepository;

@Service
public class RabbitService {

	private static final Logger log = LoggerFactory.getLogger(RabbitService.class);

	@Autowired
	private ParcelleRepository parcelleRepository;

	@RabbitListener(queues = RabbitConfig.QUEUE)
	public void recevoirMesure(MesureEvt evt) {
		if (evt.getVersion() != 1) {
			log.warn("Version d'evenement non supportee : {}", evt.getVersion());
			return;
		}
		log.info("Mesure recue : capteur {} valeur {} {} (evenement {})",
				evt.getCapteurId(), evt.getValeur(), evt.getUnite(), evt.getEventId());

		List<Parcelle> parcelles = parcelleRepository.findByCapteurId(evt.getCapteurId());
		for (Parcelle p : parcelles) {
			log.info("Parcelle concernee : {} (seuils {} - {})",
					p.getNom(), p.getSeuilHumiditeMin(), p.getSeuilHumiditeMax());
		}
	}
}