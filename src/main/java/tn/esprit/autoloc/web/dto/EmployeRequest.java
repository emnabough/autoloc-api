package tn.esprit.autoloc.web.dto;

import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.RoleEmploye;

/**
 * Données acceptées par l'API pour créer ou modifier un employé.
 */
public record EmployeRequest(Long idEmploye,
                             String nom,
                             String prenom,
                             RoleEmploye role) {

    public Employe toEntity() {
        Employe employe = new Employe();
        employe.setIdEmploye(idEmploye);
        employe.setNom(nom);
        employe.setPrenom(prenom);
        employe.setRole(role);
        return employe;
    }
}
