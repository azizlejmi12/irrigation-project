package com.example.tp2.filters;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import reactor.core.publisher.Mono;

@Component
public class LoggingFilter implements GlobalFilter, Ordered {

	private static final Logger log = LoggerFactory.getLogger(LoggingFilter.class);

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
		long debut = System.currentTimeMillis();
		String methode = exchange.getRequest().getMethod().toString();
		String chemin = exchange.getRequest().getURI().getPath();

		log.info("Requete recue : {} {}", methode, chemin);

		return chain.filter(exchange).then(Mono.fromRunnable(() -> {
			long duree = System.currentTimeMillis() - debut;
			log.info("Reponse : {} {} -> statut {} ({} ms)", methode, chemin,
					exchange.getResponse().getStatusCode(), duree);
		}));
	}

	@Override
	public int getOrder() {
		return -1;
	}

}