package tn.itbs.capteurs.dtos;

import java.time.LocalDate;

import tn.itbs.capteurs.Capteur;
import tn.itbs.capteurs.EtatCapteur;

public record CapteurDto(
		Long id,
		String type,
		String localisation,
		EtatCapteur etat,
		LocalDate dateInstallation
) {

	public static CapteurDto toDto(Capteur capteur) {
		return new CapteurDto(
			capteur.getId(),
			capteur.getType(),
			capteur.getLocalisation(),
			capteur.getEtat(),
			capteur.getDateInstallation()
		);
	}

	public Capteur toEntity() {
		Capteur capteur = new Capteur();
		capteur.setId(this.id);
		capteur.setType(this.type);
		capteur.setLocalisation(this.localisation);
		capteur.setEtat(this.etat);
		capteur.setDateInstallation(this.dateInstallation);
		return capteur;
	}
}