package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import tn.esprit.autoloc.domain.Contrat;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Données acceptées par l'API pour créer ou modifier un contrat.
 */
public record ContratRequest(
        Long idContrat,

        @NotNull(message = "La date de signature est obligatoire")
        @PastOrPresent(message = "La date de signature ne peut pas être dans le futur")
        LocalDate dateSignature,

        @NotNull(message = "Le montant total est obligatoire")
        @Positive(message = "Le montant total doit être strictement positif")
        @Digits(integer = 10, fraction = 2, message = "Le montant total doit avoir au plus 2 décimales")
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
