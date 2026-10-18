package test.combat;

import combat.domain.*;

import java.util.List;

public class TestCombat {

    public static void main(String[] args) {


        Participant a = new ParticipantTest("1", "Heros A", 3, EquipeCombat.HEROS);

        Participant b = new ParticipantTest("2", "Creature B", 2, EquipeCombat.CREATURES);

        Participant c = new ParticipantTest("3", "Heros C", 4, EquipeCombat.HEROS);

        List<Participant> participants = List.of(a, b, c);

        Combat combat = new Combat(participants);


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
        System.out.println();


        b.recevoirDegats(20);


        combat.verifierFinCombat();


        System.out.println("État du combat : " + combat.getEtat());
        System.out.println("Équipe gagnante : " + combat.getEquipeGagnante());


        if (combat.getEtat() != EtatCombat.TERMINE) {
            throw new AssertionError("Le combat aurait dû être terminé.");
        }

        if (combat.getEquipeGagnante() != EquipeCombat.HEROS) {
            throw new AssertionError("Les héros auraient dû gagner.");
        }

        System.out.println("Test de victoire réussi !");


        Participant d = new ParticipantTest("4", "Heros D", 3, EquipeCombat.HEROS);

        Participant e = new ParticipantTest("5", "Creature E", 2, EquipeCombat.CREATURES);

        Participant f = new ParticipantTest("6", "Heros F", 4, EquipeCombat.HEROS);

        List<Participant> participants2 = List.of(d, e, f);

        Combat combat2 = new Combat(participants2);

        LanceurDeDes lanceur2 = new LanceurDeDesTest(15, 12, 8);
        CalculateurInitiative calculateur2 = new CalculateurInitiative(lanceur2);

        combat2.initialiserOrdreInitiative(calculateur2);

        System.out.println("Round : " + combat2.getRoundActuel());
        System.out.println("Participant actif : " + combat2.getParticipantActif().getNom());

        combat2.passerAuTourSuivant();

        System.out.println("Participant actif : " + combat2.getParticipantActif().getNom());

        combat2.passerAuTourSuivant();

        System.out.println("Participant actif : " + combat2.getParticipantActif().getNom());

        System.out.println("Round : " + combat2.getRoundActuel());


    }
}
