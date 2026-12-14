package epic;

import epic.api.erreur.ErreurJeuMapper;
import epic.api.error.PlayerHeroErrorMappers;
import epic.api.security.AuthenticationFilter;
import epic.application.player.session.BearerTokenAuthenticator;
import epic.application.player.session.TokenService;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.hero.species.Species;
import epic.domain.partie.Partie;
import epic.domain.partie.Rencontre;
import epic.domain.player.identity.PlayerId;
import epic.infrastructure.Stockage;
import epic.infrastructure.persistence.memory.hero.InMemoryHeroRepository;
import epic.infrastructure.security.HmacJwtTokenService;
import epic.installer.EpicInstaller;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.test.JerseyTest;
import org.glassfish.jersey.test.TestProperties;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecompensesJournalHttpTest extends JerseyTest {

    private static final String RECOMPENSES = "/parties/p1/rencontres/r1/recompenses";
    private static final String BUTIN = "/parties/p1/butin";
    private static final String JOURNAL = "/parties/p1/journal";

    private Stockage stockage;
    private HeroRepository heroes;
    private Hero guerrier;
    private Hero mage;
    private String tokenJoueur1;
    private String tokenExterieur;

    @Override
    protected Application configure() {
        forceSet(TestProperties.CONTAINER_PORT, "0");

        stockage = Stockage.enMemoire(Clock.systemUTC());
        heroes = new InMemoryHeroRepository();
        TokenService tokens = new HmacJwtTokenService();

        PlayerId joueur1 = PlayerId.generate();
        PlayerId joueur2 = PlayerId.generate();
        tokenJoueur1 = tokens.issue(joueur1);
        tokenExterieur = tokens.issue(PlayerId.generate());

        HeroFactory factory = new HeroFactory();
        guerrier = factory.create(joueur1, new HeroName("Aria"), Species.HUMAN, HeroClass.WARRIOR,
                new BaseAbilities(14, 14, 14, 10, 10, 10));
        mage = factory.create(joueur2, new HeroName("Eldrin"), Species.HUMAN, HeroClass.MAGE,
                new BaseAbilities(10, 14, 12, 16, 10, 10));
        heroes.add(guerrier);
        heroes.add(mage);

        stockage.depots().sauver(new Partie("p1",
                List.of(guerrier.getId().toString(), mage.getId().toString())));
        stockage.depots().enregistrerRencontreRemportee("p1",
                new Rencontre("r1", "Patrouille gobeline", 600, List.of("potion_soin", "dague")));

        ResourceConfig config = new ResourceConfig();
        config.register(JacksonFeature.withoutExceptionMappers());
        config.register(new AuthenticationFilter(new BearerTokenAuthenticator(tokens)));
        config.register(PlayerHeroErrorMappers.NotAuthenticated.class);
        config.register(PlayerHeroErrorMappers.Forbidden.class);
        config.register(new ErreurJeuMapper());

        EpicInstaller installer = new EpicInstaller(stockage, new DesFixes(2, 2), heroes);
        installer.installerRecompenses(config);
        installer.installerJournal(config);

        return config;
    }

    private Response post(String chemin, String token) {
        return target(chemin).request().header("Authorization", "Bearer " + token).post(Entity.text(""));
    }

    private Response get(String chemin, String token) {
        return target(chemin).request().header("Authorization", "Bearer " + token).get();
    }

    private static int entier(Object valeur) {
        return new java.math.BigDecimal(valeur.toString()).intValueExact();
    }

    private static void assertErreur(Response reponse, int statut, String code) {
        assertEquals(statut, reponse.getStatus());
        assertEquals(code, reponse.readEntity(Map.class).get("error"));
    }

    @Test
    void membreRecupereLesRecompenses_200_experienceEtNiveauSurLesHerosDeA() {
        Response reponse = post(RECOMPENSES, tokenJoueur1);

        assertEquals(200, reponse.getStatus());
        Map<?, ?> corps = reponse.readEntity(Map.class);
        List<?> experience = (List<?>) corps.get("experience");
        assertEquals(2, experience.size());
        Map<?, ?> premier = (Map<?, ?>) experience.get(0);
        assertEquals(guerrier.getId().toString(), premier.get("herosId"));
        assertEquals(300, entier(premier.get("xpGagne")));
        assertEquals(2, entier(premier.get("nouveauNiveau")));
        assertEquals(2, ((List<?>) corps.get("butin")).size());
        assertEquals(300, guerrier.getExperience());
        assertEquals(2, guerrier.getLevel());
        assertEquals(2, mage.getLevel());
    }

    @Test
    void recompensesDejaRecuperees_409() {
        assertEquals(200, post(RECOMPENSES, tokenJoueur1).getStatus());

        assertErreur(post(RECOMPENSES, tokenJoueur1), 409, "RECOMPENSE_DEJA_RECUPEREE");
        assertEquals(300, guerrier.getExperience());
    }

    @Test
    void rencontreNonRemportee_409() {
        assertErreur(post("/parties/p1/rencontres/r9/recompenses", tokenJoueur1), 409,
                "RENCONTRE_NON_REMPORTEE");
    }

    @Test
    void butinEnAttentePuisAttribueAUnHerosDuGroupe_200() {
        post(RECOMPENSES, tokenJoueur1);

        Response liste = get(BUTIN, tokenJoueur1);
        assertEquals(200, liste.getStatus());
        List<?> butin = liste.readEntity(List.class);
        assertEquals(2, butin.size());
        String butinId = (String) ((Map<?, ?>) butin.get(0)).get("id");
        int objetsAvant = mage.nombreObjets();

        Response attribution = target(BUTIN + "/" + butinId + "/attribuer")
                .request()
                .header("Authorization", "Bearer " + tokenJoueur1)
                .post(Entity.json(Map.of("herosId", mage.getId().toString())));

        assertEquals(200, attribution.getStatus());
        assertEquals(objetsAvant + 1, mage.nombreObjets());
        assertEquals(1, get(BUTIN, tokenJoueur1).readEntity(List.class).size());
    }

    @Test
    void attribuerAUnHerosInconnu_404() {
        post(RECOMPENSES, tokenJoueur1);
        List<?> butin = get(BUTIN, tokenJoueur1).readEntity(List.class);
        String butinId = (String) ((Map<?, ?>) butin.get(0)).get("id");

        Response reponse = target(BUTIN + "/" + butinId + "/attribuer")
                .request()
                .header("Authorization", "Bearer " + tokenJoueur1)
                .post(Entity.json(Map.of("herosId", "inconnu")));

        assertErreur(reponse, 404, "HEROS_INTROUVABLE");
    }

    @Test
    void sansToken_401_surLesTroisRoutes() {
        assertErreur(target(RECOMPENSES).request().post(Entity.text("")), 401, "NOT_AUTHENTICATED");
        assertErreur(target(BUTIN).request().get(), 401, "NOT_AUTHENTICATED");
        assertErreur(target(JOURNAL).request().get(), 401, "NOT_AUTHENTICATED");
    }

    @Test
    void joueurExterieurALaPartie_403_surLesRecompensesLeButinEtLeJournal() {
        assertErreur(post(RECOMPENSES, tokenExterieur), 403, "FORBIDDEN");
        assertErreur(get(BUTIN, tokenExterieur), 403, "FORBIDDEN");
        assertErreur(get(JOURNAL, tokenExterieur), 403, "FORBIDDEN");
        assertEquals(0, guerrier.getExperience());
    }

    @Test
    void partieInconnue_404() {
        assertErreur(get("/parties/inconnue/journal", tokenJoueur1), 404, "PARTIE_INTROUVABLE");
        assertErreur(get("/parties/inconnue/butin", tokenJoueur1), 404, "PARTIE_INTROUVABLE");
    }

    @Test
    void journalPagine_200_etContientLesRecompenses() {
        post(RECOMPENSES, tokenJoueur1);

        Response reponse = target(JOURNAL)
                .queryParam("taille", "2")
                .request()
                .header("Authorization", "Bearer " + tokenJoueur1)
                .get();

        assertEquals(200, reponse.getStatus());
        Map<?, ?> page = reponse.readEntity(Map.class);
        assertEquals(2, ((List<?>) page.get("elements")).size());
        assertTrue(entier(page.get("totalElements")) > 2);
        assertEquals(0, entier(page.get("page")));
    }
}
