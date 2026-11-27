package tn.esprit.autoloc.web.dto;

import tn.esprit.autoloc.domain.Client;

import java.time.LocalDate;

/**
 * Données acceptées par l'API pour créer ou modifier un client.
 */
public record ClientRequest(Long idClient,
                            String nom,
                            String prenom,
                            String email,
                            String telephone,
                            String numPermis,
                            LocalDate dateInscription) {

    public Client toEntity() {
        Client client = new Client();
        client.setIdClient(idClient);
        client.setNom(nom);
        client.setPrenom(prenom);
        client.setEmail(email);
        client.setTelephone(telephone);
        client.setNumPermis(numPermis);
        client.setDateInscription(dateInscription);
        return client;
    }
}
