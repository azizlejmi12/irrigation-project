package tn.itbs.capteurs;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class Mesure {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "capteur_id", nullable = false)
	private Capteur capteur;

	@Column(nullable = false)
	private Double valeur;

	private String unite;

	private LocalDateTime dateMesure;
}