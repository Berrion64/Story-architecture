package epic.web;

import epic.mock.DepotsMemoire;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ConfigMocks {
    @Bean
    DepotsMemoire depotsMemoire() {
        return new DepotsMemoire();
    }
}
