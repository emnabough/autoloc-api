package tn.esprit.autoloc.repository.dto;

/**
 * Résultat de la requête JPQL qui compte les véhicules et les employés de chaque agence.
 * {@code effectif} est la valeur enregistrée dans l'agence, {@code nbEmployes} le nombre réel d'employés.
 */
public record AgenceNbVehicules(Long idAgence, String nom, Long nbVehicules, int effectif, Long nbEmployes) {
}
