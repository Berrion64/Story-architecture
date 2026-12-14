package combat;

import combat.domain.*;
import rpg.effet.EffetTemporaire;
import rpg.sort.CibleSort;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.heros.Objet;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.species.Species;
import epic.domain.player.identity.PlayerId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;


public final class TestIntegrationHeros {
    @Test
    void testerIntegrationHerosEtPotion() {
        Hero herosDomaine = HeroFactoryTestHelper.creerFactory().create(
                PlayerId.generate(),
                new HeroName("Arthas"),
                Species.HUMAN,
                HeroClass.WARRIOR,
                new BaseAbilities(14, 12, 14, 10, 10, 10)
        );
        HerosParticipant participant = new HerosParticipant(herosDomaine);

        verifier(participant.getNom().equals("Arthas"), "Le nom du héros doit être repris du domaine E.");
        verifier(participant.getPointsDeVieActuels() == herosDomaine.getHitPoints().current(), "Les PV doivent être partagés.");
        verifier(participant.getEquipe() == EquipeCombat.HEROS, "Le héros doit appartenir à l'équipe des héros.");
        verifier(participant.getInventaire().size() == 2, "L'arme et l'armure de départ doivent être dans l'inventaire.");
        verifier(participant.getArmeEquipeeId() != null, "L'arme de départ doit être équipée.");
        verifier(participant.getArmureEquipeeId() != null, "L'armure de départ doit être équipée.");

        herosDomaine.takeDamage(3);
        int pvAvantPotion = participant.getPointsDeVieActuels();
        Objet potion = GestionInventaire.ajouter(
                participant, "potion_soin");
        Participant fauxMonstre = new Participant() {
            public String getId() { return "creature-test"; }
            public String getNom() { return "Créature de test"; }
            public int getPointsDeVieActuels() { return 30; }
            public int getClasseArmure() { return 10; }
            public int getBonusInitiative() { return -100; }
            public EquipeCombat getEquipe() { return EquipeCombat.CREATURES; }
            public boolean estCapableDeCombattre() { return true; }
            public void recevoirDegats(int degats) { }
        };
        Combat combat = new Combat(java.util.List.of(participant, fauxMonstre));
        combat.initialiserOrdreInitiative(new CalculateurInitiative((nb, faces, bonus) -> bonus >= 0 ? 20 : 1));
        ResultatAction resultat = combat.executerActionPrincipale(participant.getId(),
                new ActionCombat(ActionType.POTION, potion.id()));
        verifier(resultat.estReussie(), "La potion devrait fonctionner sur le véritable héros .");
        assertTrue(participant.getPointsDeVieActuels() > pvAvantPotion);
        assertEquals(herosDomaine.getHitPoints().max(),
                participant.getPointsDeVieActuels());
        verifier(participant.getInventaire().stream().noneMatch(o -> o.id().equals(potion.id())), "La potion consommée doit être retirée.");

    }

    @Test
    void testerIntegrationHerosEtSort() {
        Hero mageDomaine = HeroFactoryTestHelper.creerFactory().create(
                PlayerId.generate(),
                new HeroName("Merlin"),
                Species.ELF,
                HeroClass.MAGE,
                new BaseAbilities(8, 12, 10, 16, 14, 10)
        );
        HerosParticipant mage = new HerosParticipant(mageDomaine);
        CreatureFictive cibleSort = new CreatureFictive();
        Combat combatSort = new Combat(java.util.List.of(mage, cibleSort));
        combatSort.initialiserOrdreInitiative(new CalculateurInitiative((nb, faces, bonus) -> bonus >= 0 ? 20 : 1));
        int magieAvant = mage.getPointsMagie();
        ResultatAction resultatSort = combatSort.executerActionPrincipale(mage.getId(),
                new ActionCombat(ActionType.SORT, cibleSort.getId(), "Projectile magique", java.util.List.of(cibleSort.getId())));
        verifier(resultatSort.estReussie(), "Le vrai héros devrait pouvoir lancer un sort.");
        verifier(mage.getPointsMagie() == magieAvant - 2, "Le coût en magie du sort doit être débité du héros réel.");
        verifier(cibleSort.getPointsDeVieActuels() < 30, "Le sort doit infliger des dégâts à la cible.");


    }

    private static void verifier(boolean condition, String message) {
        assertTrue(condition, message);
    }

    private static final class CreatureFictive implements Participant, CibleSort {
        private int pv = 30;
        public String getId() { return "creature-sort-test"; }
        public String getNom() { return "Créature de test"; }
        public int getPointsDeVieActuels() { return pv; }
        public int getPointsDeVie() { return pv; }
        public int getPointsDeVieMax() { return 30; }
        public int getClasseArmure() { return 10; }
        public int getBonusInitiative() { return -100; }
        public EquipeCombat getEquipe() { return EquipeCombat.CREATURES; }
        public boolean estCapableDeCombattre() { return pv > 0; }
        public boolean estActive() { return pv > 0; }
        public void recevoirDegats(int degats) { pv = Math.max(0, pv - Math.max(0, degats)); }
        public void recevoirSoins(int soins) { pv = Math.min(30, pv + Math.max(0, soins)); }
        public int getBonusCAMagique() { return 0; }
        public void ajouterEffet(EffetTemporaire effet) { }
    }
}
