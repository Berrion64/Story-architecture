package epic.web;

import epic.mock.DepotsMemoire;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Branchements TEMPORAIRES (étape 0) : un seul dépôt en mémoire joue le rôle des dépôts de A, B et D.
 * À l'intégration : supprimer ce fichier; les vrais dépôts sont déclarés par leurs auteurs et implémentent
 * les ports {@code DepotHeros}, {@code DepotParties} et {@code RencontresRemportees}.
 */
@Configuration
public class ConfigMocks {

    @Bean
    DepotsMemoire depotsMemoire() {
        return new DepotsMemoire();
    }
}
