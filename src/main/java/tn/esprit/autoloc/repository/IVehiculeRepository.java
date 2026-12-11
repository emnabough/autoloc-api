package tn.esprit.autoloc.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Vehicule;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface IVehiculeRepository extends JpaRepository<Vehicule, Long> {

    /**
     * JPA Keywords : findBy + TarifJournalier + GreaterThanEqual + OrderBy TarifJournalier Desc
     * → "where v.tarifJournalier >= ?1 order by v.tarifJournalier desc".
     */
    List<Vehicule> findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(BigDecimal tarifMin);

    @Query("select v from Vehicule v where v.immatriculation = :immatriculation")
    Optional<Vehicule> chercherParImmatriculation(@Param("immatriculation") String immatriculation);

    @Query("select v from Vehicule v where v.agence.effectif >= :effectifMin")
    List<Vehicule> chercherParEffectifAgenceMin(@Param("effectifMin") int effectifMin);

    @Query("select distinct v.marque from Vehicule v order by v.marque")
    List<String> listerMarques();

    @Query("""
            select v from Vehicule v
            where v.tarifJournalier > (select avg(v2.tarifJournalier) from Vehicule v2)
            order by v.tarifJournalier desc
            """)
    List<Vehicule> chercherTarifSuperieurMoyenne();
}
