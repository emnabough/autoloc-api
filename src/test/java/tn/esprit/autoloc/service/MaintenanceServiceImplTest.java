package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IMaintenanceRepository;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MaintenanceServiceImplTest {

    @Mock
    private IMaintenanceRepository maintenanceRepository;

    @InjectMocks
    private MaintenanceServiceImpl maintenanceService;

    private Maintenance maintenance(Long id) {
        Maintenance maintenance = new Maintenance();
        maintenance.setIdMaintenance(id);
        maintenance.setDateDebut(LocalDate.of(2026, 5, 1));
        maintenance.setDateFin(LocalDate.of(2026, 5, 3));
        maintenance.setDescription("Vidange");
        return maintenance;
    }

    @Test
    void createSauvegardeMaintenance() {
        Maintenance nouvelle = maintenance(null);
        when(maintenanceRepository.save(nouvelle)).thenReturn(nouvelle);

        assertThat(maintenanceService.create(nouvelle)).isSameAs(nouvelle);
        verify(maintenanceRepository).save(nouvelle);
    }

    @Test
    void createLeveExceptionQuandIdEstRenseigne() {
        Maintenance existante = maintenance(1L);

        assertThatThrownBy(() -> maintenanceService.create(existante))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Maintenance");
    }

    @Test
    void updateCopieDatesEtDescription() {
        Maintenance existante = maintenance(1L);
        Maintenance modifications = maintenance(null);
        modifications.setDateDebut(LocalDate.of(2026, 6, 10));
        modifications.setDateFin(LocalDate.of(2026, 6, 12));
        modifications.setDescription("Changement pneus");
        when(maintenanceRepository.findById(1L)).thenReturn(Optional.of(existante));
        when(maintenanceRepository.save(existante)).thenReturn(existante);

        Maintenance resultat = maintenanceService.update(1L, modifications);

        assertThat(resultat.getDateDebut()).isEqualTo(LocalDate.of(2026, 6, 10));
        assertThat(resultat.getDateFin()).isEqualTo(LocalDate.of(2026, 6, 12));
        assertThat(resultat.getDescription()).isEqualTo("Changement pneus");
    }

    @Test
    void findByIdLeveResourceNotFoundAvecNomEntite() {
        when(maintenanceRepository.findById(6L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> maintenanceService.findById(6L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Maintenance introuvable avec l'identifiant '6'");
    }
}
