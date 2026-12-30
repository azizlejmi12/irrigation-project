package tn.itbs.capteurs.config;   // dans irrigation-service : tn.itbs.irrigation.config

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

	public static final String EXCHANGE = "capteurs.exchange";
	public static final String QUEUE = "irrigation.mesures.queue";
	public static final String ROUTING_KEY = "mesure.enregistree";

	// Dead-letter : messages que le consommateur n'a pas pu traiter
	public static final String DLX = "capteurs.dlx";
	public static final String DLQ = "irrigation.mesures.dlq";
	public static final String DLQ_ROUTING_KEY = "mesure.echec";

	@Bean
	public TopicExchange exchange() {
		return new TopicExchange(EXCHANGE);
	}

	@Bean
	public Queue queue() {
		return QueueBuilder.durable(QUEUE)
			.deadLetterExchange(DLX)
			.deadLetterRoutingKey(DLQ_ROUTING_KEY)
			.build();
	}

	@Bean
	public Binding binding() {
		return BindingBuilder.bind(queue()).to(exchange()).with(ROUTING_KEY);
	}

	@Bean
	public DirectExchange deadLetterExchange() {
		return new DirectExchange(DLX);
	}

	@Bean
	public Queue deadLetterQueue() {
		return new Queue(DLQ);
	}

	@Bean
	public Binding deadLetterBinding() {
		return BindingBuilder.bind(deadLetterQueue()).to(deadLetterExchange()).with(DLQ_ROUTING_KEY);
	}

	@Bean
	public MessageConverter messageConverter() {
		return new JacksonJsonMessageConverter();
	}
}