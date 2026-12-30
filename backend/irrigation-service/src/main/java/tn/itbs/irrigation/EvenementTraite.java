package tn.itbs.irrigation;

import java.time.LocalDateTime;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@NoArgsConstructor
@AllArgsConstructor
public class EvenementTraite {

	@Id
	private String eventId;

	private LocalDateTime dateTraitement;
}