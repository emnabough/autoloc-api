package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.RoleEmploye;

/**
 * Données acceptées par l'API pour créer ou modifier un employé.
 */
public record EmployeRequest(
        Long idEmploye,

        @NotBlank(message = "Le nom est obligatoire")
        @Size(max = 50, message = "Le nom ne doit pas dépasser 50 caractères")
        String nom,

        @NotBlank(message = "Le prénom est obligatoire")
        @Size(max = 50, message = "Le prénom ne doit pas dépasser 50 caractères")
        String prenom,

        @NotNull(message = "Le rôle est obligatoire")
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
