package epic;

import epic.api.error.PlayerHeroErrorMappers;
import epic.api.security.AuthenticationFilter;
import epic.application.player.session.BearerTokenAuthenticator;
import epic.application.player.session.TokenService;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.species.Species;
import epic.domain.partie.Partie;
import epic.domain.player.identity.PlayerId;
import epic.infrastructure.Stockage;
import epic.infrastructure.persistence.memory.hero.InMemoryHeroRepository;
import epic.infrastructure.security.HmacJwtTokenService;
import epic.installer.EpicInstaller;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.test.JerseyTest;
import org.glassfish.jersey.test.TestProperties;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EndpointsTest extends JerseyTest {
    private Stockage stockage;
    private String token;

    @Override
    protected Application configure() {
        forceSet(TestProperties.CONTAINER_PORT, "0");

        stockage = Stockage.enMemoire(Clock.systemUTC());
        InMemoryHeroRepository heroes = new InMemoryHeroRepository();
        TokenService tokens = new HmacJwtTokenService();
        PlayerId joueur = PlayerId.generate();
        token = tokens.issue(joueur);

        Hero guerrier = new HeroFactory().create(joueur, new HeroName("Aria"), Species.HUMAN, HeroClass.WARRIOR,
                new BaseAbilities(14, 14, 14, 10, 10, 10));
        heroes.add(guerrier);
        stockage.depots().sauver(new Partie("p1", List.of(guerrier.getId().toString())));

        ResourceConfig config = new ResourceConfig();
        config.register(new AuthenticationFilter(new BearerTokenAuthenticator(tokens)));
        config.register(PlayerHeroErrorMappers.NotAuthenticated.class);
        config.register(PlayerHeroErrorMappers.Forbidden.class);

        return new EpicInstaller(stockage, new DesFixes(2, 2), heroes).installer(config);
    }

    private Response get(String chemin) {
        return target(chemin).request().header("Authorization", "Bearer " + token).get();
    }

    private Response getAvecParametre(String chemin, String parametre, String valeur) {
        return target(chemin).queryParam(parametre, valeur).request()
                .header("Authorization", "Bearer " + token).get();
    }

    private static Map<?, ?> json(Response reponse) {
        return reponse.readEntity(Map.class);
    }

    private static void assertErreur(Response reponse, int statut, String code) {
        assertEquals(statut, reponse.getStatus());
        Map<?, ?> erreur = json(reponse);
        assertEquals(code, erreur.get("error"));
        assertEquals(2, erreur.size());
    }

    @Test void uneMauvaisePagination_400() {
        assertErreur(getAvecParametre("/parties/p1/journal", "taille", "500"), 400, "PARAMETRE_INVALIDE");
        assertErreur(getAvecParametre("/parties/p1/journal", "page", "-1"), 400, "PARAMETRE_INVALIDE");
    }

    @Test void attribuerSansHerosOuAvecUnJsonIllisible_400() {
        assertErreur(target("/parties/p1/butin/x/attribuer").request()
                .header("Authorization", "Bearer " + token).post(Entity.json(Map.of())), 400, "PARAMETRE_INVALIDE");
        assertErreur(target("/parties/p1/butin/x/attribuer").request()
                .header("Authorization", "Bearer " + token).post(Entity.json("{pas du json")), 400,
                "PARAMETRE_INVALIDE");
    }

    @Test void uneRouteInconnueResteUn404_etPasUn500() {
        assertEquals(404, get("/inconnue").getStatus());
    }
}
