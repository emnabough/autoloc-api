package tn.esprit.autoloc.web.dto;

import tn.esprit.autoloc.domain.Agence;

import java.util.List;

/**
 * Données acceptées par l'API pour créer ou modifier une agence.
 * Seuls ces champs peuvent être fournis par le client (pas de relations JPA arbitraires).
 */
public record AgenceRequest(Long idAgence,
                            String nom,
                            String ville,
                            String adresse,
                            String telephone,
                            List<EmployeRequest> employes) {

    public Agence toEntity() {
        Agence agence = new Agence();
        agence.setIdAgence(idAgence);
        agence.setNom(nom);
        agence.setVille(ville);
        agence.setAdresse(adresse);
        agence.setTelephone(telephone);
        if (employes != null) {
            employes.forEach(employe -> agence.getEmployes().add(employe.toEntity()));
        }
        return agence;
    }
}
