package tn.esprit.autoloc.web.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * DTO associé à l'entité Agence.
 * Expose uniquement les attributs simples de l'agence, sans les relations JPA
 * (véhicules, employés), pour éviter les références cycliques et ne pas
 * exposer le modèle de persistance.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgenceDTO {

    private Long idAgence;

    private String nom;

    private String ville;

    private String adresse;

    private String telephone;

    private int effectif;
}
