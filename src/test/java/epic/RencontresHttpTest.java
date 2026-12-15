package epic;

import combat.domain.EquipeCombat;
import combat.domain.GestionRencontres;
import epic.api.error.PlayerHeroErrorMappers;
import epic.api.erreur.ErreurJeuMapper;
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
import epic.domain.journal.Pagination;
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

import static org.junit.jupiter.api.Assertions.*;

class RencontresHttpTest extends JerseyTest {

    private static final String ROUTE =
            "/games/p1/encounters";

    private static final String PATROUILLE =
            GestionRencontres.PATROUILLE_GOBELINE;

    private static final String CAMPEMENT =
            GestionRencontres.CAMPEMENT_ORC;

    private static final String TROLL =
            GestionRencontres.ANTRE_DU_TROLL;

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
                (nb, faces, bonus) -> new epic.domain.des.Des.ResultatDe(
                        nb * 2 + bonus,
                        java.util.Collections.nCopies(nb, 2),
                        bonus
                ),
                heroes
        );

        installer.installerParties(config);
        installer.installerRencontres(config);

        return config;
    }

    @Test
    void consulterRencontres_200() {
        assertEquals(
                200,
                consulter(ROUTE, tokenJoueur1).getStatus()
        );

        assertEquals(
                200,
                consulter(ROUTE, tokenJoueur2).getStatus()
        );
    }

    @Test
    void troisRencontresDisponibles() {
        List<?> rencontres = listeRencontres();

        assertEquals(3, rencontres.size());

        assertEquals(
                List.of(PATROUILLE, CAMPEMENT, TROLL),
                rencontres.stream()
                        .map(r -> ((Map<?, ?>) r).get("id"))
                        .toList()
        );

        for (Object element : rencontres) {
            Map<?, ?> rencontre = (Map<?, ?>) element;

            assertEquals(false, rencontre.get("completed"));
            assertEquals(true, rencontre.get("available"));
        }
    }

    @Test
    void statistiquesEtExperienceCorrectes() {
        List<?> rencontres = listeRencontres();

        Map<?, ?> patrouille = (Map<?, ?>) rencontres.get(0);
        Map<?, ?> campement = (Map<?, ?>) rencontres.get(1);
        Map<?, ?> troll = (Map<?, ?>) rencontres.get(2);

        assertEquals(150, entier(patrouille.get("experience")));
        assertEquals(250, entier(campement.get("experience")));
        assertEquals(300, entier(troll.get("experience")));

        List<?> gobelins = (List<?>) patrouille.get("creatures");
        List<?> orcs = (List<?>) campement.get("creatures");
        List<?> trolls = (List<?>) troll.get("creatures");

        assertEquals(3, gobelins.size());
        assertEquals(3, orcs.size());
        assertEquals(1, trolls.size());

        Map<?, ?> gobelin = (Map<?, ?>) gobelins.getFirst();

        assertEquals("Gobelin", gobelin.get("name"));
        assertEquals(7, entier(gobelin.get("hitPoints")));
        assertEquals(12, entier(gobelin.get("armorClass")));
        assertEquals(2, entier(gobelin.get("initiative")));
        assertEquals(50, entier(gobelin.get("experience")));

        Map<?, ?> orc = (Map<?, ?>) orcs.getFirst();

        assertEquals("Orc", orc.get("name"));
        assertEquals(15, entier(orc.get("hitPoints")));
        assertEquals(13, entier(orc.get("armorClass")));
        assertEquals(100, entier(orc.get("experience")));

        Map<?, ?> creatureTroll = (Map<?, ?>) trolls.getFirst();

        assertEquals("Troll", creatureTroll.get("name"));
        assertEquals(35, entier(creatureTroll.get("hitPoints")));
        assertEquals(15, entier(creatureTroll.get("armorClass")));
        assertEquals(300, entier(creatureTroll.get("experience")));
    }

    @Test
    void demarrerRencontre_201() {
        Map<?, ?> resultat = demarrerPatrouille();

        assertEquals("p1", resultat.get("gameId"));
        assertEquals(PATROUILLE, resultat.get("encounterId"));
        assertEquals("EN_COURS", resultat.get("state"));
        assertEquals(1, entier(resultat.get("round")));
        assertNull(resultat.get("winner"));

        assertTrue(partie.estEnCombat());
        assertTrue(partie.getCombat().isPresent());

        assertEquals(
                PATROUILLE,
                partie.getRencontreActuelleId().orElseThrow()
        );
    }

    @Test
    void combatContientLesVraisHerosEtCreatures() {
        Map<?, ?> resultat = demarrerPatrouille();

        List<?> participants =
                (List<?>) resultat.get("participants");

        assertEquals(5, participants.size());

        List<Map<?, ?>> heros = participants.stream()
                .map(p -> (Map<?, ?>) p)
                .filter(p -> "HEROS".equals(p.get("team")))
                .collect(java.util.stream.Collectors.toList());

        long creatures = participants.stream()
                .map(p -> (Map<?, ?>) p)
                .filter(p -> "CREATURES".equals(p.get("team")))
                .count();

        assertEquals(2, heros.size());
        assertEquals(3, creatures);

        assertEquals(
                guerrier.getId().toString(),
                heros.get(0).get("id")
        );

        assertEquals(
                mage.getId().toString(),
                heros.get(1).get("id")
        );

        assertEquals(
                guerrier.getHitPoints().current(),
                entier(heros.get(0).get("hitPoints"))
        );

        var participantGuerrier = partie.getCombat()
                .orElseThrow()
                .getParticipants()
                .stream()
                .filter(p -> p.getId().equals(
                        guerrier.getId().toString()
                ))
                .findFirst()
                .orElseThrow();

        var herosParticipant =
                (combat.domain.HerosParticipant) participantGuerrier;

        assertSame(guerrier, herosParticipant.getHeros());
    }

    @Test
    void initiativeEstInitialisee() {
        Map<?, ?> resultat = demarrerPatrouille();

        List<?> ordre =
                (List<?>) resultat.get("initiativeOrder");

        assertEquals(5, ordre.size());
        assertEquals(5, ordre.stream().distinct().count());

        assertNotNull(resultat.get("activeParticipantId"));

        assertEquals(
                ordre.getFirst(),
                resultat.get("activeParticipantId")
        );

        assertEquals(
                partie.getCombat()
                        .orElseThrow()
                        .getParticipantActif()
                        .getId(),
                resultat.get("activeParticipantId")
        );
    }

    @Test
    void partieIndiqueCombatEnCours() {
        demarrerPatrouille();

        Response reponse = consulter(
                "/games/p1",
                tokenJoueur1
        );

        assertEquals(200, reponse.getStatus());

        Map<?, ?> resultat = reponse.readEntity(Map.class);

        assertEquals(true, resultat.get("inCombat"));

        for (Object element : listeRencontres()) {
            Map<?, ?> rencontre = (Map<?, ?>) element;
            assertEquals(false, rencontre.get("available"));
        }
    }

    @Test
    void deuxiemeCombatInterdit_409() {
        demarrerPatrouille();

        var combatInitial = partie.getCombat().orElseThrow();

        assertErreur(
                demarrer(ROUTE, CAMPEMENT, tokenJoueur1),
                409,
                "COMBAT_DEJA_EN_COURS"
        );

        assertSame(
                combatInitial,
                partie.getCombat().orElseThrow()
        );
    }

    @Test
    void rencontreInconnue_404() {
        assertErreur(
                demarrer(ROUTE, "inconnue", tokenJoueur1),
                404,
                "RENCONTRE_INTROUVABLE"
        );

        assertFalse(partie.estEnCombat());
    }

    @Test
    void rencontreDejaRemportee_409() {
        enregistrerVictoire();

        assertErreur(
                demarrer(ROUTE, PATROUILLE, tokenJoueur1),
                409,
                "RENCONTRE_DEJA_REMPORTEE"
        );

        Map<?, ?> rencontre =
                (Map<?, ?>) listeRencontres().getFirst();

        assertEquals(true, rencontre.get("completed"));
        assertEquals(false, rencontre.get("available"));

        assertFalse(partie.estEnCombat());
    }

    @Test
    void partieTerminee_409() {
        partie.terminer();

        assertErreur(
                demarrer(ROUTE, PATROUILLE, tokenJoueur1),
                409,
                "PARTIE_TERMINEE"
        );

        for (Object element : listeRencontres()) {
            Map<?, ?> rencontre = (Map<?, ?>) element;
            assertEquals(false, rencontre.get("available"));
        }
    }

    @Test
    void consulterSansAuthentification_401() {
        assertErreur(
                consulter(ROUTE, null),
                401,
                "NOT_AUTHENTICATED"
        );

        assertErreur(
                consulter(ROUTE, "invalide"),
                401,
                "NOT_AUTHENTICATED"
        );
    }

    @Test
    void demarrerSansAuthentification_401() {
        assertErreur(
                demarrer(ROUTE, PATROUILLE, null),
                401,
                "NOT_AUTHENTICATED"
        );

        assertErreur(
                demarrer(ROUTE, PATROUILLE, "invalide"),
                401,
                "NOT_AUTHENTICATED"
        );

        assertFalse(partie.estEnCombat());
    }

    @Test
    void consulterJoueurExterieur_403() {
        assertErreur(
                consulter(ROUTE, tokenExterieur),
                403,
                "FORBIDDEN"
        );
    }

    @Test
    void demarrerJoueurExterieur_403() {
        assertErreur(
                demarrer(ROUTE, PATROUILLE, tokenExterieur),
                403,
                "FORBIDDEN"
        );

        assertFalse(partie.estEnCombat());
    }

    @Test
    void rencontresIndependantesEntreParties() {
        enregistrerVictoire();

        partie.terminer();

        Partie autrePartie = new Partie(
                "p2",
                List.of(guerrier.getId().toString())
        );

        stockage.depots().sauver(autrePartie);

        Response reponse = consulter(
                "/games/p2/encounters",
                tokenJoueur1
        );

        assertEquals(200, reponse.getStatus());

        List<?> rencontres = reponse.readEntity(List.class);

        Map<?, ?> rencontre =
                (Map<?, ?>) rencontres.getFirst();

        assertEquals(false, rencontre.get("completed"));
        assertEquals(true, rencontre.get("available"));

        assertEquals(
                201,
                demarrer(
                        "/games/p2/encounters",
                        PATROUILLE,
                        tokenJoueur1
                ).getStatus()
        );

        assertTrue(autrePartie.estEnCombat());
        assertFalse(partie.estEnCombat());
    }

    @Test
    void demarrageEstJournalise() {
        demarrerPatrouille();

        var page = stockage.journal().consulter(
                partie.getId(),
                new Pagination(0, 100)
        );

        assertTrue(
                page.elements().stream()
                        .anyMatch(e -> e.message().contains(
                                "Début de la rencontre : " + PATROUILLE
                        ))
        );
    }

    private Response consulter(
            String chemin,
            String token
    ) {
        var requete = target(chemin).request();

        if (token != null) {
            requete.header(
                    "Authorization",
                    "Bearer " + token
            );
        }

        return requete.get();
    }

    private Response demarrer(
            String chemin,
            String rencontreId,
            String token
    ) {
        var requete = target(
                chemin + "/" + rencontreId + "/combat"
        ).request();

        if (token != null) {
            requete.header(
                    "Authorization",
                    "Bearer " + token
            );
        }

        return requete.post(Entity.text(""));
    }

    private List<?> listeRencontres() {
        Response reponse = consulter(
                ROUTE,
                tokenJoueur1
        );

        assertEquals(200, reponse.getStatus());

        return reponse.readEntity(List.class);
    }

    private Map<?, ?> demarrerPatrouille() {
        Response reponse = demarrer(
                ROUTE,
                PATROUILLE,
                tokenJoueur1
        );

        assertEquals(201, reponse.getStatus());

        return reponse.readEntity(Map.class);
    }

    private void enregistrerVictoire() {
        stockage.depots().enregistrerRencontreRemportee(
                partie.getId(),
                new Rencontre(
                        PATROUILLE,
                        "Patrouille gobeline",
                        150,
                        List.of()
                )
        );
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

    @Test
    void consulterCombatActif_200() {
        Map<?, ?> combatInitial = demarrerPatrouille();

        Response reponse = consulter(
                "/games/p1/combat",
                tokenJoueur1
        );

        assertEquals(200, reponse.getStatus());

        Map<?, ?> combat = reponse.readEntity(Map.class);

        assertEquals(combatInitial, combat);
    }

    @Test
    void consulterCombatDeuxiemeJoueur_200() {
        demarrerPatrouille();

        Response reponse = consulter(
                "/games/p1/combat",
                tokenJoueur2
        );

        assertEquals(200, reponse.getStatus());
    }

    @Test
    void consulterCombatSansCombat_404() {
        assertErreur(
                consulter("/games/p1/combat", tokenJoueur1),
                404,
                "COMBAT_INTROUVABLE"
        );
    }

    @Test
    void consulterCombatPartieInconnue_404() {
        assertErreur(
                consulter(
                        "/games/inconnue/combat",
                        tokenJoueur1
                ),
                404,
                "PARTIE_INTROUVABLE"
        );
    }

    @Test
    void consulterCombatSansAuthentification_401() {
        assertErreur(
                consulter("/games/p1/combat", null),
                401,
                "NOT_AUTHENTICATED"
        );
    }

    @Test
    void consulterCombatTokenInvalide_401() {
        assertErreur(
                consulter("/games/p1/combat", "invalide"),
                401,
                "NOT_AUTHENTICATED"
        );
    }

    @Test
    void consulterCombatJoueurExterieur_403() {
        demarrerPatrouille();

        assertErreur(
                consulter("/games/p1/combat", tokenExterieur),
                403,
                "FORBIDDEN"
        );
    }

    @Test
    void consulterCombatNeModifiePasEtat() {
        demarrerPatrouille();

        var combat = partie.getCombat().orElseThrow();

        int roundInitial = combat.getRoundActuel();

        String participantInitial = combat
                .getParticipantActif()
                .getId();

        assertEquals(
                200,
                consulter(
                        "/games/p1/combat",
                        tokenJoueur1
                ).getStatus()
        );

        assertEquals(
                200,
                consulter(
                        "/games/p1/combat",
                        tokenJoueur2
                ).getStatus()
        );

        assertSame(
                combat,
                partie.getCombat().orElseThrow()
        );

        assertEquals(
                roundInitial,
                combat.getRoundActuel()
        );

        assertEquals(
                participantInitial,
                combat.getParticipantActif().getId()
        );
    }

    private Response actionCombat(String token, Map<String, String> action) {
        var requete = target("/games/p1/combat/actions").request();

        if (token != null) {
            requete.header("Authorization", "Bearer " + token);
        }

        return requete.post(Entity.json(action));
    }

    private Response terminerTour(String token) {
        var requete = target("/games/p1/combat/end-turn").request();

        if (token != null) {
            requete.header("Authorization", "Bearer " + token);
        }

        return requete.post(Entity.text(""));
    }

    private String tokenActif() {
        String actif = partie.getCombat()
                .orElseThrow()
                .getParticipantActif()
                .getId();

        return actif.equals(guerrier.getId().toString())
                ? tokenJoueur1
                : tokenJoueur2;
    }

    @Test
    void actionDefense_200() {
        demarrerPatrouille();

        Response reponse = actionCombat(
                tokenActif(),
                Map.of("type", "DEFENDRE")
        );

        assertEquals(200, reponse.getStatus());

        Map<?, ?> resultat = reponse.readEntity(Map.class);

        assertEquals(true, resultat.get("successful"));
    }

    @Test
    void deuxActionsMemeTour_409() {
        demarrerPatrouille();

        String token = tokenActif();

        assertEquals(
                200,
                actionCombat(token, Map.of("type", "DEFENDRE"))
                        .getStatus()
        );

        assertErreur(
                actionCombat(token, Map.of("type", "DEFENDRE")),
                409,
                "ACTION_INTERDITE_EN_COMBAT"
        );
    }

    @Test
    void actionAutreJoueur_403() {
        demarrerPatrouille();

        String autreToken = tokenActif().equals(tokenJoueur1)
                ? tokenJoueur2
                : tokenJoueur1;

        assertErreur(
                actionCombat(autreToken, Map.of("type", "DEFENDRE")),
                403,
                "FORBIDDEN"
        );
    }

    @Test
    void actionInvalide_400() {
        demarrerPatrouille();

        assertErreur(
                actionCombat(tokenActif(), Map.of("type", "INCONNU")),
                400,
                "PARAMETRE_INVALIDE"
        );
    }

    @Test
    void actionSansCombat_404() {
        assertErreur(
                actionCombat(tokenJoueur1, Map.of("type", "DEFENDRE")),
                404,
                "COMBAT_INTROUVABLE"
        );
    }

    @Test
    void terminerTour_200() {
        demarrerPatrouille();

        var combat = partie.getCombat().orElseThrow();

        String ancienParticipant = combat.getParticipantActif().getId();

        Response reponse = terminerTour(tokenActif());

        assertEquals(200, reponse.getStatus());

        assertNotEquals(
                ancienParticipant,
                combat.getParticipantActif().getId()
        );

        assertEquals(
                EquipeCombat.HEROS,
                combat.getParticipantActif().getEquipe()
        );
    }
}