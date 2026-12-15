package tn.itbs.capteurs;

import java.time.LocalDate;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
public class Capteur {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String type;

	private String localisation;

	@Enumerated(EnumType.STRING)
	private EtatCapteur etat;

	private LocalDate dateInstallation;
}