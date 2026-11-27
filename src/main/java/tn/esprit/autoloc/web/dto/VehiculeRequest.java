package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;

/**
 * Données acceptées par l'API pour créer ou modifier un véhicule.
 * L'agence et les équipements s'affectent via leurs endpoints dédiés.
 */
public record VehiculeRequest(
        Long idVehicule,

        @NotBlank(message = "L'immatriculation est obligatoire")
        @Size(min = 5, max = 20, message = "L'immatriculation doit contenir entre 5 et 20 caractères")
        @Pattern(regexp = "^[A-Z0-9 -]+$",
                message = "L'immatriculation ne doit contenir que des lettres majuscules, des chiffres, des espaces ou des tirets")
        String immatriculation,

        @NotBlank(message = "La marque est obligatoire")
        @Size(max = 50, message = "La marque ne doit pas dépasser 50 caractères")
        String marque,

        @NotBlank(message = "Le modèle est obligatoire")
        @Size(max = 50, message = "Le modèle ne doit pas dépasser 50 caractères")
        String modele,

        @NotNull(message = "La catégorie est obligatoire")
        CategorieVehicule categorie,

        @NotNull(message = "Le tarif journalier est obligatoire")
        @Positive(message = "Le tarif journalier doit être strictement positif")
        @DecimalMax(value = "10000.00", message = "Le tarif journalier ne doit pas dépasser 10000")
        @Digits(integer = 8, fraction = 2, message = "Le tarif journalier doit avoir au plus 2 décimales")
        BigDecimal tarifJournalier,

        @NotNull(message = "Le statut est obligatoire")
        StatutVehicule statut) {

    public Vehicule toEntity() {
        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(idVehicule);
        vehicule.setImmatriculation(immatriculation);
        vehicule.setMarque(marque);
        vehicule.setModele(modele);
        vehicule.setCategorie(categorie);
        vehicule.setTarifJournalier(tarifJournalier);
        vehicule.setStatut(statut);
        return vehicule;
    }
}
