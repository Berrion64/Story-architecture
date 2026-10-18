package test.combat;

import combat.domain.*;
import rpg.effet.EffetTemporaire;
import rpg.sort.CibleSort;
import com.rpg.domaine.heros.Caracteristiques;
import com.rpg.domaine.heros.Classe;
import com.rpg.domaine.heros.Espece;
import com.rpg.domaine.heros.Heros;

public final class TestIntegrationHeros {
    public static void main(String[] args) {
        Caracteristiques stats = new Caracteristiques(14, 12, 14, 10, 10, 10);
        Heros herosDomaine = new Heros("Arthas", Espece.HUMAIN, Classe.GUERRIER, stats);
        HerosParticipant participant = new HerosParticipant(herosDomaine);

        verifier(participant.getNom().equals("Arthas"), "Le nom du héros doit être repris du domaine E.");
        verifier(participant.getPointsDeVieActuels() == herosDomaine.getPvActuels(), "Les PV doivent être partagés.");
        verifier(participant.getEquipe() == EquipeCombat.HEROS, "Le héros doit appartenir à l'équipe des héros.");
        verifier(participant.getInventaire().size() == 2, "L'arme et l'armure de départ doivent être dans l'inventaire.");
        verifier(participant.getArmeEquipeeId() != null, "L'arme de départ doit être équipée.");
        verifier(participant.getArmureEquipeeId() != null, "L'armure de départ doit être équipée.");

        herosDomaine.prendreDegats(3);
        int pvAvantPotion = participant.getPointsDeVieActuels();
        ObjetInventaire potion = GestionInventaire.ajouter(participant, "potion_soin");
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
                new ActionCombat(ActionType.POTION, potion.getId()));
        verifier(resultat.estReussie(), "La potion devrait fonctionner sur le véritable héros .");
        verifier(participant.getPointsDeVieActuels() >= pvAvantPotion, "La potion ne doit pas diminuer les PV.");
        verifier(participant.getInventaire().stream().noneMatch(o -> o.getId().equals(potion.getId())), "La potion consommée doit être retirée.");

        // Le même véritable héros est aussi relié au système de sorts.
        Caracteristiques statsMage = new Caracteristiques(8, 12, 10, 16, 14, 10);
        Heros mageDomaine = new Heros("Merlin", Espece.ELFE, Classe.MAGE, statsMage);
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

        System.out.println("Test d'intégration Heros -> combat, inventaire, potion et sort réussi.");
    }

    private static void verifier(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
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
