package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;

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
class BasicAgenceServiceImplTest {

    @Mock
    private IAgenceRepository agenceRepository;

    @InjectMocks
    private BasicAgenceServiceImpl agenceService;

    private Agence agence(Long id, String telephone) {
        Agence agence = new Agence();
        agence.setIdAgence(id);
        agence.setNom("Agence Sousse");
        agence.setVille("Sousse");
        agence.setTelephone(telephone);
        return agence;
    }

    @Test
    void createSauvegardeUneAgenceValide() {
        Agence nouvelle = agence(null, "73000000");
        when(agenceRepository.save(nouvelle)).thenReturn(nouvelle);

        assertThat(agenceService.create(nouvelle)).isSameAs(nouvelle);
    }

    @Test
    void createLeveExceptionQuandIdEstRenseigne() {
        Agence existante = agence(1L, "73000000");

        assertThatThrownBy(() -> agenceService.create(existante))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("L'identifiant de l'agence doit être nul lors de la création");
        verify(agenceRepository, never()).save(any());
    }

    @Test
    void createLeveExceptionSansTelephone() {
        Agence sansTelephone = agence(null, "");

        assertThatThrownBy(() -> agenceService.create(sansTelephone))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Les données de l'agence sont invalides");
    }

    @Test
    void findByIdLeveResourceNotFoundQuandAbsente() {
        when(agenceRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> agenceService.findById(5L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Agence introuvable avec l'identifiant '5'");
    }

    @Test
    void findAllRetourneToutesLesAgences() {
        List<Agence> agences = List.of(agence(1L, "1"), agence(2L, "2"));
        when(agenceRepository.findAll()).thenReturn(agences);

        assertThat(agenceService.findAll()).isEqualTo(agences);
    }

    @Test
    void updateCopieLesChamps() {
        Agence existante = agence(1L, "73000000");
        Agence modifications = agence(null, "73111111");
        modifications.setNom("Agence Monastir");
        modifications.setAdresse("Avenue Bourguiba");
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(existante));
        when(agenceRepository.save(existante)).thenReturn(existante);

        Agence resultat = agenceService.update(1L, modifications);

        assertThat(resultat.getNom()).isEqualTo("Agence Monastir");
        assertThat(resultat.getAdresse()).isEqualTo("Avenue Bourguiba");
        assertThat(resultat.getTelephone()).isEqualTo("73111111");
    }

    @Test
    void updateLeveExceptionQuandDonneesInvalides() {
        Agence modifications = agence(null, null);
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(agence(1L, "73000000")));

        assertThatThrownBy(() -> agenceService.update(1L, modifications))
                .isInstanceOf(IllegalArgumentException.class);
        verify(agenceRepository, never()).save(any());
    }

    @Test
    void deleteByIdSupprimeQuandAgenceExiste() {
        when(agenceRepository.existsById(1L)).thenReturn(true);

        agenceService.deleteById(1L);

        verify(agenceRepository).deleteById(1L);
    }

    @Test
    void deleteByIdLeveResourceNotFoundQuandAbsente() {
        when(agenceRepository.existsById(1L)).thenReturn(false);

        assertThatThrownBy(() -> agenceService.deleteById(1L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(agenceRepository, never()).deleteById(any());
    }

    @Test
    void hasVehiculesRetourneVraiQuandAgenceADesVehicules() {
        Agence avec = agence(1L, "73000000");
        avec.setVehicules(Set.of(new Vehicule()));
        when(agenceRepository.findById(1L)).thenReturn(Optional.of(avec));

        assertThat(agenceService.hasVehicules(1L)).isTrue();
    }
}
