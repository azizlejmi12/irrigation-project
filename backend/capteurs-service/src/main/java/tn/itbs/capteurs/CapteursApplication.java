package tn.itbs.capteurs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@SpringBootApplication
public class CapteursApplication {

	public static void main(String[] args) {
		SpringApplication.run(CapteursApplication.class, args);
	}

}