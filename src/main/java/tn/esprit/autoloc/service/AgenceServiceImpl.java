package tn.esprit.autoloc.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.Utils;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.io.AgenceReporterFactory;
import tn.esprit.autoloc.io.IAgenceReporter;
import tn.esprit.autoloc.io.ReportBehavior;
import tn.esprit.autoloc.io.ReportType;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.dto.AgenceNbVehicules;

import java.util.List;

@Service
public class AgenceServiceImpl extends GenericServiceImpl<Agence, Long> implements IAgenceService {

    private final IAgenceRepository agenceRepository;
    private final IVehiculeService vehiculeService;
    private final IEmployeService employeService;

    public AgenceServiceImpl(IAgenceRepository agenceRepository, IVehiculeService vehiculeService,
                             IEmployeService employeService) {
        super(agenceRepository);
        this.agenceRepository = agenceRepository;
        this.vehiculeService = vehiculeService;
        this.employeService = employeService;
    }
    private IAgenceRepository getRepository(){
        return (IAgenceRepository)repository;
    }

    @Override
    protected String getEntityName() {
        return "Agence";
    }

    @Override
    protected Long getId(Agence agence) {
        return agence.getIdAgence();
    }

    @Override
    protected void setFields(Agence source, Agence target) {
        target.setNom(source.getNom());
        target.setVille(source.getVille());
        target.setAdresse(source.getAdresse());
        target.setTelephone(source.getTelephone());
    }

    @Override
    public boolean check(Agence agence, boolean isNew) {
        return (!isNew || agence.getIdAgence() == null)
                && Utils.isNotEmpty(agence.getTelephone());
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Agence agence = findById(id);
        // désaffecter le parent des enfants avant de supprimer l'agence
        if (agence.getVehicules() != null) {
            agence.getVehicules().forEach(vehicule -> vehicule.setAgence(null));
        }
        if (agence.getEmployes() != null) {
            agence.getEmployes().forEach(employe -> employe.setAgence(null));
        }
        repository.delete(agence);
    }

    @Override
    public boolean hasVehicules(Long id) {
        Agence agence = findById(id);
        return agence.getVehicules() != null && !agence.getVehicules().isEmpty();
    }

    @Override
    @Transactional
    public Agence updateAvecEmployes(Long id, Agence agence) {
        Agence agenceModifiee = update(id, agence);
        for (Employe employe : agence.getEmployes()) {
            agenceModifiee.addEmploye(employe);
            employeService.create(employe);
        }
        agenceModifiee.setEffectif(agence.getEmployes().size());
        return repository.save(agenceModifiee);
    }

    @Override
    public Agence findByNom(String nom) {
        var list = getRepository().findByNom(nom);
        if (list.isEmpty()) {
            throw new ResourceNotFoundException(getEntityName(), "Nom", nom);
        }
        if (list.size() > 1) {
            throw new MultipleChoicesException(getEntityName(), "Nom", nom);
        }
        return list.get(0);
    }

    @Override
    public List<Agence> findByAdresse(String partieAdresse) {
        return agenceRepository.findByAdresseContaining(partieAdresse);
    }

    @Override
    public List<AgenceNbVehicules> compterVehiculesParAgence() {
        return agenceRepository.compterVehiculesParAgence();
    }

    /**
     * Exécuté toutes les 15 secondes : affiche l'effectif de chaque agence et signale
     * celles dont l'effectif enregistré est différent du nombre réel d'employés.
     */
    @Override
    @ReportBehavior(type = ReportType.LOGGER)
    @Scheduled(fixedRate = 15000)
    public void checkEffectif() {
        IAgenceReporter reporter = AgenceReporterFactory.createReport(this);
        reporter.putHeader("la vérification de l'effectif est en cours...");

        for (AgenceNbVehicules agence : agenceRepository.compterVehiculesParAgence()) {
            String ligne = "Id : " + agence.idAgence() + ", Nom : " + agence.nom()
                    + ", Effectif : " + agence.effectif() + ", Nombre d'employés : " + agence.nbEmployes();
            if (agence.effectif() != agence.nbEmployes()) {
                ligne += " => INCOHÉRENCE";
            }
            reporter.putEffectif(ligne);
        }
    }

    @ReportBehavior(type = ReportType.HYBRID)
    public String simuler(Agence agence, int nbJours, VehiculeOffre offre) {
        IAgenceReporter reporter = AgenceReporterFactory.createReport(this);

        reporter.putHeader("Id :" + agence.getIdAgence() + ", Nom : " + agence.getNom()
                + ", Tel : " + agence.getTelephone());

        double total = 0;

        for (Vehicule vehicule : agence.getVehicules()) {
            total += vehiculeService.calculTarif(vehicule, nbJours, offre);
        }

        reporter.putTarif("Total : " + total);
        return reporter.getString();
    }
}
