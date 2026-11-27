package tn.esprit.autoloc.web.dto;

import tn.esprit.autoloc.domain.Contrat;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Données acceptées par l'API pour créer ou modifier un contrat.
 */
public record ContratRequest(Long idContrat,
                             LocalDate dateSignature,
                             BigDecimal montantTotal,
                             boolean valide) {

    public Contrat toEntity() {
        Contrat contrat = new Contrat();
        contrat.setIdContrat(idContrat);
        contrat.setDateSignature(dateSignature);
        contrat.setMontantTotal(montantTotal);
        contrat.setValide(valide);
        return contrat;
    }
}
