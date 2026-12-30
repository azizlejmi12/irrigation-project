package tn.itbs.irrigation.feign;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import feign.FeignException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import tn.itbs.irrigation.dtos.MesureDto;
import tn.itbs.irrigation.exceptions.CapteursIndisponibleException;
import tn.itbs.irrigation.exceptions.CircuitOuvertException;

@Component
public class CapteurFeignFallbackFactory implements FallbackFactory<CapteurFeign> {

	private static final Logger log = LoggerFactory.getLogger(CapteurFeignFallbackFactory.class);

	@Override
	public CapteurFeign create(Throwable cause) {
		return new CapteurFeign() {
			@Override
			public MesureDto derniereMesure(Long capteurId) {
				// Reponse normale de Capteurs (404...) : ce n'est pas une panne
				if (cause instanceof FeignException fe && fe.status() >= 400 && fe.status() < 500) {
					throw fe;
				}
				if (cause instanceof CallNotPermittedException) {
					log.warn("Circuit breaker OUVERT : appel a capteurs-service refuse");
					throw new CircuitOuvertException(cause);
				}
				log.warn("Appel a capteurs-service en echec : {}", cause.getClass().getSimpleName());
				throw new CapteursIndisponibleException(cause);
			}
		};
	}
}