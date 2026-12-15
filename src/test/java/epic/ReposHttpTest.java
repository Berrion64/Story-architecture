package epic;

import combat.domain.Combat;
import combat.domain.EquipeCombat;
import combat.domain.HerosParticipant;
import combat.domain.Participant;
import epic.api.error.PlayerHeroErrorMappers;
import epic.api.erreur.ErreurJeuMapper;
import epic.api.repos.ReposResource;
import epic.api.security.AuthenticationFilter;
import epic.application.partie.AutorisationPartie;
import epic.application.player.session.BearerTokenAuthenticator;
import epic.application.player.session.TokenService;
import epic.application.repos.EffectuerRepos;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.hero.species.Species;
import epic.domain.journal.Pagination;
import epic.domain.partie.Partie;
import epic.domain.player.identity.PlayerId;
import epic.infrastructure.Stockage;
import epic.infrastructure.persistence.memory.hero.InMemoryHeroRepository;
import epic.infrastructure.security.HmacJwtTokenService;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.jackson.JacksonFeature;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.test.JerseyTest;
import org.glassfish.jersey.test.TestProperties;
import org.junit.jupiter.api.Test;
import epic.installer.EpicInstaller;

import java.time.Clock;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ReposHttpTest extends JerseyTest {

    private static final String ROUTE =
            "/parties/p1/repos";

    private Stockage stockage;
    private HeroRepository heroes;
    private Hero guerrier;
    private Hero mage;
    private Partie partie;

    private String tokenJoueur1;
    private String tokenJoueur2;
    private String tokenExterieur;

    @Override
    protected Application configure() {
        forceSet(TestProperties.CONTAINER_PORT, "0");

        stockage = Stockage.enMemoire(Clock.systemUTC());
        heroes = new InMemoryHeroRepository();

        TokenService tokens = new HmacJwtTokenService();

        PlayerId joueur1 = PlayerId.generate();
        PlayerId joueur2 = PlayerId.generate();
        PlayerId joueurExterieur = PlayerId.generate();

        tokenJoueur1 = tokens.issue(joueur1);
        tokenJoueur2 = tokens.issue(joueur2);
        tokenExterieur = tokens.issue(joueurExterieur);

        HeroFactory factory = new HeroFactory();

        guerrier = factory.create(
                joueur1,
                new HeroName("Aria"),
                Species.HUMAN,
                HeroClass.WARRIOR,
                new BaseAbilities(14, 14, 14, 10, 10, 10)
        );

        mage = factory.create(
                joueur2,
                new HeroName("Eldrin"),
                Species.HUMAN,
                HeroClass.MAGE,
                new BaseAbilities(10, 14, 12, 16, 10, 10)
        );

        heroes.add(guerrier);
        heroes.add(mage);

        partie = new Partie(
                "p1",
                List.of(
                        guerrier.getId().toString(),
                        mage.getId().toString()
                )
        );

        stockage.depots().sauver(partie);

        guerrier.takeDamage(5);
        mage.takeDamage(mage.getHitPoints().max());
        mage.spendMagic(4);

        ResourceConfig config = new ResourceConfig();

        config.register(
                JacksonFeature.withoutExceptionMappers()
        );

        config.register(
                new AuthenticationFilter(
                        new BearerTokenAuthenticator(tokens)
                )
        );

        config.register(
                PlayerHeroErrorMappers.NotAuthenticated.class
        );

        config.register(
                PlayerHeroErrorMappers.Forbidden.class
        );

        config.register(new ErreurJeuMapper());

        EpicInstaller installer = new EpicInstaller(
                stockage,
                new DesFixes(2, 2),
                heroes
        );

        installer.installerRepos(config);
        installer.installerParties(config);

        return config;
    }

    @Test
    void membrePeutReposerLeGroupe_200() {
        Response reponse = post(ROUTE, tokenJoueur1);

        assertEquals(200, reponse.getStatus());

        List<?> resultat = reponse.readEntity(List.class);

        assertEquals(2, resultat.size());

        Map<?, ?> premier = (Map<?, ?>) resultat.get(0);
        Map<?, ?> deuxieme = (Map<?, ?>) resultat.get(1);

        assertEquals(
                guerrier.getId().toString(),
                premier.get("herosId")
        );

        assertEquals("Aria", premier.get("herosNom"));

        assertEquals(
                guerrier.getHitPoints().max(),
                entier(premier.get("pvActuels"))
        );

        assertEquals(
                mage.getId().toString(),
                deuxieme.get("herosId")
        );

        assertEquals("Eldrin", deuxieme.get("herosNom"));

        assertEquals(
                mage.getHitPoints().max(),
                entier(deuxieme.get("pvActuels"))
        );

        assertEquals(
                mage.getMagicPoints().max(),
                entier(deuxieme.get("magieActuelle"))
        );

        verifierGroupeRestaure();
    }

    @Test
    void deuxiemeMembrePeutReposerLeGroupe_200() {
        Response reponse = post(ROUTE, tokenJoueur2);

        assertEquals(200, reponse.getStatus());

        verifierGroupeRestaure();
    }

    @Test
    void sansToken_401() {
        Response reponse = target(ROUTE)
                .request()
                .post(Entity.text(""));

        assertErreur(
                reponse,
                401,
                "NOT_AUTHENTICATED"
        );

        verifierGroupeNonRestaure();
    }

    @Test
    void tokenInvalide_401() {
        assertErreur(
                post(ROUTE, "token-invalide"),
                401,
                "NOT_AUTHENTICATED"
        );

        verifierGroupeNonRestaure();
    }

    @Test
    void joueurExterieur_403() {
        assertErreur(
                post(ROUTE, tokenExterieur),
                403,
                "FORBIDDEN"
        );

        verifierGroupeNonRestaure();
    }

    @Test
    void partieInconnue_404() {
        assertErreur(
                post(
                        "/parties/inconnue/repos",
                        tokenJoueur1
                ),
                404,
                "PARTIE_INTROUVABLE"
        );

        verifierGroupeNonRestaure();
    }

    @Test
    void reposPendantCombatReel_409() {
        demarrerCombat();

        assertErreur(
                post(ROUTE, tokenJoueur1),
                409,
                "ACTION_INTERDITE_EN_COMBAT"
        );

        verifierGroupeNonRestaure();
    }

    @Test
    void reposDansPartieTerminee_409() {
        partie.terminer();

        assertErreur(
                post(ROUTE, tokenJoueur1),
                409,
                "PARTIE_TERMINEE"
        );

        verifierGroupeNonRestaure();
    }

    @Test
    void reposEstJournalise() {
        Response reponse = post(ROUTE, tokenJoueur1);

        assertEquals(200, reponse.getStatus());

        var page = stockage.journal().consulter(
                partie.getId(),
                new Pagination(0, 1)
        );

        assertEquals(1, page.totalElements());
        assertEquals(1, page.elements().size());

        assertTrue(
                page.elements().getFirst().message()
                        .contains("Le groupe prend un repos")
        );
    }

    private Response post(String chemin, String token) {
        return target(chemin)
                .request()
                .header("Authorization", "Bearer " + token)
                .post(Entity.text(""));
    }

    private static void assertErreur(
            Response reponse,
            int statut,
            String code
    ) {
        assertEquals(statut, reponse.getStatus());

        Map<?, ?> erreur = reponse.readEntity(Map.class);

        assertEquals(code, erreur.get("error"));
    }

    private static int entier(Object valeur) {
        return new java.math.BigDecimal(
                valeur.toString()
        ).intValueExact();
    }

    private void verifierGroupeRestaure() {
        assertEquals(
                guerrier.getHitPoints().max(),
                guerrier.getHitPoints().current()
        );

        assertEquals(
                mage.getHitPoints().max(),
                mage.getHitPoints().current()
        );

        assertEquals(
                mage.getMagicPoints().max(),
                mage.getMagicPoints().current()
        );
    }

    private void verifierGroupeNonRestaure() {
        assertEquals(
                guerrier.getHitPoints().max() - 5,
                guerrier.getHitPoints().current()
        );

        assertEquals(
                0,
                mage.getHitPoints().current()
        );

        assertEquals(
                mage.getMagicPoints().max() - 4,
                mage.getMagicPoints().current()
        );

        assertEquals(
                0,
                stockage.journal()
                        .consulter(
                                partie.getId(),
                                new Pagination(0, 100)
                        )
                        .totalElements()
        );
    }

    private void demarrerCombat() {
        Participant creature = mock(Participant.class);

        when(creature.getId())
                .thenReturn("creature-1");

        when(creature.getEquipe())
                .thenReturn(EquipeCombat.CREATURES);

        when(creature.estCapableDeCombattre())
                .thenReturn(true);

        Combat combat = new Combat(
                List.of(
                        new HerosParticipant(guerrier),
                        new HerosParticipant(mage),
                        creature
                ),
                partie.getId(),
                stockage.journal()
        );

        partie.associerCombat(combat);
    }
    private Response consulterPartie(
            String partieId,
            String token
    ) {
        var requete = target("/games/" + partieId).request();

        return token == null
                ? requete.get()
                : requete.header(
                "Authorization",
                "Bearer " + token
        ).get();
    }

    @Test
    void consulterPartie_200() {
        Response reponse = consulterPartie("p1", tokenJoueur1);

        assertEquals(200, reponse.getStatus());

        Map<?, ?> resultat = reponse.readEntity(Map.class);

        assertEquals("p1", resultat.get("id"));
        assertEquals("COOPERATIVE", resultat.get("mode"));
        assertEquals("IN_PROGRESS", resultat.get("state"));
        assertEquals(false, resultat.get("inCombat"));

        List<?> groupe = (List<?>) resultat.get("heroes");

        assertEquals(2, groupe.size());

        Map<?, ?> premier = (Map<?, ?>) groupe.getFirst();

        assertEquals(
                guerrier.getId().toString(),
                premier.get("id")
        );

        assertEquals("Aria", premier.get("name"));
        assertEquals(1, entier(premier.get("level")));
        assertEquals(0, entier(premier.get("experience")));

        Map<?, ?> pv = (Map<?, ?>) premier.get("hitPoints");

        assertEquals(
                guerrier.getHitPoints().current(),
                entier(pv.get("current"))
        );

        assertEquals(
                guerrier.getHitPoints().max(),
                entier(pv.get("max"))
        );

        Map<?, ?> deuxieme = (Map<?, ?>) groupe.get(1);
        Map<?, ?> magie = (Map<?, ?>) deuxieme.get("magicPoints");

        assertEquals(
                mage.getMagicPoints().current(),
                entier(magie.get("current"))
        );

        assertEquals(
                mage.getMagicPoints().max(),
                entier(magie.get("max"))
        );
    }

    @Test
    void deuxiemeMembrePeutConsulterPartie_200() {
        assertEquals(
                200,
                consulterPartie("p1", tokenJoueur2).getStatus()
        );
    }

    @Test
    void consulterPartieSansToken_401() {
        assertErreur(
                consulterPartie("p1", null),
                401,
                "NOT_AUTHENTICATED"
        );
    }

    @Test
    void consulterPartieTokenInvalide_401() {
        assertErreur(
                consulterPartie("p1", "invalide"),
                401,
                "NOT_AUTHENTICATED"
        );
    }

    @Test
    void consulterPartieExterieure_403() {
        assertErreur(
                consulterPartie("p1", tokenExterieur),
                403,
                "FORBIDDEN"
        );
    }

    @Test
    void consulterPartieInconnue_404() {
        assertErreur(
                consulterPartie("inconnue", tokenJoueur1),
                404,
                "PARTIE_INTROUVABLE"
        );
    }

    @Test
    void consulterPartiePendantCombat() {
        demarrerCombat();

        Response reponse = consulterPartie("p1", tokenJoueur1);

        assertEquals(200, reponse.getStatus());

        Map<?, ?> resultat = reponse.readEntity(Map.class);

        assertEquals(true, resultat.get("inCombat"));
    }

    @Test
    void consulterPartieTerminee() {
        partie.terminer();

        Response reponse = consulterPartie("p1", tokenJoueur1);

        assertEquals(200, reponse.getStatus());

        Map<?, ?> resultat = reponse.readEntity(Map.class);

        assertEquals("FINISHED", resultat.get("state"));
    }

    @Test
    void consulterPartieApresRepos() {
        assertEquals(200, post(ROUTE, tokenJoueur1).getStatus());

        Response reponse = consulterPartie("p1", tokenJoueur1);

        assertEquals(200, reponse.getStatus());

        Map<?, ?> resultat = reponse.readEntity(Map.class);

        List<?> groupe = (List<?>) resultat.get("heroes");

        for (Object element : groupe) {
            Map<?, ?> hero = (Map<?, ?>) element;
            Map<?, ?> pv = (Map<?, ?>) hero.get("hitPoints");
            Map<?, ?> magie = (Map<?, ?>) hero.get("magicPoints");

            assertEquals(
                    entier(pv.get("max")),
                    entier(pv.get("current"))
            );

            assertEquals(
                    entier(magie.get("max")),
                    entier(magie.get("current"))
            );
        }
    }

}