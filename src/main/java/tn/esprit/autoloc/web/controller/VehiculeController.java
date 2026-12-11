package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.VehiculeRequest;
import tn.esprit.autoloc.service.IVehiculeService;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("vehicules")
@RequiredArgsConstructor
@Tag(name = "Véhicules", description = "Gestion des véhicules")
public class VehiculeController {

    private final IVehiculeService vehiculeService;

    @GetMapping
    public List<Vehicule> findAll() {
        return vehiculeService.findAll();
    }

    @GetMapping("/{id}")
    public Vehicule findById(@PathVariable Long id) {
        return vehiculeService.findById(id);
    }

    /**
     * Véhicules dont le tarif journalier est >= tarifMin, du plus cher au moins cher.
     */
    @GetMapping("/tarif/{tarifMin}")
    public List<Vehicule> findByTarifMin(@PathVariable BigDecimal tarifMin) {
        return vehiculeService.findByTarifMin(tarifMin);
    }

    @GetMapping("/immatriculation/{immatriculation}")
    public Vehicule findByImmatriculation(@PathVariable String immatriculation) {
        return vehiculeService.findByImmatriculation(immatriculation);
    }

    @GetMapping("/effectif/{effectifMin}")
    public List<Vehicule> findByEffectifAgenceMin(@PathVariable int effectifMin) {
        return vehiculeService.findByEffectifAgenceMin(effectifMin);
    }

    @GetMapping("/marques")
    public List<String> findMarques() {
        return vehiculeService.findMarques();
    }

    @GetMapping("/tarif-superieur-moyenne")
    public List<Vehicule> findByTarifSuperieurMoyenne() {
        return vehiculeService.findByTarifSuperieurMoyenne();
    }

    @PostMapping("/defaut")
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicule createParDefaut() {
        return vehiculeService.createParDefaut();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicule create(@Valid @RequestBody VehiculeRequest vehicule) {
        return vehiculeService.create(vehicule.toEntity());
    }

    @PutMapping("/{id}")
    public Vehicule update(@PathVariable Long id, @Valid @RequestBody VehiculeRequest vehicule) {
        return vehiculeService.update(id, vehicule.toEntity());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        vehiculeService.deleteById(id);
    }

    @PutMapping("/{idVehicule}/desaffecter")
    public void desaffecterAgence(@PathVariable Long idVehicule) {
        vehiculeService.desaffecterAgence(idVehicule);
    }

    @PutMapping("/{idVehicule}/agences/{idAgence}")
    public void affecterAgence(@PathVariable Long idVehicule, @PathVariable Long idAgence) {
        vehiculeService.affecterAgence(idVehicule, idAgence);
    }

    @PutMapping("/{idVehicule}/equipements/{idEquipement}")
    public void affecterEquipement(@PathVariable Long idVehicule, @PathVariable Long idEquipement) {
        vehiculeService.affecterEquipement(idVehicule, idEquipement);
    }
}
