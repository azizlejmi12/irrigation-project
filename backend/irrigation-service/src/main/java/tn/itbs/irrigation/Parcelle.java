package tn.itbs.irrigation;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import java.time.LocalDateTime;


@Data
@Entity
public class Parcelle {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String nom;

	private Double superficie;

	private Double seuilHumiditeMin;

	private Double seuilHumiditeMax;

	// Reference logique vers le capteur (autre base de donnees, pas de cle etrangere)
	private Long capteurId;
		// Derniere humidite recue par RabbitMQ (utile pour la resilience)
	private Double derniereHumidite;

	private LocalDateTime dateDerniereMesure;

	@JsonIgnore
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	@OneToMany(mappedBy = "parcelle", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<ActionIrrigation> actions;
}