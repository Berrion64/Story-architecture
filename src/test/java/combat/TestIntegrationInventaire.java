package combat;

import combat.domain.*;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.species.Species;
import epic.domain.player.identity.PlayerId;
import epic.domain.heros.Objet;
import epic.domain.heros.InventairePleinException;
import org.junit.jupiter.api.Test;


import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestIntegrationInventaire {

    private Hero creerHero() {
        return HeroFactoryTestHelper.creerFactory().create(
                PlayerId.generate(),
                new HeroName("Aria"),
                Species.HUMAN,
                HeroClass.WARRIOR,
                new BaseAbilities(14, 14, 14, 10, 10, 10)
        );
    }

    @Test
    void testerPotionConsommeeEtSoinsAppliques() {
        Hero hero = creerHero();
        HerosParticipant participant = new HerosParticipant(hero);

        hero.takeDamage(5);

        int pvAvant = hero.getHitPoints().current();

        Objet potion = GestionInventaire.ajouter(
                participant, "potion_soin");

        Combat combat = creerCombat(participant);

        ResultatAction resultat = combat.executerActionPrincipale(
                participant.getId(),
                new ActionCombat(ActionType.POTION, potion.id())
        );

        assertTrue(resultat.estReussie());
        assertTrue(hero.getHitPoints().current() > pvAvant);
        assertEquals(2, hero.nombreObjets());

        assertTrue(hero.objets().stream()
                .noneMatch(o -> o.id().equals(potion.id())));

        assertTrue(combat.getEvenements().stream()
                .anyMatch(e -> e.contains("utilise Potion de soin")));
    }

    @Test
    void testerChangementArme() {
        Hero hero = creerHero();
        HerosParticipant participant = new HerosParticipant(hero);

        Objet hache = GestionInventaire.ajouter(
                participant, "hache");

        Combat combat = creerCombat(participant);

        ResultatAction resultat = combat.executerActionPrincipale(
                participant.getId(),
                new ActionCombat(ActionType.CHANGER_ARME, hache.id())
        );

        assertTrue(resultat.estReussie());
        assertEquals(hache.id(), participant.getArmeEquipeeId());
        assertEquals(hache.id(), hero.armeEquipee().orElseThrow().id());

        assertTrue(combat.getEvenements().stream()
                .anyMatch(e -> e.contains("équipe Hache")));
    }

    @Test
    void testerLimiteInventaire() {
        Hero hero = creerHero();
        HerosParticipant participant = new HerosParticipant(hero);

        while (hero.nombreObjets() < GestionInventaire.MAX_INVENTAIRE) {
            GestionInventaire.ajouter(participant, "potion_soin");
        }

        assertEquals(10, hero.nombreObjets());

        assertThrows(
                InventairePleinException.class,
                () -> GestionInventaire.ajouter(participant, "dague")
        );

        assertEquals(10, hero.nombreObjets());
    }

    private Combat creerCombat(HerosParticipant participant) {
        Participant monstre = new ParticipantTest(
                "m1", "Monstre", 0, EquipeCombat.CREATURES
        );

        Combat combat = new Combat(
                List.of(participant, monstre),
                "partie-test",
                null,
                (nb, faces, bonus) -> nb * 2 + bonus
        );

        combat.initialiserOrdreInitiative(
                new CalculateurInitiative(
                        (nb, faces, bonus) -> bonus > 0 ? 20 : 1
                )
        );

        return combat;
    }
}