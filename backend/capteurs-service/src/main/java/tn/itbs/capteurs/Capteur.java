package tn.itbs.capteurs;

import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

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

	@JsonIgnore
	@ToString.Exclude
	@EqualsAndHashCode.Exclude
	@OneToMany(mappedBy = "capteur", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<Mesure> mesures;
}