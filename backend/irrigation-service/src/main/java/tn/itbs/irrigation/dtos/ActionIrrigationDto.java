package tn.itbs.irrigation.dtos;

import java.time.LocalDateTime;

import tn.itbs.irrigation.ActionIrrigation;
import tn.itbs.irrigation.StatutIrrigation;

public record ActionIrrigationDto(
		Long id,
		Long parcelleId,
		LocalDateTime dateDebut,
		Integer duree,
		Double volumeEau,
		StatutIrrigation statut
) {

	public static ActionIrrigationDto toDto(ActionIrrigation action) {
		return new ActionIrrigationDto(
			action.getId(),
			action.getParcelle() != null ? action.getParcelle().getId() : null,
			action.getDateDebut(),
			action.getDuree(),
			action.getVolumeEau(),
			action.getStatut()
		);
	}

	public ActionIrrigation toEntity() {
		ActionIrrigation action = new ActionIrrigation();
		action.setId(this.id);
		action.setDateDebut(this.dateDebut);
		action.setDuree(this.duree);
		action.setVolumeEau(this.volumeEau);
		action.setStatut(this.statut);
		return action;
	}
}