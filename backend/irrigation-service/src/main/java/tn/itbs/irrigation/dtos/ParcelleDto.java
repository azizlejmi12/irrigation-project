package tn.itbs.irrigation.dtos;

import tn.itbs.irrigation.Parcelle;

public record ParcelleDto(
		Long id,
		String nom,
		Double superficie,
		Double seuilHumiditeMin,
		Double seuilHumiditeMax,
		Long capteurId
) {

	public static ParcelleDto toDto(Parcelle parcelle) {
		return new ParcelleDto(
			parcelle.getId(),
			parcelle.getNom(),
			parcelle.getSuperficie(),
			parcelle.getSeuilHumiditeMin(),
			parcelle.getSeuilHumiditeMax(),
			parcelle.getCapteurId()
		);
	}

	public Parcelle toEntity() {
		Parcelle parcelle = new Parcelle();
		parcelle.setId(this.id);
		parcelle.setNom(this.nom);
		parcelle.setSuperficie(this.superficie);
		parcelle.setSeuilHumiditeMin(this.seuilHumiditeMin);
		parcelle.setSeuilHumiditeMax(this.seuilHumiditeMax);
		parcelle.setCapteurId(this.capteurId);
		return parcelle;
	}
}