package tn.esprit.autoloc.web.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

class DtoValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void initValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        factory.close();
    }

    /** Champ invalide -> message de validation. */
    private static Map<String, String> erreurs(Object dto) {
        Set<ConstraintViolation<Object>> violations = validator.validate(dto);
        return violations.stream().collect(Collectors.toMap(
                v -> v.getPropertyPath().toString(),
                ConstraintViolation::getMessage,
                (a, b) -> a + " ; " + b));
    }

    private static VehiculeRequest vehicule(String immatriculation, BigDecimal tarif) {
        return new VehiculeRequest(null, immatriculation, "Peugeot", "208",
                CategorieVehicule.CITADINE, tarif, StatutVehicule.DISPONIBLE);
    }

    @Test
    void vehiculeValide() {
        assertThat(erreurs(vehicule("TU-1732000000000", new BigDecimal("90.00")))).isEmpty();
    }

    @Test
    void immatriculationObligatoire() {
        assertThat(erreurs(vehicule("", new BigDecimal("90"))))
                .containsKey("immatriculation")
                .hasSize(1);
        assertThat(erreurs(vehicule(null, new BigDecimal("90"))))
                .containsEntry("immatriculation", "L'immatriculation est obligatoire");
    }

    @Test
    void immatriculationFormatInvalide() {
        assertThat(erreurs(vehicule("tu-123$", new BigDecimal("90"))))
                .containsEntry("immatriculation",
                        "L'immatriculation ne doit contenir que des lettres majuscules, des chiffres, des espaces ou des tirets");
    }

    @Test
    void vehiculeTousChampsManquants() {
        VehiculeRequest vide = new VehiculeRequest(null, null, null, null, null, null, null);
        assertThat(erreurs(vide)).containsOnlyKeys(
                "immatriculation", "marque", "modele", "categorie", "tarifJournalier", "statut");
    }

    @Test
    void tarifNegatif() {
        assertThat(erreurs(vehicule("TU-123", new BigDecimal("-5"))))
                .containsEntry("tarifJournalier", "Le tarif journalier doit être strictement positif");
    }

    @Test
    void agenceTelephoneInvalide() {
        AgenceDTO agence = AgenceDTO.builder()
                .nom("AutoLoc").ville("Tunis").adresse("Rue 1").telephone("12ab").build();
        assertThat(erreurs(agence))
                .containsOnlyKeys("telephone")
                .containsEntry("telephone", "Le téléphone doit contenir exactement 8 chiffres");
    }

    @Test
    void agenceRequestValideLesEmployes() {
        AgenceRequest agence = new AgenceRequest(null, "AutoLoc", "Tunis", "Rue 1", "71000000",
                List.of(new EmployeRequest(null, "", "Ines", RoleEmploye.AGENT)));
        assertThat(erreurs(agence)).containsOnlyKeys("employes[0].nom");
    }

    @Test
    void clientEmailInvalide() {
        ClientRequest client = new ClientRequest(null, "Ben Salah", "Amine", "pas-un-email",
                "22000000", "P-123456", LocalDate.of(2026, 11, 2));
        assertThat(erreurs(client)).containsOnlyKeys("email");
    }

    @Test
    void contratMontantObligatoire() {
        ContratRequest contrat = new ContratRequest(null, LocalDate.of(2026, 11, 2), null, true);
        assertThat(erreurs(contrat)).containsEntry("montantTotal", "Le montant total est obligatoire");
    }

    @Test
    void equipementLibelleObligatoire() {
        assertThat(erreurs(new EquipementRequest(null, " "))).containsOnlyKeys("libelle");
    }

    @Test
    void maintenanceDateFinAvantDebut() {
        MaintenanceRequest maintenance = new MaintenanceRequest(null,
                LocalDate.of(2026, 11, 5), LocalDate.of(2026, 11, 2), "Vidange");
        assertThat(erreurs(maintenance)).containsOnlyKeys("periodeValide");
    }

    @Test
    void reservationValideEtInvalide() {
        ReservationRequest valide = new ReservationRequest(null,
                LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 15), StatutReservation.EN_ATTENTE);
        ReservationRequest invalide = new ReservationRequest(null,
                LocalDate.of(2026, 11, 15), LocalDate.of(2026, 11, 10), null);

        assertThat(erreurs(valide)).isEmpty();
        assertThat(erreurs(invalide)).containsOnlyKeys("periodeValide", "statut");
    }
}
