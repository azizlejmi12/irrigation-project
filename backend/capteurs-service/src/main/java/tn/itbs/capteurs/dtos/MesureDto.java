package tn.itbs.capteurs.dtos;

import java.time.LocalDateTime;

import tn.itbs.capteurs.Mesure;

public record MesureDto(
		Long id,
		Long capteurId,
		Double valeur,
		String unite,
		LocalDateTime dateMesure
) {

	public static MesureDto toDto(Mesure mesure) {
		return new MesureDto(
			mesure.getId(),
			mesure.getCapteur() != null ? mesure.getCapteur().getId() : null,
			mesure.getValeur(),
			mesure.getUnite(),
			mesure.getDateMesure()
		);
	}

	public Mesure toEntity() {
		Mesure mesure = new Mesure();
		mesure.setId(this.id);
		mesure.setValeur(this.valeur);
		mesure.setUnite(this.unite);
		mesure.setDateMesure(this.dateMesure);
		return mesure;
	}
}