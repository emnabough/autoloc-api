package tn.esprit.autoloc.web.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import tn.esprit.autoloc.domain.Agence;

import java.util.List;

/**
 * Données acceptées par l'API pour modifier une agence avec ses employés.
 * Seuls ces champs peuvent être fournis par le client (pas de relations JPA arbitraires).
 */
public record AgenceRequest(
        Long idAgence,

        @NotBlank(message = "Le nom de l'agence est obligatoire")
        @Size(max = 100, message = "Le nom de l'agence ne doit pas dépasser 100 caractères")
        String nom,

        @NotBlank(message = "La ville est obligatoire")
        @Size(max = 50, message = "La ville ne doit pas dépasser 50 caractères")
        String ville,

        @NotBlank(message = "L'adresse est obligatoire")
        @Size(max = 255, message = "L'adresse ne doit pas dépasser 255 caractères")
        String adresse,

        @NotBlank(message = "Le téléphone est obligatoire")
        @Pattern(regexp = "^\\d{8}$", message = "Le téléphone doit contenir exactement 8 chiffres")
        String telephone,

        List<@Valid EmployeRequest> employes) {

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
