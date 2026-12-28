package tn.esprit.autoloc.aspect;

import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RepositoryLoggingTest {

    private final IAgenceRepository cible = mock(IAgenceRepository.class);

    private IAgenceRepository depotAvecAspect() {
        AspectJProxyFactory factory = new AspectJProxyFactory(cible);
        factory.addAspect(new RepositoryLogging());
        return factory.getProxy();
    }

    @Test
    void journaliseLeDebutEtLaFinDUneMethodeDuDepot() {
        when(cible.findByNom("AutoLoc Lac")).thenReturn(List.of());

        try (LogCapture logs = new LogCapture(RepositoryLogging.class)) {
            assertThat(depotAvecAspect().findByNom("AutoLoc Lac")).isEmpty();

            assertThat(logs.getMessages())
                    .containsExactly(
                            "Début de la méthode findByNom de la classe tn.esprit.autoloc.repository.IAgenceRepository",
                            "Fin de la méthode findByNom de la classe tn.esprit.autoloc.repository.IAgenceRepository");
        }
    }
}
