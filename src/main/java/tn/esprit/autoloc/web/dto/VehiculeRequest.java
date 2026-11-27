package tn.esprit.autoloc.web.dto;

import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;

/**
 * Données acceptées par l'API pour créer ou modifier un véhicule.
 * L'agence et les équipements s'affectent via leurs endpoints dédiés.
 */
public record VehiculeRequest(Long idVehicule,
                              String immatriculation,
                              String marque,
                              String modele,
                              CategorieVehicule categorie,
                              BigDecimal tarifJournalier,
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
