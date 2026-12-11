package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IClientRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests du service Client. Ils couvrent aussi le comportement commun de GenericServiceImpl
 * (create, findById, findAll, update, deleteById).
 */
@ExtendWith(MockitoExtension.class)
class ClientServiceImplTest {

    @Mock
    private IClientRepository clientRepository;

    @InjectMocks
    private ClientServiceImpl clientService;

    private Client client(Long id) {
        Client client = new Client();
        client.setIdClient(id);
        client.setNom("Ben Salah");
        client.setPrenom("Amine");
        client.setEmail("amine@mail.tn");
        client.setTelephone("22111222");
        client.setNumPermis("P-123");
        client.setDateInscription(LocalDate.of(2026, 1, 15));
        return client;
    }

    @Test
    void createSauvegardeLeClientQuandIdEstNul() {
        Client nouveau = client(null);
        when(clientRepository.save(nouveau)).thenReturn(client(1L));

        Client resultat = clientService.create(nouveau);

        assertThat(resultat.getIdClient()).isEqualTo(1L);
        verify(clientRepository).save(nouveau);
    }

    @Test
    void createLeveExceptionQuandIdEstRenseigne() {
        Client existant = client(5L);

        assertThatThrownBy(() -> clientService.create(existant))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Client");
        verify(clientRepository, never()).save(any());
    }

    @Test
    void findByIdRetourneLeClientExistant() {
        Client existant = client(1L);
        when(clientRepository.findById(1L)).thenReturn(Optional.of(existant));

        assertThat(clientService.findById(1L)).isSameAs(existant);
    }

    @Test
    void findByIdLeveResourceNotFoundQuandClientAbsent() {
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clientService.findById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Client introuvable avec l'identifiant '99'");
    }

    @Test
    void findAllRetourneTousLesClients() {
        List<Client> clients = List.of(client(1L), client(2L));
        when(clientRepository.findAll()).thenReturn(clients);

        assertThat(clientService.findAll()).hasSize(2).isEqualTo(clients);
    }

    @Test
    void updateCopieLesChampsEtSauvegarde() {
        Client existant = client(1L);
        Client modifications = client(null);
        modifications.setNom("Trabelsi");
        modifications.setEmail("nouveau@mail.tn");
        when(clientRepository.findById(1L)).thenReturn(Optional.of(existant));
        when(clientRepository.save(existant)).thenReturn(existant);

        Client resultat = clientService.update(1L, modifications);

        assertThat(resultat.getIdClient()).isEqualTo(1L);
        assertThat(resultat.getNom()).isEqualTo("Trabelsi");
        assertThat(resultat.getEmail()).isEqualTo("nouveau@mail.tn");
        verify(clientRepository).save(existant);
    }

    @Test
    void updateLeveResourceNotFoundQuandClientAbsent() {
        Client modifications = client(null);
        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> clientService.update(99L, modifications))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(clientRepository, never()).save(any());
    }

    @Test
    void deleteByIdSupprimeQuandClientExiste() {
        when(clientRepository.existsById(1L)).thenReturn(true);

        clientService.deleteById(1L);

        verify(clientRepository).deleteById(1L);
    }

    @Test
    void deleteByIdLeveResourceNotFoundQuandClientAbsent() {
        when(clientRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> clientService.deleteById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(clientRepository, never()).deleteById(any());
    }

    @Test
    void checkRefuseUnNouveauClientAvecId() {
        assertThat(clientService.check(client(null), true)).isTrue();
        assertThat(clientService.check(client(1L), true)).isFalse();
        assertThat(clientService.check(client(1L), false)).isTrue();
    }
}
