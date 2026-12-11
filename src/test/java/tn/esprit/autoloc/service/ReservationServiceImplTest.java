package tn.esprit.autoloc.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IReservationRepository;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceImplTest {

    @Mock
    private IReservationRepository reservationRepository;

    @InjectMocks
    private ReservationServiceImpl reservationService;

    private Reservation reservation(Long id, StatutReservation statut) {
        Reservation reservation = new Reservation();
        reservation.setIdReservation(id);
        reservation.setDateDebut(LocalDate.of(2026, 7, 1));
        reservation.setDateFin(LocalDate.of(2026, 7, 5));
        reservation.setStatut(statut);
        return reservation;
    }

    @Test
    void createSauvegardeReservation() {
        Reservation nouvelle = reservation(null, StatutReservation.values()[0]);
        when(reservationRepository.save(nouvelle)).thenReturn(nouvelle);

        assertThat(reservationService.create(nouvelle)).isSameAs(nouvelle);
        verify(reservationRepository).save(nouvelle);
    }

    @Test
    void createLeveExceptionQuandIdEstRenseigne() {
        Reservation existante = reservation(1L, StatutReservation.values()[0]);

        assertThatThrownBy(() -> reservationService.create(existante))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Reservation");
    }

    @Test
    void updateCopieDatesEtStatut() {
        StatutReservation[] statuts = StatutReservation.values();
        StatutReservation nouveauStatut = statuts[statuts.length - 1];
        Reservation existante = reservation(1L, statuts[0]);
        Reservation modifications = reservation(null, nouveauStatut);
        modifications.setDateDebut(LocalDate.of(2026, 8, 1));
        modifications.setDateFin(LocalDate.of(2026, 8, 9));
        when(reservationRepository.findById(1L)).thenReturn(Optional.of(existante));
        when(reservationRepository.save(existante)).thenReturn(existante);

        Reservation resultat = reservationService.update(1L, modifications);

        assertThat(resultat.getDateDebut()).isEqualTo(LocalDate.of(2026, 8, 1));
        assertThat(resultat.getDateFin()).isEqualTo(LocalDate.of(2026, 8, 9));
        assertThat(resultat.getStatut()).isEqualTo(nouveauStatut);
    }

    @Test
    void findByIdLeveResourceNotFoundAvecNomEntite() {
        when(reservationRepository.findById(9L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> reservationService.findById(9L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Reservation introuvable avec l'identifiant '9'");
    }
}
