package epic;

import combat.domain.Combat;
import combat.domain.EquipeCombat;
import combat.domain.HerosParticipant;
import combat.domain.Participant;
import epic.application.inventaire.*;
import epic.domain.erreur.ActionInterditeEnCombatException;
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
import epic.infrastructure.CatalogueMemoire;
import epic.infrastructure.DepotsMemoire;
import epic.infrastructure.persistence.memory.hero.InMemoryHeroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InventaireCombatTest {

    private Hero hero;
    private HeroRepository heroes;
    private CatalogueMemoire catalogue;
    private Equipement equipement;
    private ActionsHorsCombat horsCombat;
    private Partie partie;
    private Combat combat;
    private Participant creature;

    @BeforeEach
    void preparer() {
        heroes = new InMemoryHeroRepository();
        catalogue = CatalogueMemoire.parDefaut();
        equipement = new Equipement(
                RestrictionsClasse.parDefaut()
        );

        HeroFactory factory = new HeroFactory(
                new EquipementInitial(catalogue, equipement)
        );

        hero = factory.create(
                PlayerId.generate(),
                new HeroName("Aria"),
                Species.HUMAN,
                HeroClass.WARRIOR,
                new BaseAbilities(14, 14, 14, 10, 10, 10)
        );

        heroes.add(hero);

        DepotsMemoire depots = new DepotsMemoire();

        partie = new Partie(
                "partie-1",
                List.of(hero.getId().toString())
        );

        depots.sauver(partie);

        horsCombat = new ActionsHorsCombat(
                depots,
                mock(epic.domain.journal.Journal.class)
        );

        creature = mock(Participant.class);

        when(creature.getId())
                .thenReturn("creature-1");

        when(creature.getEquipe())
                .thenReturn(EquipeCombat.CREATURES);

        when(creature.estCapableDeCombattre())
                .thenReturn(true);

        combat = new Combat(
                List.of(new HerosParticipant(hero), creature),
                partie.getId(),
                null
        );

        partie.associerCombat(combat);
    }

    private Objet donner(String cle) {
        Objet objet = catalogue.creer(cle);
        hero.ajouterObjet(objet);
        return objet;
    }

    private CommandeObjet commande(Objet objet) {
        return new CommandeObjet(
                hero.getId().toString(),
                objet.id()
        );
    }

    private void terminerCombat() {
        when(creature.estCapableDeCombattre())
                .thenReturn(false);

        combat.verifierFinCombat();

        assertFalse(partie.estEnCombat());
    }

    @Test
    void consultationAutoriseePendantCombat() {
        ConsulterInventaire consulter =
                new ConsulterInventaire(heroes);

        var resultat = consulter.executer(
                hero.getId().toString()
        );

        assertEquals(2, resultat.taille());
    }

    @Test
    void changementArmeInterditPendantCombat() {
        Objet hache = donner("hache");

        String armeInitiale =
                hero.armeEquipee().orElseThrow().id();

        EquiperObjet equiper = new EquiperObjet(
                heroes, horsCombat, equipement
        );

        assertThrows(
                ActionInterditeEnCombatException.class,
                () -> equiper.executer(commande(hache))
        );

        assertEquals(
                armeInitiale,
                hero.armeEquipee().orElseThrow().id()
        );
    }

    @Test
    void changementArmureInterditPendantCombat() {
        Objet armure = donner("armure_cuir");

        String armureInitiale =
                hero.armureEquipee().orElseThrow().id();

        EquiperObjet equiper = new EquiperObjet(
                heroes, horsCombat, equipement
        );

        assertThrows(
                ActionInterditeEnCombatException.class,
                () -> equiper.executer(commande(armure))
        );

        assertEquals(
                armureInitiale,
                hero.armureEquipee().orElseThrow().id()
        );
    }

    @Test
    void potionInterditePendantCombat() {
        Objet potion = donner("potion_soin");

        hero.takeDamage(5);

        int pvAvant = hero.getHitPoints().current();

        UtiliserPotion utiliser = new UtiliserPotion(
                heroes,
                horsCombat,
                new Potions(mock(epic.domain.des.Des.class))
        );

        assertThrows(
                ActionInterditeEnCombatException.class,
                () -> utiliser.executer(commande(potion))
        );

        assertEquals(pvAvant, hero.getHitPoints().current());
        assertEquals(potion, hero.trouverObjet(potion.id()));
    }

    @Test
    void jeterObjetInterditPendantCombat() {
        Objet potion = donner("potion_soin");

        JeterObjet jeter = new JeterObjet(
                heroes, horsCombat
        );

        assertThrows(
                ActionInterditeEnCombatException.class,
                () -> jeter.executer(commande(potion))
        );

        assertEquals(potion, hero.trouverObjet(potion.id()));
    }

    @Test
    void changementArmeAutoriseApresCombat() {
        Objet hache = donner("hache");

        terminerCombat();

        EquiperObjet equiper = new EquiperObjet(
                heroes, horsCombat, equipement
        );

        equiper.executer(commande(hache));

        assertEquals(
                hache.id(),
                hero.armeEquipee().orElseThrow().id()
        );
    }

    @Test
    void jeterObjetAutoriseApresCombat() {
        Objet potion = donner("potion_soin");

        terminerCombat();

        JeterObjet jeter = new JeterObjet(
                heroes, horsCombat
        );

        jeter.executer(commande(potion));

        assertEquals(2, hero.nombreObjets());

        assertTrue(
                hero.objets().stream()
                        .noneMatch(o -> o.id().equals(potion.id()))
        );
    }
}