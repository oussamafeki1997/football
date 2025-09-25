package org.example.football;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée Spring Boot.
 * Architecture générale (couches) :
 *  - controller : expose l'API REST (pas de logique métier)
 *  - service    : logique métier + validation spécifique métier
 *  - repository : accès aux données (JPA)
 *  - entity     : modèle de persistance (mapping BD)
 *  - dto        : objets d'échange API (entrée/sortie), immutables
 *  - mapper     : conversion entity -> dto
 *  - exception  : exceptions fonctionnelles + handler global
 *
 * Tests :
 *  - Tests unitaires de service (TeamServiceTest)
 *  - Tests d'intégration REST (TeamControllerIT)
 */
@SpringBootApplication
public class FootballApplication {

	public static void main(String[] args) {
		SpringApplication.run(FootballApplication.class, args);
	}

}
