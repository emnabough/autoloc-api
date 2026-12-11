package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.dto.AgenceNbVehicules;

import java.util.List;

public interface IAgenceRepository extends JpaRepository<Agence, Long> {

    List<Agence> findByNom(String nom);
    List<Agence> findByAdresseContaining(String partieAdresse);

    /**
     * Le left join garde les agences sans véhicule ou sans employé (nombre = 0).
     * Le distinct évite de compter plusieurs fois une ligne à cause de la double jointure.
     */
    @Query("""
            select new tn.esprit.autoloc.repository.dto.AgenceNbVehicules(
                a.idAgence, a.nom, count(distinct v), a.effectif, count(distinct e))
            from Agence a left join a.vehicules v left join a.employes e
            group by a.idAgence, a.nom, a.effectif
            order by a.idAgence
            """)
    List<AgenceNbVehicules> compterVehiculesParAgence();
}
