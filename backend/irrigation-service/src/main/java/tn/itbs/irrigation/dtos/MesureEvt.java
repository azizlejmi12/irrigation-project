package tn.itbs.irrigation.dtos;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MesureEvt {

	private String eventId;
	private int version;
	private Long mesureId;
	private Long capteurId;
	private Double valeur;
	private String unite;
	private LocalDateTime dateMesure;
}