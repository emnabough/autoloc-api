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
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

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
    void simulerAdditionneLesTarifsDesVehicules() {
        Agence agence = agence(1L, "71585874");
        Vehicule v1 = new Vehicule();
        Vehicule v2 = new Vehicule();
        agence.setVehicules(new HashSet<>(List.of(v1, v2)));
        when(vehiculeService.calculTarif(v1, 3, VehiculeOffre.STANDARD)).thenReturn(300.0);
        when(vehiculeService.calculTarif(v2, 3, VehiculeOffre.STANDARD)).thenReturn(150.0);

        String rapport = agenceService.simuler(agence, 3, VehiculeOffre.STANDARD);

        assertThat(rapport)
                .isEqualTo("Id :1, Nom : Agence Ariana, Tel : 71585874\nTotal : 450.0\n");
    }
}
