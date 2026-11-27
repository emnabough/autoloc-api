package tn.esprit.autoloc.web.dto;

import tn.esprit.autoloc.domain.Equipement;

/**
 * Données acceptées par l'API pour créer ou modifier un équipement.
 */
public record EquipementRequest(Long idEquipement,
                                String libelle) {

    public Equipement toEntity() {
        Equipement equipement = new Equipement();
        equipement.setIdEquipement(idEquipement);
        equipement.setLibelle(libelle);
        return equipement;
    }
}
