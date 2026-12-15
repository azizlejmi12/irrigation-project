package tn.itbs.irrigation;

import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class ActionIrrigation {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "parcelle_id", nullable = false)
	private Parcelle parcelle;

	private LocalDateTime dateDebut;

	// en minutes
	private Integer duree;

	// en litres
	private Double volumeEau;

	@Enumerated(EnumType.STRING)
	private StatutIrrigation statut;
}