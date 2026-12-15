package epic;

import epic.application.inventaire.*;
import epic.domain.erreur.CodeErreur;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.species.Species;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.player.identity.PlayerId;
import epic.domain.heros.*;
import epic.domain.partie.DepotParties;
import epic.domain.journal.Journal;
import epic.infrastructure.CatalogueMemoire;
import epic.infrastructure.persistence.memory.hero.InMemoryHeroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InventaireHeroUseCasesTest {

    private final HeroRepository heroes =
            new InMemoryHeroRepository();

    private final CatalogueMemoire catalogue =
            CatalogueMemoire.parDefaut();

    private final Equipement equipement =
            new Equipement(RestrictionsClasse.parDefaut());

    private final DepotParties parties =
            mock(DepotParties.class);

    private final Journal journal =
            mock(Journal.class);

    private final ActionsHorsCombat horsCombat =
            new ActionsHorsCombat(parties, journal);

    private Hero hero;

    @BeforeEach
    void preparer() {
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

        when(parties.trouverPartieDuHeros(
                hero.getId().toString()
        )).thenReturn(Optional.empty());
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

    @Test
    void consulterInventaireDuVeritableHero() {
        InventaireOutput resultat =
                new ConsulterInventaire(heroes)
                        .executer(hero.getId().toString());

        assertEquals(2, resultat.taille());
        assertEquals(10, resultat.capaciteMax());

        assertEquals(
                hero.armeEquipee().orElseThrow().id(),
                resultat.armeEquipeeId()
        );

        assertEquals(
                hero.armureEquipee().orElseThrow().id(),
                resultat.armureEquipeeId()
        );
    }

    @Test
    void equiperModifieLeVeritableHero() {
        Objet hache = donner("hache");

        new EquiperObjet(heroes, horsCombat, equipement)
                .executer(commande(hache));

        Hero heroEnregistre = heroes.findById(hero.getId())
                .orElseThrow();

        assertEquals(
                hache.id(),
                heroEnregistre.armeEquipee()
                        .orElseThrow().id()
        );
    }

    @Test
    void utiliserPotionModifieLeVeritableHero() {
        hero.takeDamage(10);

        int pvAvant = hero.getHitPoints().current();

        Objet potion = donner("potion_soin");

        new UtiliserPotion(
                heroes,
                horsCombat,
                new Potions(new DesFixes(3, 4))
        ).executer(commande(potion));

        Hero heroEnregistre = heroes.findById(hero.getId())
                .orElseThrow();

        assertEquals(
                pvAvant + 9,
                heroEnregistre.getHitPoints().current()
        );

        assertEquals(2, heroEnregistre.nombreObjets());

        assertFalse(heroEnregistre.objets().contains(potion));
    }

    @Test
    void jeterObjetModifieLeVeritableHero() {
        Objet potion = donner("potion_soin");

        new JeterObjet(heroes, horsCombat)
                .executer(commande(potion));

        assertEquals(2, hero.nombreObjets());
        assertFalse(hero.objets().contains(potion));
    }

    @Test
    void jeterArmeEquipeeDesequipeLeHero() {
        Objet arme = hero.armeEquipee().orElseThrow();

        new JeterObjet(heroes, horsCombat)
                .executer(commande(arme));

        assertTrue(hero.armeEquipee().isEmpty());
        assertEquals(1, hero.nombreObjets());
    }

    @Test
    void jeterArmureEquipeeRecalculeLaCA() {
        Objet armure = hero.armureEquipee().orElseThrow();

        new JeterObjet(heroes, horsCombat)
                .executer(commande(armure));

        assertTrue(hero.armureEquipee().isEmpty());
        assertEquals(12, hero.classeArmureBase());
        assertEquals(1, hero.nombreObjets());
    }

    @Test
    void consulterHeroInexistantEstRefuse() {
        assertEquals(
                CodeErreur.HEROS_INTROUVABLE,
                Erreurs.codeDe(
                        () -> new ConsulterInventaire(heroes)
                                .executer(
                                        java.util.UUID.randomUUID()
                                                .toString()
                                )
                )
        );
    }

    @Test
    void consulterIdentifiantInvalideEstRefuse() {
        assertEquals(
                CodeErreur.HEROS_INTROUVABLE,
                Erreurs.codeDe(
                        () -> new ConsulterInventaire(heroes)
                                .executer("inconnu")
                )
        );
    }

    @Test
    void consultationRefleteLeChangementArme() {
        Objet hache = donner("hache");

        new EquiperObjet(heroes, horsCombat, equipement)
                .executer(commande(hache));

        InventaireOutput resultat =
                new ConsulterInventaire(heroes)
                        .executer(hero.getId().toString());

        assertEquals(hache.id(), resultat.armeEquipeeId());
        assertEquals(3, resultat.taille());
    }

    @Test
    void consultationRefleteLaConsommationPotion() {
        hero.takeDamage(5);

        Objet potion = donner("potion_soin");

        new UtiliserPotion(
                heroes,
                horsCombat,
                new Potions(new DesFixes(2, 2))
        ).executer(commande(potion));

        InventaireOutput resultat =
                new ConsulterInventaire(heroes)
                        .executer(hero.getId().toString());

        assertEquals(2, resultat.taille());
    }
}