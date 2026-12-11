package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IPaiementRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaiementServiceImplTest {

    @Mock
    private IPaiementRepository paiementRepository;

    @InjectMocks
    private PaiementServiceImpl paiementService;

    private Paiement paiement(Long id, String montant) {
        Paiement paiement = new Paiement();
        paiement.setIdPaiement(id);
        paiement.setMontant(new BigDecimal(montant));
        return paiement;
    }

    @Test
    void findByIdRetourneLePaiement() {
        Paiement paiement = paiement(1L, "120.00");
        when(paiementRepository.findById(1L)).thenReturn(Optional.of(paiement));

        assertThat(paiementService.findById(1L)).isSameAs(paiement);
    }

    @Test
    void findByIdLeveResourceNotFoundQuandAbsent() {
        when(paiementRepository.findById(3L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> paiementService.findById(3L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Paiement introuvable avec l'identifiant '3'");
    }

    @Test
    void findAllRetourneTousLesPaiements() {
        List<Paiement> paiements = List.of(paiement(1L, "100"), paiement(2L, "200"));
        when(paiementRepository.findAll()).thenReturn(paiements);

        assertThat(paiementService.findAll()).containsExactlyElementsOf(paiements);
    }
}
