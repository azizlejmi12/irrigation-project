package tn.itbs.irrigation.dtos;

import java.time.LocalDateTime;

public record MesureDto(
		Long id,
		Long capteurId,
		Double valeur,
		String unite,
		LocalDateTime dateMesure
) {
}