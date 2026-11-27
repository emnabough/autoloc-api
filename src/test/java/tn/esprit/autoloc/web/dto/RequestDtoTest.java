package tn.esprit.autoloc.web.dto;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Vérifie que chaque DTO de requête produit l'entité attendue.
 */
class RequestDtoTest {

    private static final RoleEmploye ROLE = RoleEmploye.values()[0];

    @Test
    void agenceRequestCopieLesChampsEtLesEmployes() {
        AgenceRequest request = new AgenceRequest(null, "AutoLoc Lac", "Tunis", "Berges du Lac", "71111111",
                List.of(new EmployeRequest(null, "Mansour", "Karim", ROLE)));

        Agence agence = request.toEntity();

        assertThat(agence.getIdAgence()).isNull();
        assertThat(agence.getNom()).isEqualTo("AutoLoc Lac");
        assertThat(agence.getTelephone()).isEqualTo("71111111");
        assertThat(agence.getEmployes()).extracting(Employe::getNom).containsExactly("Mansour");
    }

    @Test
    void leJsonEnvoyeParPostmanEstLuDansLeDto() {
        String json = """
                {
                  "nom": "AutoLoc Lac MODIFIEE",
                  "ville": "Tunis",
                  "adresse": "Les Berges du Lac",
                  "telephone": "71111111",
                  "employes": [
                    { "nom": "Mansour", "prenom": "Karim", "role": "%s" },
                    { "idEmploye": 999999, "nom": "Invalide", "prenom": "Employe", "role": "%s" }
                  ]
                }
                """.formatted(ROLE.name(), ROLE.name());

        AgenceRequest request = JsonMapper.builder().build().readValue(json, AgenceRequest.class);

        assertThat(request.idAgence()).isNull();
        assertThat(request.telephone()).isEqualTo("71111111");
        assertThat(request.employes()).hasSize(2);
        assertThat(request.employes().get(1).idEmploye()).isEqualTo(999999L);
    }

    @Test
    void agenceRequestSansEmployesDonneUneListeVide() {
        Agence agence = new AgenceRequest(1L, "A", "B", "C", "7", null).toEntity();

        assertThat(agence.getIdAgence()).isEqualTo(1L);
        assertThat(agence.getEmployes()).isEmpty();
    }

    @Test
    void clientRequestCopieLesChamps() {
        Client client = new ClientRequest(2L, "Ben Ali", "Sami", "s@mail.tn", "22000000", "P-1",
                LocalDate.of(2026, 1, 1)).toEntity();

        assertThat(client.getIdClient()).isEqualTo(2L);
        assertThat(client.getEmail()).isEqualTo("s@mail.tn");
        assertThat(client.getDateInscription()).isEqualTo(LocalDate.of(2026, 1, 1));
    }

    @Test
    void contratRequestCopieLesChamps() {
        Contrat contrat = new ContratRequest(null, LocalDate.of(2026, 2, 1), new BigDecimal("300"), true).toEntity();

        assertThat(contrat.getMontantTotal()).isEqualByComparingTo("300");
        assertThat(contrat.isValide()).isTrue();
    }

    @Test
    void equipementEtEmployeRequestCopientLesChamps() {
        Equipement equipement = new EquipementRequest(3L, "GPS").toEntity();
        Employe employe = new EmployeRequest(4L, "Gharbi", "Sana", ROLE).toEntity();

        assertThat(equipement.getIdEquipement()).isEqualTo(3L);
        assertThat(equipement.getLibelle()).isEqualTo("GPS");
        assertThat(employe.getIdEmploye()).isEqualTo(4L);
        assertThat(employe.getRole()).isEqualTo(ROLE);
    }

    @Test
    void maintenanceEtReservationRequestCopientLesDates() {
        Maintenance maintenance = new MaintenanceRequest(null, LocalDate.of(2026, 5, 1),
                LocalDate.of(2026, 5, 2), "Vidange").toEntity();
        StatutReservation statut = StatutReservation.values()[0];
        Reservation reservation = new ReservationRequest(null, LocalDate.of(2026, 7, 1),
                LocalDate.of(2026, 7, 3), statut).toEntity();

        assertThat(maintenance.getDescription()).isEqualTo("Vidange");
        assertThat(maintenance.getDateFin()).isEqualTo(LocalDate.of(2026, 5, 2));
        assertThat(reservation.getStatut()).isEqualTo(statut);
        assertThat(reservation.getDateDebut()).isEqualTo(LocalDate.of(2026, 7, 1));
    }

    @Test
    void vehiculeRequestCopieLesChampsSansRelations() {
        Vehicule vehicule = new VehiculeRequest(null, "123 TU 4567", "Kia", "Picanto",
                CategorieVehicule.values()[0], new BigDecimal("80"), StatutVehicule.values()[0]).toEntity();

        assertThat(vehicule.getMarque()).isEqualTo("Kia");
        assertThat(vehicule.getTarifJournalier()).isEqualByComparingTo("80");
        assertThat(vehicule.getAgence()).isNull();
    }
}
