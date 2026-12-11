package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.RoleEmploye;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IEmployeRepository;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeServiceImplTest {

    @Mock
    private IEmployeRepository employeRepository;

    @InjectMocks
    private EmployeServiceImpl employeService;

    private Employe employe(Long id, RoleEmploye role) {
        Employe employe = new Employe();
        employe.setIdEmploye(id);
        employe.setNom("Gharbi");
        employe.setPrenom("Sana");
        employe.setRole(role);
        return employe;
    }

    @Test
    void createSauvegardeEmploye() {
        Employe nouveau = employe(null, RoleEmploye.values()[0]);
        when(employeRepository.save(nouveau)).thenReturn(nouveau);

        assertThat(employeService.create(nouveau)).isSameAs(nouveau);
        verify(employeRepository).save(nouveau);
    }

    @Test
    void createLeveExceptionQuandIdEstRenseigne() {
        Employe existant = employe(3L, RoleEmploye.values()[0]);

        assertThatThrownBy(() -> employeService.create(existant))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Employe");
    }

    @Test
    void updateCopieNomPrenomEtRole() {
        RoleEmploye[] roles = RoleEmploye.values();
        RoleEmploye nouveauRole = roles[roles.length - 1];
        Employe existant = employe(1L, roles[0]);
        Employe modifications = employe(null, nouveauRole);
        modifications.setNom("Jlassi");
        modifications.setPrenom("Rim");
        when(employeRepository.findById(1L)).thenReturn(Optional.of(existant));
        when(employeRepository.save(existant)).thenReturn(existant);

        Employe resultat = employeService.update(1L, modifications);

        assertThat(resultat.getNom()).isEqualTo("Jlassi");
        assertThat(resultat.getPrenom()).isEqualTo("Rim");
        assertThat(resultat.getRole()).isEqualTo(nouveauRole);
        assertThat(resultat.getIdEmploye()).isEqualTo(1L);
    }

    @Test
    void findByIdLeveResourceNotFoundAvecNomEntite() {
        when(employeRepository.findById(4L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeService.findById(4L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employe introuvable avec l'identifiant '4'");
    }
}
