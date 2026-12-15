package epic;

import combat.domain.Combat;
import combat.domain.EquipeCombat;
import combat.domain.HerosParticipant;
import combat.domain.Participant;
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
import epic.domain.heros.*;
import epic.domain.partie.Partie;
import epic.domain.player.identity.PlayerId;
import epic.infrastructure.Stockage;
import epic.infrastructure.persistence.memory.hero.InMemoryHeroRepository;
import epic.infrastructure.security.HmacJwtTokenService;
import epic.installer.EpicInstaller;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.Invocation;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.test.JerseyTest;
import org.glassfish.jersey.test.TestProperties;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InventaireHttpTest extends JerseyTest {

    private Stockage stockage;
    private HeroRepository heroes;
    private Hero guerrier;
    private Hero mage;
    private PlayerId proprietaire;
    private PlayerId autreJoueur;
    private String tokenProprietaire;
    private String tokenAutreJoueur;

    @Override
    protected Application configure() {
        forceSet(TestProperties.CONTAINER_PORT, "0");

        stockage = Stockage.enMemoire(
                Clock.systemUTC()
        );

        heroes = new InMemoryHeroRepository();

        TokenService tokens = new HmacJwtTokenService();

        proprietaire = PlayerId.generate();
        autreJoueur = PlayerId.generate();

        tokenProprietaire = tokens.issue(proprietaire);
        tokenAutreJoueur = tokens.issue(autreJoueur);

        HeroFactory factory = new HeroFactory(
                new EquipementInitial(
                        stockage.catalogue(),
                        new Equipement(
                                RestrictionsClasse.parDefaut()
                        )
                )
        );

        guerrier = factory.create(
                proprietaire,
                new HeroName("Aria"),
                Species.HUMAN,
                HeroClass.WARRIOR,
                new BaseAbilities(14, 14, 14, 10, 10, 10)
        );

        mage = factory.create(
                proprietaire,
                new HeroName("Eldrin"),
                Species.HUMAN,
                HeroClass.MAGE,
                new BaseAbilities(10, 14, 12, 16, 10, 10)
        );

        heroes.add(guerrier);
        heroes.add(mage);

        stockage.depots().sauver(
                new Partie(
                        "p1",
                        List.of(guerrier.getId().toString())
                )
        );

        ResourceConfig config = new ResourceConfig();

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

        return new EpicInstaller(
                stockage,
                new DesFixes(2, 2),
                heroes
        ).installer(config);
    }

    private String inventaire(Hero hero) {
        return "/heros/" + hero.getId() + "/inventaire";
    }

    private Objet donner(Hero hero, String cle) {
        Objet objet = stockage.catalogue().creer(cle);
        hero.ajouterObjet(objet);
        return objet;
    }

    private Invocation.Builder requete(
            String chemin,
            String token
    ) {
        return target(chemin)
                .request()
                .header("Authorization", "Bearer " + token);
    }

    private Response post(String chemin, String token) {
        return requete(chemin, token)
                .post(Entity.text(""));
    }

    private static Map<?, ?> json(Response reponse) {
        return reponse.readEntity(Map.class);
    }

    private static int entier(Object valeur) {
        return new java.math.BigDecimal(
                valeur.toString()
        ).intValueExact();
    }

    private static void assertErreur(
            Response reponse,
            int statut,
            String code
    ) {
        assertEquals(statut, reponse.getStatus());
        assertEquals(code, json(reponse).get("error"));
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
                        creature
                ),
                "p1",
                stockage.journal()
        );

        stockage.depots()
                .obtenirPartie("p1")
                .associerCombat(combat);
    }

    @Test
    void consulterSonInventaire_200() {
        Response reponse = requete(
                inventaire(guerrier),
                tokenProprietaire
        ).get();

        assertEquals(200, reponse.getStatus());

        Map<?, ?> resultat = json(reponse);

        assertEquals(2, entier(resultat.get("taille")));
        assertEquals(10, entier(resultat.get("capaciteMax")));
    }

    @Test
    void equiperUneArmeCompatible_200() {
        Objet hache = donner(guerrier, "hache");

        Response reponse = post(
                inventaire(guerrier)
                        + "/" + hache.id() + "/equiper",
                tokenProprietaire
        );

        assertEquals(200, reponse.getStatus());
        assertEquals("Hache", json(reponse).get("nom"));

        assertEquals(
                hache.id(),
                guerrier.armeEquipee().orElseThrow().id()
        );
    }

    @Test
    void utiliserUnePotion_200() {
        Objet potion = donner(guerrier, "potion_soin");

        guerrier.takeDamage(8);

        int pvAvant = guerrier.getHitPoints().current();

        Response reponse = post(
                inventaire(guerrier)
                        + "/" + potion.id() + "/utiliser",
                tokenProprietaire
        );

        assertEquals(200, reponse.getStatus());
        assertEquals(6, entier(json(reponse).get("pvRendus")));

        assertEquals(
                pvAvant + 6,
                guerrier.getHitPoints().current()
        );

        assertEquals(2, guerrier.nombreObjets());
    }

    @Test
    void jeterUnObjet_204() {
        Objet potion = donner(guerrier, "potion_soin");

        Response reponse = requete(
                inventaire(guerrier) + "/" + potion.id(),
                tokenProprietaire
        ).delete();

        assertEquals(204, reponse.getStatus());
        assertFalse(reponse.hasEntity());
        assertEquals(2, guerrier.nombreObjets());
    }

    @Test
    void sansToken_401() {
        Response reponse = target(
                inventaire(guerrier)
        ).request().get();

        assertErreur(reponse, 401, "NOT_AUTHENTICATED");
    }

    @Test
    void tokenInvalide_401() {
        Response reponse = requete(
                inventaire(guerrier),
                "token-invalide"
        ).get();

        assertErreur(reponse, 401, "NOT_AUTHENTICATED");
    }

    @Test
    void consulterInventaireAutreJoueur_403() {
        Response reponse = requete(
                inventaire(guerrier),
                tokenAutreJoueur
        ).get();

        assertErreur(reponse, 403, "FORBIDDEN");
    }

    @Test
    void equiperObjetAutreJoueur_403() {
        Objet hache = donner(guerrier, "hache");

        String armeAvant =
                guerrier.armeEquipee().orElseThrow().id();

        Response reponse = post(
                inventaire(guerrier)
                        + "/" + hache.id() + "/equiper",
                tokenAutreJoueur
        );

        assertErreur(reponse, 403, "FORBIDDEN");

        assertEquals(
                armeAvant,
                guerrier.armeEquipee().orElseThrow().id()
        );
    }

    @Test
    void utiliserPotionAutreJoueur_403() {
        Objet potion = donner(guerrier, "potion_soin");

        guerrier.takeDamage(5);

        int pvAvant = guerrier.getHitPoints().current();

        Response reponse = post(
                inventaire(guerrier)
                        + "/" + potion.id() + "/utiliser",
                tokenAutreJoueur
        );

        assertErreur(reponse, 403, "FORBIDDEN");

        assertEquals(
                pvAvant,
                guerrier.getHitPoints().current()
        );

        assertEquals(
                potion,
                guerrier.trouverObjet(potion.id())
        );
    }

    @Test
    void jeterObjetAutreJoueur_403() {
        Objet potion = donner(guerrier, "potion_soin");

        Response reponse = requete(
                inventaire(guerrier) + "/" + potion.id(),
                tokenAutreJoueur
        ).delete();

        assertErreur(reponse, 403, "FORBIDDEN");

        assertEquals(
                potion,
                guerrier.trouverObjet(potion.id())
        );
    }

    @Test
    void herosInexistant_404() {
        Response reponse = requete(
                "/heros/" + UUID.randomUUID() + "/inventaire",
                tokenProprietaire
        ).get();

        assertErreur(reponse, 404, "HEROS_INTROUVABLE");
    }

    @Test
    void objetInexistant_404() {
        Response reponse = post(
                inventaire(guerrier)
                        + "/objet-inconnu/equiper",
                tokenProprietaire
        );

        assertErreur(reponse, 404, "OBJET_INTROUVABLE");
    }

    @Test
    void equiperPendantCombat_409() {
        Objet hache = donner(guerrier, "hache");

        String armeAvant =
                guerrier.armeEquipee().orElseThrow().id();

        demarrerCombat();

        Response reponse = post(
                inventaire(guerrier)
                        + "/" + hache.id() + "/equiper",
                tokenProprietaire
        );

        assertErreur(
                reponse,
                409,
                "ACTION_INTERDITE_EN_COMBAT"
        );

        assertEquals(
                armeAvant,
                guerrier.armeEquipee().orElseThrow().id()
        );
    }

    @Test
    void H7_equiperArmePendantCombat_200() {
        Objet hache = donner(guerrier, "hache");
        demarrerCombat();

        Response reponse = requete(
                "/heroes/" + guerrier.getId() + "/weapon",
                tokenProprietaire
        ).put(Entity.json(Map.of("equipmentId", hache.id())));

        assertEquals(200, reponse.getStatus());
        assertEquals(hache.id(), guerrier.armeEquipee().orElseThrow().id());
        assertEquals(hache, guerrier.trouverObjet(hache.id()));
    }

    @Test
    void H7_equiperArmure_200() {
        Objet armure = donner(guerrier, "armure_cuir");

        Response reponse = requete(
                "/heroes/" + guerrier.getId() + "/armor",
                tokenProprietaire
        ).put(Entity.json(Map.of("equipmentId", armure.id())));

        assertEquals(200, reponse.getStatus());
        assertEquals(armure.id(), guerrier.armureEquipee().orElseThrow().id());
    }

    @Test
    void H8_retirerArmeSansSupprimerObjet_200() {
        Objet armeEquipee = guerrier.armeEquipee().orElseThrow();

        Response reponse = requete(
                "/heroes/" + guerrier.getId() + "/weapon",
                tokenProprietaire
        ).delete();

        assertEquals(200, reponse.getStatus());
        assertTrue(guerrier.armeEquipee().isEmpty());
        assertEquals(armeEquipee, guerrier.trouverObjet(armeEquipee.id()));
    }

    @Test
    void H8_retirerArmureSansSupprimerObjet_200() {
        Objet armureEquipee = guerrier.armureEquipee().orElseThrow();

        Response reponse = requete(
                "/heroes/" + guerrier.getId() + "/armor",
                tokenProprietaire
        ).delete();

        assertEquals(200, reponse.getStatus());
        assertTrue(guerrier.armureEquipee().isEmpty());
        assertEquals(armureEquipee, guerrier.trouverObjet(armureEquipee.id()));
    }

    @Test
    void H7_equiperArmeDUnAutreJoueur_403() {
        Objet hache = donner(guerrier, "hache");
        String armeAvant = guerrier.armeEquipee().orElseThrow().id();

        Response reponse = requete(
                "/heroes/" + guerrier.getId() + "/weapon",
                tokenAutreJoueur
        ).put(Entity.json(Map.of("equipmentId", hache.id())));

        assertErreur(reponse, 403, "FORBIDDEN");
        assertEquals(armeAvant, guerrier.armeEquipee().orElseThrow().id());
    }

    @Test
    void equipementIncompatible_422() {
        Objet epee = donner(mage, "epee_longue");

        String armeAvant =
                mage.armeEquipee().orElseThrow().id();

        Response reponse = post(
                inventaire(mage)
                        + "/" + epee.id() + "/equiper",
                tokenProprietaire
        );

        assertErreur(
                reponse,
                422,
                "EQUIPEMENT_INCOMPATIBLE"
        );

        assertEquals(
                armeAvant,
                mage.armeEquipee().orElseThrow().id()
        );
    }
}