package tn.itbs.irrigation.services;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryConfig;
import tn.itbs.irrigation.config.RabbitConfig;
import tn.itbs.irrigation.dtos.MesureEvt;

@Service
public class RabbitService {

	private static final Logger log = LoggerFactory.getLogger(RabbitService.class);

	@Autowired
	private DecisionService decisionService;

	private final Retry retry = creerRetry();

	private Retry creerRetry() {
		RetryConfig config = RetryConfig.custom()
			.maxAttempts(3)
			.waitDuration(Duration.ofSeconds(1))
			.build();
		Retry r = Retry.of("traitement-mesure", config);
		r.getEventPublisher().onRetry(event ->
			log.warn("Traitement de la mesure en echec : tentative {} echouee, nouvelle tentative dans 1 s",
					event.getNumberOfRetryAttempts()));
		return r;
	}

	@RabbitListener(queues = RabbitConfig.QUEUE)
	public void recevoirMesure(MesureEvt evt) {
		// Messages invalides : inutile de reessayer, direct en dead-letter queue
		if (evt.getEventId() == null) {
			throw new AmqpRejectAndDontRequeueException("Evenement sans eventId");
		}
		if (evt.getVersion() != 1) {
			throw new AmqpRejectAndDontRequeueException("Version d'evenement non supportee : " + evt.getVersion());
		}
		log.info("Mesure recue : capteur {} valeur {} {} (evenement {})",
				evt.getCapteurId(), evt.getValeur(), evt.getUnite(), evt.getEventId());

		try {
			Retry.decorateRunnable(retry, () -> decisionService.traiterMesure(evt)).run();
		} catch (Exception e) {
			log.error("Echec definitif du traitement de l'evenement {} : envoi en dead-letter queue", evt.getEventId());
			throw new AmqpRejectAndDontRequeueException("Echec apres 3 tentatives", e);
		}
	}
}