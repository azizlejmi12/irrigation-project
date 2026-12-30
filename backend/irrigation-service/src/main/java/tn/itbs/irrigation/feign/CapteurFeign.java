package tn.itbs.irrigation.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import tn.itbs.irrigation.dtos.MesureDto;

@FeignClient(name = "capteurs-service", fallbackFactory = CapteurFeignFallbackFactory.class)
public interface CapteurFeign {

	@GetMapping("/api/mesures/capteur/{capteurId}/derniere")
	MesureDto derniereMesure(@PathVariable Long capteurId);

}