package combat.test;

import combat.domain.*;

import java.util.List;

public class TestIntegrationAttaque {

    private static void verifier(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void main(String[] args) {


        Participant heros = new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);

        Participant gobelin = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);


        Combat combat = new Combat(List.of(heros, gobelin));


        LanceurDeDes lanceurInitiative = new LanceurDeDesTest(15, 12);

        CalculateurInitiative calculateur = new CalculateurInitiative(lanceurInitiative);

        combat.initialiserOrdreInitiative(calculateur);

        verifier(combat.getParticipantActif().getId().equals("H1"), "Le héros devait commencer.");


        LanceurDeDes lanceurAttaque = new LanceurDeDesTest(15, 6);

        SystemeAttaque systeme = new SystemeAttaque(lanceurAttaque);


        ResultatAttaque resultat = combat.executerAttaque(gobelin, systeme, 3, 1, 6, 2);

        verifier(resultat.estReussie(), "L'attaque devait réussir.");

        verifier(resultat.getDegats() == 8, "Les dégâts devaient être de 8.");

        verifier(gobelin.getPointsDeVieActuels() == 12, "Le gobelin devait avoir 12 PV.");

        System.out.println("Test intégration attaque : OK");


        boolean deuxiemeAttaqueBloquee = false;

        try {
            combat.executerAttaque(gobelin, systeme, 3, 1, 6, 2);
        } catch (IllegalStateException e) {
            deuxiemeAttaqueBloquee = true;
        }

        verifier(deuxiemeAttaqueBloquee, "Une deuxième attaque devait être interdite.");

        System.out.println("Test une action par tour : OK");


        combat.passerAuTourSuivant();

        verifier(combat.getParticipantActif().getId().equals("C1"), "Le gobelin devait jouer après le héros.");

        System.out.println("Test passage au tour suivant : OK");
        System.out.println("Tous les tests d'intégration sont réussis !");

        testerVictoireApresAttaque();
    }


    private static void testerVictoireApresAttaque() {

        Participant heros = new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);

        Participant gobelin = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros, gobelin));

        CalculateurInitiative calculateur = new CalculateurInitiative(new LanceurDeDesTest(15, 12));

        combat.initialiserOrdreInitiative(calculateur);


        SystemeAttaque systeme = new SystemeAttaque(new LanceurDeDesTest(15, 8, 8, 8));

        ResultatAttaque resultat = combat.executerAttaque(gobelin, systeme, 3, 3, 8, 0);

        if (!resultat.estReussie()) {
            throw new AssertionError("L'attaque devait toucher.");
        }

        if (gobelin.getPointsDeVieActuels() != 0) {
            throw new AssertionError("Le gobelin devait avoir 0 PV.");
        }

        if (combat.getEtat() != EtatCombat.TERMINE) {
            throw new AssertionError("Le combat devait être terminé.");
        }

        if (combat.getEquipeGagnante() != EquipeCombat.HEROS) {
            throw new AssertionError("Les héros devaient gagner.");
        }

        System.out.println("Test victoire après attaque : OK");
    }


}
