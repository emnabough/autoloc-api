package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.dto.AgenceNbVehicules;

import java.util.List;

public interface IAgenceService extends IGenericService<Agence, Long>, IAgenceSimulable {

    boolean hasVehicules(Long id);

    Agence updateAvecEmployes(Long id, Agence agence);

    Agence findByNom(String nom);

    List<Agence> findByAdresse(String partieAdresse);

    List<AgenceNbVehicules> compterVehiculesParAgence();
    //void checkEffectif();
}
