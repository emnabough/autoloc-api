package tn.esprit.autoloc.web.dto;

import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

import java.time.LocalDate;

/**
 * Données acceptées par l'API pour créer ou modifier une réservation.
 */
public record ReservationRequest(Long idReservation,
                                 LocalDate dateDebut,
                                 LocalDate dateFin,
                                 StatutReservation statut) {

    public Reservation toEntity() {
        Reservation reservation = new Reservation();
        reservation.setIdReservation(idReservation);
        reservation.setDateDebut(dateDebut);
        reservation.setDateFin(dateFin);
        reservation.setStatut(statut);
        return reservation;
    }
}
