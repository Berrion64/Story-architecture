package combat.test;

import combat.domain.*;

public class TestSystemeAttaque {

    public static void main(String[] args) {
        testerAttaqueReussie();
        testerAttaqueRatee();
        testerEchecNaturel();
        testerCoupCritique();
        testerFinCombat();

        System.out.println("\nTous les tests sont réussis !");
    }

    private static void verifier(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void testerAttaqueReussie() {
        Participant heros = new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);
        Participant creature = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        SystemeAttaque systeme = new SystemeAttaque(new LanceurDeDesTest(15, 6));

        ResultatAttaque resultat = systeme.attaquer(heros, creature, 3, 1, 6, 2);

        verifier(resultat.estReussie(), "L'attaque devait toucher.");
        verifier(resultat.getDegats() == 8, "Les dégâts devaient être 8.");
        verifier(creature.getPointsDeVieActuels() == 12, "La créature devait avoir 12 PV.");

        System.out.println("Test attaque réussie : OK");
    }

    private static void testerAttaqueRatee() {
        Participant heros = new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);
        Participant creature = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        SystemeAttaque systeme = new SystemeAttaque(new LanceurDeDesTest(5));
        ResultatAttaque resultat = systeme.attaquer(heros, creature, 0, 1, 6, 2);

        verifier(!resultat.estReussie(), "L'attaque devait rater.");
        verifier(resultat.getDegats() == 0, "Les dégâts devaient être 0.");
        verifier(creature.getPointsDeVieActuels() == 20, "La créature devait garder ses 20 PV.");

        System.out.println("Test attaque ratée : OK");
    }

    private static void testerEchecNaturel() {
        Participant heros = new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);
        Participant creature = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        SystemeAttaque systeme = new SystemeAttaque(new LanceurDeDesTest(1));
        ResultatAttaque resultat = systeme.attaquer(heros, creature, 10, 1, 6, 2);

        verifier(!resultat.estReussie(), "Un 1 naturel doit échouer.");
        verifier(resultat.getDegats() == 0, "Aucun dégât ne doit être infligé.");
        verifier(creature.getPointsDeVieActuels() == 20, "La créature devait garder ses PV.");

        System.out.println("Test échec naturel : OK");
    }

    private static void testerCoupCritique() {
        Participant heros = new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);
        Participant creature = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        // D20 naturel : 20
        // Dégâts : 2d8 avec les résultats 4 et 5, puis +3
        SystemeAttaque systeme = new SystemeAttaque(new LanceurDeDesTest(20, 4, 5));

        ResultatAttaque resultat = systeme.attaquer(heros, creature, 3, 1, 8, 3);

        verifier(resultat.estReussie(), "Le critique devait toucher.");
        verifier(resultat.estCritique(), "Le résultat devait être critique.");
        verifier(resultat.getDegats() == 12, "Les dégâts devaient être 12.");
        verifier(creature.getPointsDeVieActuels() == 8, "La créature devait avoir 8 PV.");

        System.out.println("Test coup critique : OK");
    }

    private static void testerFinCombat() {
        Participant heros = new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);
        Participant creature = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        Combat combat = new Combat(java.util.List.of(heros, creature));

        creature.recevoirDegats(20);
        combat.verifierFinCombat();

        verifier(combat.getEtat() == EtatCombat.TERMINE, "Le combat devait être terminé.");
        verifier(combat.getEquipeGagnante() == EquipeCombat.HEROS, "Les héros devaient gagner.");

        System.out.println("Test fin du combat : OK");
    }


}
