package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IContratRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ContratServiceImplTest {

    @Mock
    private IContratRepository contratRepository;

    @InjectMocks
    private ContratServiceImpl contratService;

    private Contrat contrat(Long id) {
        Contrat contrat = new Contrat();
        contrat.setIdContrat(id);
        contrat.setDateSignature(LocalDate.of(2026, 3, 1));
        contrat.setMontantTotal(new BigDecimal("450.00"));
        contrat.setValide(false);
        return contrat;
    }

    @Test
    void createSauvegardeLeContrat() {
        Contrat nouveau = contrat(null);
        when(contratRepository.save(nouveau)).thenReturn(nouveau);

        assertThat(contratService.create(nouveau)).isSameAs(nouveau);
        verify(contratRepository).save(nouveau);
    }

    @Test
    void createLeveExceptionQuandIdEstRenseigne() {
        Contrat existant = contrat(1L);

        assertThatThrownBy(() -> contratService.create(existant))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Contrat");
    }

    @Test
    void updateCopieDateMontantEtValidite() {
        Contrat existant = contrat(1L);
        Contrat modifications = contrat(null);
        modifications.setDateSignature(LocalDate.of(2026, 4, 10));
        modifications.setMontantTotal(new BigDecimal("600.00"));
        modifications.setValide(true);
        when(contratRepository.findById(1L)).thenReturn(Optional.of(existant));
        when(contratRepository.save(existant)).thenReturn(existant);

        Contrat resultat = contratService.update(1L, modifications);

        assertThat(resultat.getDateSignature()).isEqualTo(LocalDate.of(2026, 4, 10));
        assertThat(resultat.getMontantTotal()).isEqualByComparingTo("600.00");
        assertThat(resultat.isValide()).isTrue();
    }

    @Test
    void findByIdLeveResourceNotFoundAvecNomEntite() {
        when(contratRepository.findById(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> contratService.findById(7L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Contrat introuvable avec l'identifiant '7'");
    }

    @Test
    void findSignesAnneeEnCoursRetourneLesContrats() {
        Contrat contrat = contrat(1L);
        when(contratRepository.chercherSignesAnneeEnCours()).thenReturn(List.of(contrat));

        assertThat(contratService.findSignesAnneeEnCours()).containsExactly(contrat);
    }
}
