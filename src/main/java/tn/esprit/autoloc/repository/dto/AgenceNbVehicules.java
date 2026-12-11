package tn.esprit.autoloc.repository.dto;

/**
 * Résultat de la requête JPQL qui compte les véhicules de chaque agence.
 */
public record AgenceNbVehicules(Long idAgence, String nom, Long nbVehicules) {
}
