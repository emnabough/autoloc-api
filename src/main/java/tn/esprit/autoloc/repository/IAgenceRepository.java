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
     * Le left join garde les agences sans véhicule (nombre = 0).
     */
    @Query("""
            select new tn.esprit.autoloc.repository.dto.AgenceNbVehicules(a.idAgence, a.nom, count(v))
            from Agence a left join a.vehicules v
            group by a.idAgence, a.nom
            order by a.idAgence
            """)
    List<AgenceNbVehicules> compterVehiculesParAgence();
}
