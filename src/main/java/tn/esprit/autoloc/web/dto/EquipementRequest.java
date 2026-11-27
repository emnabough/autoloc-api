package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import tn.esprit.autoloc.domain.Equipement;

/**
 * Données acceptées par l'API pour créer ou modifier un équipement.
 */
public record EquipementRequest(
        Long idEquipement,

        @NotBlank(message = "Le libellé est obligatoire")
        @Size(min = 2, max = 50, message = "Le libellé doit contenir entre 2 et 50 caractères")
        String libelle) {

    public Equipement toEntity() {
        Equipement equipement = new Equipement();
        equipement.setIdEquipement(idEquipement);
        equipement.setLibelle(libelle);
        return equipement;
    }
}
