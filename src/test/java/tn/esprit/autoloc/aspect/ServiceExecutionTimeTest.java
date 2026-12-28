package tn.esprit.autoloc.aspect;

import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.repository.IClientRepository;
import tn.esprit.autoloc.service.ClientServiceImpl;
import tn.esprit.autoloc.service.IClientService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ServiceExecutionTimeTest {

    private final IClientRepository clientRepository = mock(IClientRepository.class);

    private IClientService serviceAvecAspect() {
        AspectJProxyFactory factory = new AspectJProxyFactory(new ClientServiceImpl(clientRepository));
        factory.addAspect(new ServiceExecutionTime());
        return factory.getProxy();
    }

    @Test
    void afficheLeTempsEtRetourneLeResultatDuService() {
        Client client = new Client();
        when(clientRepository.findAll()).thenReturn(List.of(client));

        try (LogCapture logs = new LogCapture(ServiceExecutionTime.class)) {
            assertThat(serviceAvecAspect().findAll()).containsExactly(client);

            assertThat(logs.getMessages()).singleElement().asString()
                    .matches("Temps d'exécution de la méthode findAll de la classe .* : \\d+ ms");
        }
    }
}
