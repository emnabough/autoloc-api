package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.io.AgenceLoggerReporter;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.dto.AgenceNbVehicules;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AgenceServiceImplTest {

    @Mock
    private IAgenceRepository agenceRepository;

    @Mock
    private IVehiculeService vehiculeService;

    @Mock
    private IEmployeService employeService;

    @InjectMocks
    private AgenceServiceImpl agenceService;

    private Agence agence(Long id, String telephone) {
        Agence agence = new Agence();
        agence.setIdAgence(id);
        agence.setNom("Agence Ariana");
        agence.setVille("Tunis");
        agence.setAdresse("1 Rue Hedi");
        agence.setTelephone(telephone);
        return agence;
    }

    @Test
    void checkExigeUnTelephone() {
        assertThat(agenceService.check(agence(null, "71585874"), true)).isTrue();
        assertThat(agenceService.check(agence(null, ""), true)).isFalse();
        assertThat(agenceService.check(agence(null, null), true)).isFalse();
        assertThat(agenceService.check(agence(1L, "71585874"), true)).isFalse();
        assertThat(agenceService.check(agence(1L, "71585874"), false)).isTrue();
    }

    @Test
    void createSauvegardeUneAgenceValide() {
        Agence nouvelle = agence(null, "71585874");
        when(agenceRepository.save(nouvelle)).thenReturn(nouvelle);

        assertThat(agenceService.create(nouvelle)).isSameAs(nouvelle);
    }

    @Test
    void createLeveExceptionSansTelephone() {
        Agence sansTelephone = agence(null, null);

        assertThatThrownBy(() -> agenceService.create(sansTelephone))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Les données de Agence sont invalides");
        verify(agenceRepository, never()).save(any());
    }

    @Test
    void updateCopieLesChampsDeLAgence() {
        Agence existante = agence(1L, "71000000");
        Agence modifications = agence(null, "71999999");
        modifications.setNom("Agence Lac");
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(existante));
        when(agenceRepository.save(existante)).thenReturn(existante);

        Agence resultat = agenceService.update(1L, modifications);

        assertThat(resultat.getNom()).isEqualTo("Agence Lac");
        assertThat(resultat.getTelephone()).isEqualTo("71999999");
    }

    @Test
    void deleteByIdDesaffecteVehiculesEtEmployesPuisSupprime() {
        Agence existante = agence(1L, "71585874");
        Vehicule vehicule = new Vehicule();
        vehicule.setAgence(existante);
        Employe employe = new Employe();
        employe.setAgence(existante);
        existante.setVehicules(new HashSet<>(Set.of(vehicule)));
        existante.setEmployes(new HashSet<>(Set.of(employe)));
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(existante));

        agenceService.deleteById(1L);

        assertThat(vehicule.getAgence()).isNull();
        assertThat(employe.getAgence()).isNull();
        verify(agenceRepository).delete(existante);
    }

    @Test
    void hasVehiculesRetourneVraiSeulementSiListeNonVide() {
        Agence avec = agence(1L, "71585874");
        avec.setVehicules(Set.of(new Vehicule()));
        Agence vide = agence(2L, "71585874");
        vide.setVehicules(Set.of());
        Agence sansListe = agence(3L, "71585874");
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(avec));
        when(agenceRepository.findById(2L)).thenReturn(Optional.of(vide));
        when(agenceRepository.findById(3L)).thenReturn(Optional.of(sansListe));

        assertThat(agenceService.hasVehicules(1L)).isTrue();
        assertThat(agenceService.hasVehicules(2L)).isFalse();
        assertThat(agenceService.hasVehicules(3L)).isFalse();
    }

    @Test
    void updateAvecEmployesRattacheEtCreeLesEmployes() {
        Agence existante = agence(1L, "71585874");
        Agence modifications = agence(null, "71585874");
        Employe e1 = new Employe();
        Employe e2 = new Employe();
        modifications.setEmployes(new HashSet<>(List.of(e1, e2)));
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(existante));
        when(agenceRepository.save(existante)).thenReturn(existante);

        Agence resultat = agenceService.updateAvecEmployes(1L, modifications);

        assertThat(resultat.getEmployes()).containsExactlyInAnyOrder(e1, e2);
        assertThat(resultat.getEffectif()).isEqualTo(2);
        assertThat(e1.getAgence()).isSameAs(existante);
        verify(employeService).create(e1);
        verify(employeService).create(e2);
    }

    @Test
    void findByNomRetourneLAgenceTrouvee() {
        Agence existante = agence(1L, "71585874");
        when(agenceRepository.findByNom("Agence Ariana")).thenReturn(List.of(existante));

        assertThat(agenceService.findByNom("Agence Ariana")).isSameAs(existante);
    }

    @Test
    void findByNomLeveResourceNotFoundSiIntrouvable() {
        when(agenceRepository.findByNom("Inconnue")).thenReturn(List.of());

        assertThatThrownBy(() -> agenceService.findByNom("Inconnue"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Agence introuvable avec Nom 'Inconnue'");
    }

    @Test
    void findByNomLeveMultipleChoicesSiResultatNonUnique() {
        when(agenceRepository.findByNom("Agence Ariana"))
                .thenReturn(List.of(agence(1L, "71585874"), agence(2L, "71111111")));

        assertThatThrownBy(() -> agenceService.findByNom("Agence Ariana"))
                .isInstanceOf(MultipleChoicesException.class)
                .hasMessage("Agence trouvé plusieurs fois avec Nom 'Agence Ariana'");
    }

    @Test
    void findByAdresseRetourneLesAgencesDontLAdresseContientLaPartie() {
        Agence a1 = agence(1L, "71585874");
        Agence a2 = agence(2L, "71111111");
        when(agenceRepository.findByAdresseContaining("Rue")).thenReturn(List.of(a1, a2));

        assertThat(agenceService.findByAdresse("Rue")).containsExactly(a1, a2);
    }

    @Test
    void findByAdresseRetourneListeVideSiAucuneAgence() {
        when(agenceRepository.findByAdresseContaining("Inconnue")).thenReturn(List.of());

        assertThat(agenceService.findByAdresse("Inconnue")).isEmpty();
    }

    @Test
    void simulerAdditionneLesTarifsDesVehicules() {
        Agence agence = agence(1L, "71585874");
        Vehicule v1 = new Vehicule();
        Vehicule v2 = new Vehicule();
        agence.setVehicules(new HashSet<>(List.of(v1, v2)));
        when(vehiculeService.calculTarif(v1, 3, VehiculeOffre.STANDARD)).thenReturn(300.0);
        when(vehiculeService.calculTarif(v2, 3, VehiculeOffre.STANDARD)).thenReturn(150.0);

        String rapport = agenceService.simuler(agence, 3, VehiculeOffre.STANDARD);

        // rapport HYBRID : l'en-tête part dans les logs, seul le total est retourné
        assertThat(rapport).isEqualTo("Total : 450.0");
    }

    private List<String> logsDeCheckEffectif(AgenceNbVehicules... agences) {
        when(agenceRepository.compterVehiculesParAgence()).thenReturn(List.of(agences));
        List<String> messages = new ArrayList<>();
        Handler handler = new Handler() {
            @Override
            public void publish(LogRecord logRecord) {
                messages.add(logRecord.getMessage());
            }

            @Override
            public void flush() {
                // rien à vider : les messages sont gardés en mémoire
            }

            @Override
            public void close() {
                // aucune ressource à fermer
            }
        };
        Logger logger = Logger.getLogger(AgenceLoggerReporter.class.getName());
        logger.addHandler(handler);
        try {
            agenceService.checkEffectif();
        } finally {
            logger.removeHandler(handler);
        }
        return messages;
    }

    @Test
    void checkEffectifAfficheChaqueAgenceEtSignaleLesIncoherences() {
        List<String> messages = logsDeCheckEffectif(
                new AgenceNbVehicules(1L, "AutoLoc Lac", 2L, 3, 3L),
                new AgenceNbVehicules(2L, "AutoLoc Sousse", 0L, 5, 1L));

        assertThat(messages).containsExactly(
                "la vérification de l'effectif est en cours...",
                "Id : 1, Nom : AutoLoc Lac, Effectif : 3, Nombre d'employés : 3",
                "Id : 2, Nom : AutoLoc Sousse, Effectif : 5, Nombre d'employés : 1 => INCOHÉRENCE");
    }

    @Test
    void checkEffectifNAfficheQueLEnTeteSansAgence() {
        assertThat(logsDeCheckEffectif()).containsExactly("la vérification de l'effectif est en cours...");
    }

    @Test
    void compterVehiculesParAgenceRetourneChaqueAgenceAvecSonNombre() {
        AgenceNbVehicules lac = new AgenceNbVehicules(1L, "AutoLoc Lac", 2L, 3, 3L);
        AgenceNbVehicules sousse = new AgenceNbVehicules(2L, "AutoLoc Sousse", 0L, 0, 0L);
        when(agenceRepository.compterVehiculesParAgence()).thenReturn(List.of(lac, sousse));

        assertThat(agenceService.compterVehiculesParAgence()).containsExactly(lac, sousse);
    }
}
