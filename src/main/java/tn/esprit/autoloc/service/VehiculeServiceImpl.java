package tn.esprit.autoloc.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.calcul.IOffreStrategy;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.CategorieVehicule;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.IAgenceRepository;
import tn.esprit.autoloc.repository.IEquipementRepository;
import tn.esprit.autoloc.repository.IVehiculeRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Service
public class VehiculeServiceImpl extends GenericServiceImpl<Vehicule, Long> implements IVehiculeService {

    private static final ZoneId ZONE = ZoneId.of("Africa/Tunis");
    // date + heure à la milliseconde : l'immatriculation est unique et limitée à 20 caractères
    private static final DateTimeFormatter FORMAT_IMMATRICULATION = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS");

    private final IVehiculeRepository vehiculeRepository;
    private final Map<String, IOffreStrategy> offres;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;

    public VehiculeServiceImpl(IVehiculeRepository vehiculeRepository, Map<String, IOffreStrategy> offres,
                               IAgenceRepository agenceRepository, IEquipementRepository equipementRepository) {
        super(vehiculeRepository);
        this.vehiculeRepository = vehiculeRepository;
        this.offres = offres;
        this.agenceRepository = agenceRepository;
        this.equipementRepository = equipementRepository;
    }

    @Override
    protected String getEntityName() {
        return "Vehicule";
    }

    @Override
    protected Long getId(Vehicule vehicule) {
        return vehicule.getIdVehicule();
    }

    @Override
    protected void setFields(Vehicule source, Vehicule target) {
        target.setImmatriculation(source.getImmatriculation());
        target.setMarque(source.getMarque());
        target.setModele(source.getModele());
        target.setCategorie(source.getCategorie());
        target.setTarifJournalier(source.getTarifJournalier());
        target.setStatut(source.getStatut());
    }

    @Override
    public boolean check(Vehicule vehicule, boolean isNew) {
        return !isNew || vehicule.getIdVehicule() == null;
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Vehicule vehicule = findById(id);
        // retirer le véhicule de son agence pour que la cascade PERSIST n'annule pas la suppression
        if (vehicule.getAgence() != null) {
            vehicule.getAgence().getVehicules().remove(vehicule);
        }
        repository.delete(vehicule);
    }

    @Override
    public double calculTarif(Vehicule vehicule, int jours, VehiculeOffre offre) {
        double tarifJournalier = vehicule.getTarifJournalier().doubleValue();
        return offres.get(offre.getBeanName()).calculer(tarifJournalier, jours);
    }

    @Override
    @Transactional
    public void desaffecterAgence(Long idVehicule) {
        findById(idVehicule).setAgence(null);
    }

    @Override
    @Transactional
    public void affecterAgence(Long idVehicule, Long idAgence) {
        findById(idVehicule).setAgence(agenceRepository.findById(idAgence)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", String.valueOf(idAgence))));
    }

    @Override
    @Transactional
    public void affecterEquipement(Long idVehicule, Long idEquipement) {
        findById(idVehicule).getEquipements().add(equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", String.valueOf(idEquipement))));
    }

    @Override
    public List<Vehicule> findByTarifMin(BigDecimal tarifMin) {
        return vehiculeRepository.findByTarifJournalierGreaterThanEqualOrderByTarifJournalierDesc(tarifMin);
    }

    @Override
    public Vehicule findByImmatriculation(String immatriculation) {
        return vehiculeRepository.chercherParImmatriculation(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException(getEntityName(), "immatriculation", immatriculation));
    }

    @Override
    public List<Vehicule> findByEffectifAgenceMin(int effectifMin) {
        return vehiculeRepository.chercherParEffectifAgenceMin(effectifMin);
    }

    @Override
    public List<String> findMarques() {
        return vehiculeRepository.listerMarques();
    }

    @Override
    public List<Vehicule> findByTarifSuperieurMoyenne() {
        return vehiculeRepository.chercherTarifSuperieurMoyenne();
    }

    @Override
    public Vehicule createParDefaut() {
        Vehicule vehicule = new Vehicule();
        vehicule.setImmatriculation("TU-" + LocalDateTime.now(ZONE).format(FORMAT_IMMATRICULATION));
        vehicule.setMarque("Kia");
        vehicule.setModele("Picanto");
        vehicule.setCategorie(CategorieVehicule.CITADINE);
        vehicule.setTarifJournalier(new BigDecimal("80.00"));
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        return create(vehicule);
    }
}
