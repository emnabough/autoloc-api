package tn.esprit.autoloc.web.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tn.esprit.autoloc.service.IAgenceService;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.service.IContratService;
import tn.esprit.autoloc.service.IEmployeService;
import tn.esprit.autoloc.service.IEquipementService;
import tn.esprit.autoloc.service.IMaintenanceService;
import tn.esprit.autoloc.service.IPaiementService;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.mapper.AgenceMapperImpl;

/**
 * Charge uniquement la couche web (sans base de données) ; les services sont simulés.
 */
@WebMvcTest
@Import(AgenceMapperImpl.class)
abstract class ControllerTestBase {

    @Autowired
    protected MockMvc mockMvc;

    @MockitoBean
    protected IAgenceService agenceService;
    @MockitoBean
    protected IClientService clientService;
    @MockitoBean
    protected IContratService contratService;
    @MockitoBean
    protected IEmployeService employeService;
    @MockitoBean
    protected IEquipementService equipementService;
    @MockitoBean
    protected IMaintenanceService maintenanceService;
    @MockitoBean
    protected IPaiementService paiementService;
    @MockitoBean
    protected IReservationService reservationService;
    @MockitoBean
    protected IVehiculeService vehiculeService;
}
