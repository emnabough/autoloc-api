package tn.esprit.autoloc.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IGenericService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Vérifie les cinq opérations CRUD exposées par chaque contrôleur.
 */
class CrudControllersTest extends ControllerTestBase {

    private <T> void verifierCrud(String url, IGenericService<T, Long> service, Class<T> type, T entite,
                                  String champId, String json) throws Exception {
        when(service.findAll()).thenReturn(List.of(entite));
        when(service.findById(1L)).thenReturn(entite);
        when(service.create(any(type))).thenReturn(entite);
        when(service.update(eq(1L), any(type))).thenReturn(entite);

        mockMvc.perform(get(url)).andExpect(status().isOk()).andExpect(jsonPath("$[0]." + champId).value(1));
        mockMvc.perform(get(url + "/1")).andExpect(status().isOk()).andExpect(jsonPath("$." + champId).value(1));
        mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated()).andExpect(jsonPath("$." + champId).value(1));
        mockMvc.perform(put(url + "/1").contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk()).andExpect(jsonPath("$." + champId).value(1));
        mockMvc.perform(delete(url + "/1")).andExpect(status().isNoContent());

        verify(service).deleteById(1L);
    }

    @Test
    void crudClients() throws Exception {
        Client client = new Client();
        client.setIdClient(1L);
        verifierCrud("/clients", clientService, Client.class, client, "idClient", """
                {"nom": "Ben Ali", "prenom": "Sami", "email": "sami@example.com", "telephone": "20123456",
                 "numPermis": "P123", "dateInscription": "2026-01-10"}""");
    }

    @Test
    void crudContrats() throws Exception {
        Contrat contrat = new Contrat();
        contrat.setIdContrat(1L);
        verifierCrud("/contrats", contratService, Contrat.class, contrat, "idContrat", """
                {"dateSignature": "2026-01-10", "montantTotal": 480.0, "valide": true}""");
    }

    @Test
    void crudEmployes() throws Exception {
        Employe employe = new Employe();
        employe.setIdEmploye(1L);
        verifierCrud("/employes", employeService, Employe.class, employe, "idEmploye", """
                {"nom": "Trabelsi", "prenom": "Ines", "role": "AGENT"}""");
    }

    @Test
    void crudEquipements() throws Exception {
        Equipement equipement = new Equipement();
        equipement.setIdEquipement(1L);
        verifierCrud("/equipements", equipementService, Equipement.class, equipement, "idEquipement", """
                {"libelle": "GPS"}""");
    }

    @Test
    void crudMaintenances() throws Exception {
        Maintenance maintenance = new Maintenance();
        maintenance.setIdMaintenance(1L);
        verifierCrud("/maintenances", maintenanceService, Maintenance.class, maintenance, "idMaintenance", """
                {"dateDebut": "2026-01-10", "dateFin": "2026-01-12", "description": "Vidange"}""");
    }

    @Test
    void crudReservations() throws Exception {
        Reservation reservation = new Reservation();
        reservation.setIdReservation(1L);
        verifierCrud("/reservations", reservationService, Reservation.class, reservation, "idReservation", """
                {"dateDebut": "2026-01-10", "dateFin": "2026-01-12", "statut": "CONFIRMEE"}""");
    }

    @Test
    void crudVehicules() throws Exception {
        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(1L);
        verifierCrud("/vehicules", vehiculeService, Vehicule.class, vehicule, "idVehicule", """
                {"immatriculation": "123 TU 4567", "marque": "Kia", "modele": "Picanto", "categorie": "CITADINE",
                 "tarifJournalier": 80.0, "statut": "DISPONIBLE"}""");
    }

    @Test
    void consultationPaiements() throws Exception {
        Paiement paiement = new Paiement();
        paiement.setIdPaiement(1L);
        when(paiementService.findAll()).thenReturn(List.of(paiement));
        when(paiementService.findById(1L)).thenReturn(paiement);

        mockMvc.perform(get("/paiements")).andExpect(status().isOk()).andExpect(jsonPath("$[0].idPaiement").value(1));
        mockMvc.perform(get("/paiements/1")).andExpect(status().isOk()).andExpect(jsonPath("$.idPaiement").value(1));
    }
}
