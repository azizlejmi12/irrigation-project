package tn.itbs.irrigation.dtos;

import java.time.LocalDateTime;

public record DerniereMesureDto(
		Long parcelleId,
		Long capteurId,
		Double valeur,
		String unite,
		LocalDateTime dateMesure,
		String source
) {
}