package combat.domain;

import java.util.List;

public class TestCombat {

    public static void main(String[] args) {


        Participant a = new ParticipantTest("1", "Heros A", 3, EquipeCombat.HEROS);

        Participant b = new ParticipantTest("2", "Creature B", 2, EquipeCombat.CREATURES);

        Participant c = new ParticipantTest("3", "Heros C", 4, EquipeCombat.HEROS);

        List<Participant> participants = List.of(a, b, c);


        LanceurDeDes lanceur = new LanceurDeDesTest(15, 12, 8);

        CalculateurInitiative calculateur = new CalculateurInitiative(lanceur);


        List<Participant> ordre = calculateur.calculerOrdre(participants);


        System.out.println("Ordre d'initiative :");

        for (Participant p : ordre) {
            System.out.println(p.getNom() + " : " + p.getBonusInitiative());
        }


        if (!ordre.get(0).getId().equals("1") || !ordre.get(1).getId().equals("2") || !ordre.get(2).getId().equals("3")) {
            throw new AssertionError("Erreur dans le calcul de l'initiative.");
        }

        System.out.println("Test réussi !");
    }
}
