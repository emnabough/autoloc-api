package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.calcul.OffreLongueDuree;
import tn.esprit.autoloc.calcul.OffreStandard;
import tn.esprit.autoloc.calcul.OffreWeekend;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VehiculeServiceImplTest {

    @Mock
    private IVehiculeRepository vehiculeRepository;

    @Mock
    private IAgenceRepository agenceRepository;

    @Mock
    private IEquipementRepository equipementRepository;

    private VehiculeServiceImpl vehiculeService;

    @BeforeEach
    void setUp() {
        // vraies stratégies, enregistrées sous le même nom que les beans Spring
        Map<String, tn.esprit.autoloc.calcul.IOffreStrategy> offres = Map.of(
                "standard", new OffreStandard(),
                "weekend", new OffreWeekend(),
                "longueDuree", new OffreLongueDuree());
        vehiculeService = new VehiculeServiceImpl(vehiculeRepository, offres, agenceRepository, equipementRepository);
    }

    private Vehicule vehicule(Long id, String tarif) {
        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(id);
        vehicule.setImmatriculation("123 TU 4567");
        vehicule.setMarque("Kia");
        vehicule.setModele("Picanto");
        vehicule.setTarifJournalier(new BigDecimal(tarif));
        vehicule.setEquipements(new HashSet<>());
        return vehicule;
    }

    @Test
    void calculTarifStandardMultiplieTarifParJours() {
        assertThat(vehiculeService.calculTarif(vehicule(1L, "100"), 3, VehiculeOffre.STANDARD))
                .isEqualTo(300.0);
    }

    @Test
    void calculTarifUtiliseLaStrategieCorrespondantAChaqueOffre() {
        Vehicule vehicule = vehicule(1L, "100");

        for (VehiculeOffre offre : VehiculeOffre.values()) {
            double attendu = switch (offre) {
                case STANDARD -> new OffreStandard().calculer(100, 10);
                case WEEKEND -> new OffreWeekend().calculer(100, 10);
                case LONGUE_DUREE -> new OffreLongueDuree().calculer(100, 10);
            };
            assertThat(vehiculeService.calculTarif(vehicule, 10, offre)).as(offre.name()).isEqualTo(attendu);
        }
    }

    @Test
    void updateCopieLesChampsDuVehicule() {
        Vehicule existant = vehicule(1L, "80");
        Vehicule modifications = vehicule(null, "95");
        modifications.setMarque("Hyundai");
        modifications.setModele("i10");
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(existant));
        when(vehiculeRepository.save(existant)).thenReturn(existant);

        Vehicule resultat = vehiculeService.update(1L, modifications);

        assertThat(resultat.getMarque()).isEqualTo("Hyundai");
        assertThat(resultat.getModele()).isEqualTo("i10");
        assertThat(resultat.getTarifJournalier()).isEqualByComparingTo("95");
    }

    @Test
    void deleteByIdRetireLeVehiculeDeSonAgenceAvantSuppression() {
        Vehicule vehicule = vehicule(1L, "80");
        Agence agence = new Agence();
        agence.setVehicules(new HashSet<>());
        agence.getVehicules().add(vehicule);
        vehicule.setAgence(agence);
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));

        vehiculeService.deleteById(1L);

        assertThat(agence.getVehicules()).doesNotContain(vehicule);
        verify(vehiculeRepository).delete(vehicule);
    }

    @Test
    void deleteByIdSansAgenceSupprimeDirectement() {
        Vehicule vehicule = vehicule(1L, "80");
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));

        vehiculeService.deleteById(1L);

        verify(vehiculeRepository).delete(vehicule);
    }

    @Test
    void affecterAgenceRattacheLeVehicule() {
        Vehicule vehicule = vehicule(1L, "80");
        Agence agence = new Agence();
        agence.setIdAgence(2L);
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(agence));

        vehiculeService.affecterAgence(1L, 2L);

        assertThat(vehicule.getAgence()).isSameAs(agence);
    }

    @Test
    void affecterAgenceLeveResourceNotFoundQuandAgenceAbsente() {
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule(1L, "80")));
        when(agenceRepository.findById(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> vehiculeService.affecterAgence(1L, 2L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Agence introuvable avec l'identifiant '2'");
    }

    @Test
    void desaffecterAgenceRetireLAgence() {
        Vehicule vehicule = vehicule(1L, "80");
        vehicule.setAgence(new Agence());
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));

        vehiculeService.desaffecterAgence(1L);

        assertThat(vehicule.getAgence()).isNull();
    }

    @Test
    void affecterEquipementAjouteLEquipement() {
        Vehicule vehicule = vehicule(1L, "80");
        Equipement gps = new Equipement();
        gps.setIdEquipement(5L);
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule));
        when(equipementRepository.findById(5L)).thenReturn(Optional.of(gps));

        vehiculeService.affecterEquipement(1L, 5L);

        assertThat(vehicule.getEquipements()).containsExactly(gps);
    }

    @Test
    void affecterEquipementLeveResourceNotFoundQuandEquipementAbsent() {
        when(vehiculeRepository.findById(1L)).thenReturn(Optional.of(vehicule(1L, "80")));
        when(equipementRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> vehiculeService.affecterEquipement(1L, 5L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Equipement introuvable avec l'identifiant '5'");
    }

    @Test
    void findByTarifMinRetourneLesVehiculesTriesParTarifDecroissant() {
        Vehicule cher = vehicule(1L, "250");
        Vehicule moyen = vehicule(2L, "120");
        Vehicule limite = vehicule(3L, "100");
        BigDecimal tarifMin = new BigDecimal("100");
        when(vehiculeRepository.findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(tarifMin))
                .thenReturn(List.of(cher, moyen, limite));

        assertThat(vehiculeService.findByTarifMin(tarifMin)).containsExactly(cher, moyen, limite);
    }

    @Test
    void findByImmatriculationRetourneLeVehiculeTrouve() {
        Vehicule vehicule = vehicule(1L, "80");
        when(vehiculeRepository.chercherParImmatriculation("123 TU 4567")).thenReturn(Optional.of(vehicule));

        assertThat(vehiculeService.findByImmatriculation("123 TU 4567")).isSameAs(vehicule);
    }

    @Test
    void findByImmatriculationLeveResourceNotFoundSiIntrouvable() {
        when(vehiculeRepository.chercherParImmatriculation("000 TU 0000")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> vehiculeService.findByImmatriculation("000 TU 0000"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Vehicule introuvable avec immatriculation '000 TU 0000'");
    }

    @Test
    void findByEffectifAgenceMinRetourneLesVehicules() {
        Vehicule vehicule = vehicule(1L, "80");
        when(vehiculeRepository.chercherParEffectifAgenceMin(2)).thenReturn(List.of(vehicule));

        assertThat(vehiculeService.findByEffectifAgenceMin(2)).containsExactly(vehicule);
    }

    @Test
    void findMarquesRetourneLaListeDesMarques() {
        when(vehiculeRepository.listerMarques()).thenReturn(List.of("Hyundai", "Kia"));

        assertThat(vehiculeService.findMarques()).containsExactly("Hyundai", "Kia");
    }

    @Test
    void findByTarifSuperieurMoyenneRetourneLesVehiculesDansLOrdre() {
        Vehicule cher = vehicule(1L, "250");
        Vehicule moyen = vehicule(2L, "120");
        when(vehiculeRepository.chercherTarifSuperieurMoyenne()).thenReturn(List.of(cher, moyen));

        assertThat(vehiculeService.findByTarifSuperieurMoyenne()).containsExactly(cher, moyen);
    }

    @Test
    void createParDefautUtiliseLaDateEnCoursDansLImmatriculation() {
        when(vehiculeRepository.save(any(Vehicule.class))).thenAnswer(invocation -> invocation.getArgument(0));
        String aujourdhui = LocalDate.now(ZoneId.of("Africa/Tunis")).format(DateTimeFormatter.BASIC_ISO_DATE);

        Vehicule resultat = vehiculeService.createParDefaut();

        assertThat(resultat.getImmatriculation()).startsWith("TU-" + aujourdhui).hasSizeLessThanOrEqualTo(20);
        assertThat(resultat.getMarque()).isNotBlank();
        assertThat(resultat.getModele()).isNotBlank();
        assertThat(resultat.getCategorie()).isEqualTo(CategorieVehicule.CITADINE);
        assertThat(resultat.getTarifJournalier()).isPositive();
        assertThat(resultat.getStatut()).isEqualTo(StatutVehicule.DISPONIBLE);
    }
}
