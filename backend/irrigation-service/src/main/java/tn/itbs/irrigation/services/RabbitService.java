package tn.itbs.irrigation.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import tn.itbs.irrigation.config.RabbitConfig;
import tn.itbs.irrigation.dtos.MesureEvt;

@Service
public class RabbitService {

	private static final Logger log = LoggerFactory.getLogger(RabbitService.class);

	@Autowired
	private DecisionService decisionService;

	@RabbitListener(queues = RabbitConfig.QUEUE)
	public void recevoirMesure(MesureEvt evt) {
		if (evt.getVersion() != 1) {
			log.warn("Version d'evenement non supportee : {}", evt.getVersion());
			return;
		}
		log.info("Mesure recue : capteur {} valeur {} {} (evenement {})",
				evt.getCapteurId(), evt.getValeur(), evt.getUnite(), evt.getEventId());

		decisionService.traiterMesure(evt);
	}
}