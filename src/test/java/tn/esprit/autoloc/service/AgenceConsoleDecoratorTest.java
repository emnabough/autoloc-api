package tn.esprit.autoloc.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.autoloc.calcul.VehiculeOffre;
import tn.esprit.autoloc.domain.Agence;
import tn.esprit.autoloc.io.RapportConsole;
import tn.esprit.autoloc.io.RapportFactory;
import tn.esprit.autoloc.io.RapportTexte;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests du décorateur : il délègue tout au service décoré, sauf simuler()
 * qui passe le rapport par le générateur CONSOLE.
 */
@ExtendWith(MockitoExtension.class)
class AgenceConsoleDecoratorTest {

    @Mock
    private IAgenceService agenceService;

    private AgenceConsoleDecorator decorator;

    @BeforeEach
    void setUp() {
        RapportFactory rapportFactory = new RapportFactory(new RapportTexte(), new RapportConsole());
        decorator = new AgenceConsoleDecorator(agenceService, rapportFactory);
    }

    @Test
    void simulerAfficheLaPremiereLigneEtRetourneLeTotal() {
        Agence agence = new Agence();
        when(agenceService.simuler(agence, 2, VehiculeOffre.WEEKEND))
                .thenReturn("Id :1, Nom : A, Tel : 7\nTotal : 200.0\n");

        String resultat = decorator.simuler(agence, 2, VehiculeOffre.WEEKEND);

        assertThat(resultat).isEqualTo("Total : 200.0");
    }

    @Test
    void lesMethodesCrudSontDelegueesAuServiceDecore() {
        Agence agence = new Agence();
        when(agenceService.findById(1L)).thenReturn(agence);
        when(agenceService.findAll()).thenReturn(List.of(agence));
        when(agenceService.create(agence)).thenReturn(agence);
        when(agenceService.update(1L, agence)).thenReturn(agence);
        when(agenceService.updateAvecEmployes(1L, agence)).thenReturn(agence);
        when(agenceService.hasVehicules(1L)).thenReturn(true);
        when(agenceService.check(agence, true)).thenReturn(true);

        assertThat(decorator.findById(1L)).isSameAs(agence);
        assertThat(decorator.findAll()).containsExactly(agence);
        assertThat(decorator.create(agence)).isSameAs(agence);
        assertThat(decorator.update(1L, agence)).isSameAs(agence);
        assertThat(decorator.updateAvecEmployes(1L, agence)).isSameAs(agence);
        assertThat(decorator.hasVehicules(1L)).isTrue();
        assertThat(decorator.check(agence, true)).isTrue();

        decorator.deleteById(1L);
        verify(agenceService).deleteById(1L);
    }
}
