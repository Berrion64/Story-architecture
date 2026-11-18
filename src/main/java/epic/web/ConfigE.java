package epic.web;

import epic.domaineE.DepotsMemoire;
import epic.domaineE.ServiceE;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigE {
    @Bean public DepotsMemoire depotsMemoire() { return new DepotsMemoire(); } // ← remplacer par les vrais dépôts A/B
    @Bean public ServiceE serviceE(DepotsMemoire d) { return new ServiceE(d); }
}
