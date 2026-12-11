package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.repository.dto.AgenceNbVehicules;
import tn.esprit.autoloc.web.dto.AgenceDTO;
import tn.esprit.autoloc.web.dto.AgenceRequest;
import tn.esprit.autoloc.web.mapper.AgenceMapper;
import tn.esprit.autoloc.service.IAgenceService;

import java.util.List;

@RestController
@RequestMapping("agences")
@RequiredArgsConstructor
@Tag(name = "Agences", description = "Gestion des agences de location")
public class AgenceController {

    private final IAgenceService agenceService;
    private final AgenceMapper agenceMapper;

    @Operation(summary = "Lister les agences")
    @ApiResponse(responseCode = "200", description = "Liste des agences")
    @GetMapping
    public List<AgenceDTO> findAll() {
        return agenceMapper.toDtoList(agenceService.findAll());
    }

    @Operation(summary = "Consulter une agence")
    @ApiResponse(responseCode = "200", description = "Agence trouvée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @GetMapping("/{id}")
    public Agence findById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        return agenceService.findById(id);
    }

    @Operation(summary = "Rechercher les agences dont l'adresse contient une partie donnée")
    @ApiResponse(responseCode = "200", description = "Liste des agences (vide si aucune)")
    @GetMapping("/adresse/{partieAdresse}")
    public List<AgenceDTO> findByAdresse(@Parameter(description = "Partie de l'adresse") @PathVariable String partieAdresse) {
        return agenceMapper.toDtoList(agenceService.findByAdresse(partieAdresse));
    }

    @Operation(summary = "Lister les agences avec leur nombre de véhicules")
    @ApiResponse(responseCode = "200", description = "Liste des agences avec le nombre de véhicules")
    @GetMapping("/nb-vehicules")
    public List<AgenceNbVehicules> compterVehiculesParAgence() {
        return agenceService.compterVehiculesParAgence();
    }

    @Operation(summary = "Ajouter une agence")
    @ApiResponse(responseCode = "201", description = "Agence créée")
    @ApiResponse(responseCode = "400", description = "Données invalides ou identifiant renseigné")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgenceDTO create(@Valid @RequestBody AgenceDTO agence) {
        return agenceMapper.toDto(agenceService.create(agenceMapper.fromDto(agence)));
    }

    @Operation(summary = "Modifier une agence")
    @ApiResponse(responseCode = "200", description = "Agence modifiée")
    @ApiResponse(responseCode = "400", description = "Données invalides")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @PutMapping("/{id}")
    public AgenceDTO update(@Parameter(description = "Identifiant") @PathVariable Long id, @Valid @RequestBody AgenceDTO agence) {
        return agenceMapper.toDto(agenceService.update(id, agenceMapper.fromDto(agence)));
    }

    @Operation(summary = "Supprimer une agence")
    @ApiResponse(responseCode = "204", description = "Agence supprimée")
    @ApiResponse(responseCode = "404", description = "Agence introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@Parameter(description = "Identifiant") @PathVariable Long id) {
        agenceService.deleteById(id);
    }

    @PutMapping("/{id}/employes")
    public Agence updateAvecEmployes(@PathVariable Long id, @Valid @RequestBody AgenceRequest agence) {
        return agenceService.updateAvecEmployes(id, agence.toEntity());
    }

    @PostMapping("/findByNom")
    public AgenceDTO findByNom(@RequestParam String nom){
        return agenceMapper.toDto(agenceService.findByNom(nom));
    }
}
