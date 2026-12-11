package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEquipementRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EquipementServiceImplTest {

    @Mock
    private IEquipementRepository equipementRepository;

    @InjectMocks
    private EquipementServiceImpl equipementService;

    private Equipement equipement(Long id, String libelle) {
        Equipement equipement = new Equipement();
        equipement.setIdEquipement(id);
        equipement.setLibelle(libelle);
        return equipement;
    }

    @Test
    void createSauvegardeEquipement() {
        Equipement nouveau = equipement(null, "GPS");
        when(equipementRepository.save(nouveau)).thenReturn(nouveau);

        assertThat(equipementService.create(nouveau)).isSameAs(nouveau);
        verify(equipementRepository).save(nouveau);
    }

    @Test
    void createLeveExceptionQuandIdEstRenseigne() {
        Equipement existant = equipement(2L, "GPS");

        assertThatThrownBy(() -> equipementService.create(existant))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Equipement");
    }

    @Test
    void updateCopieLeLibelle() {
        Equipement existant = equipement(1L, "GPS");
        when(equipementRepository.findById(1L)).thenReturn(Optional.of(existant));
        when(equipementRepository.save(existant)).thenReturn(existant);

        Equipement resultat = equipementService.update(1L, equipement(null, "Siège bébé"));

        assertThat(resultat.getLibelle()).isEqualTo("Siège bébé");
        assertThat(resultat.getIdEquipement()).isEqualTo(1L);
    }

    @Test
    void findByIdLeveResourceNotFoundAvecNomEntite() {
        when(equipementRepository.findById(8L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> equipementService.findById(8L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Equipement introuvable avec l'identifiant '8'");
    }
}
