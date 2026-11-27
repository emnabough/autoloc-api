package tn.esprit.autoloc.web.dto;

import tn.esprit.autoloc.domain.Maintenance;

import java.time.LocalDate;

/**
 * Données acceptées par l'API pour créer ou modifier une maintenance.
 */
public record MaintenanceRequest(Long idMaintenance,
                                 LocalDate dateDebut,
                                 LocalDate dateFin,
                                 String description) {

    public Maintenance toEntity() {
        Maintenance maintenance = new Maintenance();
        maintenance.setIdMaintenance(idMaintenance);
        maintenance.setDateDebut(dateDebut);
        maintenance.setDateFin(dateFin);
        maintenance.setDescription(description);
        return maintenance;
    }
}
