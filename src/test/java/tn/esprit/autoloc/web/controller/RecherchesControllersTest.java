package tn.esprit.autoloc.web.controller;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.exception.MultipleChoicesException;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.dto.AgenceNbVehicules;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Vérifie les recherches, les affectations et la traduction des erreurs en réponses HTTP.
 */
class RecherchesControllersTest extends ControllerTestBase {

    private static final String AGENCE_JSON = """
            {"nom": "AutoLoc Lac", "ville": "Tunis", "adresse": "Rue du Lac", "telephone": "71585874"}""";

    private Vehicule vehicule(String immatriculation) {
        Vehicule vehicule = new Vehicule();
        vehicule.setIdVehicule(1L);
        vehicule.setImmatriculation(immatriculation);
        return vehicule;
    }

    private Agence agence() {
        Agence agence = new Agence();
        agence.setIdAgence(4L);
        agence.setNom("AutoLoc Lac");
        return agence;
    }

    @Test
    void vehiculeParImmatriculation() throws Exception {
        when(vehiculeService.findByImmatriculation("123 TU 4567")).thenReturn(vehicule("123 TU 4567"));

        mockMvc.perform(get("/vehicules/immatriculation/{immatriculation}", "123 TU 4567"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.immatriculation").value("123 TU 4567"));
    }

    @Test
    void vehiculeIntrouvableRenvoie404() throws Exception {
        when(vehiculeService.findByImmatriculation("INCONNUE"))
                .thenThrow(new ResourceNotFoundException("Vehicule", "immatriculation", "INCONNUE"));

        mockMvc.perform(get("/vehicules/immatriculation/INCONNUE"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Vehicule introuvable avec immatriculation 'INCONNUE'"));
    }

    @Test
    void recherchesDeVehicules() throws Exception {
        List<Vehicule> vehicules = List.of(vehicule("123 TU 4567"));
        when(vehiculeService.findByEffectifAgenceMin(2)).thenReturn(vehicules);
        when(vehiculeService.findByTarifMin(new BigDecimal("50"))).thenReturn(vehicules);
        when(vehiculeService.findByTarifSuperieurMoyenne()).thenReturn(vehicules);
        when(vehiculeService.findMarques()).thenReturn(List.of("Isuzu", "Kia"));

        for (String url : List.of("/vehicules/effectif/2", "/vehicules/tarif/50", "/vehicules/tarif-superieur-moyenne")) {
            mockMvc.perform(get(url)).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        }
        mockMvc.perform(get("/vehicules/marques"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[1]").value("Kia"));
    }

    @Test
    void ajoutVehiculeParDefaut() throws Exception {
        when(vehiculeService.createParDefaut()).thenReturn(vehicule("TU-20261211141626653"));

        mockMvc.perform(post("/vehicules/defaut"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.immatriculation").value("TU-20261211141626653"));
    }

    @Test
    void affectationsDuVehicule() throws Exception {
        mockMvc.perform(put("/vehicules/1/agences/4")).andExpect(status().isOk());
        mockMvc.perform(put("/vehicules/1/equipements/5")).andExpect(status().isOk());
        mockMvc.perform(put("/vehicules/1/desaffecter")).andExpect(status().isOk());

        verify(vehiculeService).affecterAgence(1L, 4L);
        verify(vehiculeService).affecterEquipement(1L, 5L);
        verify(vehiculeService).desaffecterAgence(1L);
    }

    @Test
    void crudAgences() throws Exception {
        when(agenceService.findAll()).thenReturn(List.of(agence()));
        when(agenceService.findById(4L)).thenReturn(agence());
        when(agenceService.create(any(Agence.class))).thenReturn(agence());
        when(agenceService.update(eq(4L), any(Agence.class))).thenReturn(agence());
        when(agenceService.updateAvecEmployes(eq(4L), any(Agence.class))).thenReturn(agence());

        mockMvc.perform(get("/agences")).andExpect(status().isOk()).andExpect(jsonPath("$[0].nom").value("AutoLoc Lac"));
        mockMvc.perform(get("/agences/4")).andExpect(status().isOk()).andExpect(jsonPath("$.idAgence").value(4));
        mockMvc.perform(post("/agences").contentType(MediaType.APPLICATION_JSON).content(AGENCE_JSON))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.nom").value("AutoLoc Lac"));
        mockMvc.perform(put("/agences/4").contentType(MediaType.APPLICATION_JSON).content(AGENCE_JSON))
                .andExpect(status().isOk());
        mockMvc.perform(put("/agences/4/employes").contentType(MediaType.APPLICATION_JSON).content(AGENCE_JSON))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/agences/4")).andExpect(status().isNoContent());

        verify(agenceService).deleteById(4L);
    }

    @Test
    void recherchesDAgences() throws Exception {
        when(agenceService.findByAdresse("Lac")).thenReturn(List.of(agence()));
        when(agenceService.findByNom("AutoLoc Lac")).thenReturn(agence());
        when(agenceService.compterVehiculesParAgence()).thenReturn(List.of(new AgenceNbVehicules(4L, "AutoLoc Lac", 2L, 3, 3L)));

        mockMvc.perform(get("/agences/adresse/Lac"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
        mockMvc.perform(post("/agences/findByNom").param("nom", "AutoLoc Lac"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.nom").value("AutoLoc Lac"));
        mockMvc.perform(get("/agences/nb-vehicules"))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].nbVehicules").value(2))
                .andExpect(jsonPath("$[0].effectif").value(3)).andExpect(jsonPath("$[0].nbEmployes").value(3));
    }

    @Test
    void agenceNonUniqueRenvoie300() throws Exception {
        when(agenceService.findByNom("AutoLoc")).thenThrow(new MultipleChoicesException("Agence", "Nom", "AutoLoc"));

        mockMvc.perform(post("/agences/findByNom").param("nom", "AutoLoc")).andExpect(status().isMultipleChoices());
    }

    @Test
    void contratsDeLAnneeEnCours() throws Exception {
        when(contratService.findSignesAnneeEnCours()).thenReturn(List.of(new Contrat()));

        mockMvc.perform(get("/contrats/annee-en-cours"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void donneesInvalidesRenvoient400AvecLeDetailDesChamps() throws Exception {
        mockMvc.perform(post("/agences").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.nom").value("Le nom de l'agence est obligatoire"));
    }

    @Test
    void parametreDuMauvaisTypeRenvoie400() throws Exception {
        mockMvc.perform(get("/vehicules/effectif/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("La valeur 'abc' est invalide pour le paramètre 'effectifMin'."));
    }

    @Test
    void argumentInvalideRenvoie400() throws Exception {
        when(agenceService.create(any(Agence.class))).thenThrow(new IllegalArgumentException("invalide"));

        mockMvc.perform(post("/agences").contentType(MediaType.APPLICATION_JSON).content(AGENCE_JSON))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("invalide"));
    }

    @Test
    void erreurInattendueRenvoie500SansDetailTechnique() throws Exception {
        when(vehiculeService.findMarques()).thenThrow(new IllegalStateException("détail technique"));

        mockMvc.perform(get("/vehicules/marques"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Une erreur interne est survenue."));
    }
}
