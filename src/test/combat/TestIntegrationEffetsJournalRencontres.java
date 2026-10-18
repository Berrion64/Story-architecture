package test.combat;

import combat.domain.*;
import com.rpg.domaine.heros.Caracteristiques;
import com.rpg.domaine.heros.Classe;
import com.rpg.domaine.heros.Espece;
import com.rpg.domaine.heros.Heros;
import rpg.creature.Gobelin;
import rpg.effet.Empoisonne;
import rpg.effet.Etourdi;

import java.util.ArrayList;
import java.util.List;

/** Tests autonomes ciblant les corrections ajoutées à l'intégration. */
public final class TestIntegrationEffetsJournalRencontres {
    public static void main(String[] args) {
        testerEtourdissementEtPoison();
        testerJournalInjectable();
        testerDesInjectesDansLesSorts();
        testerRencontresNonRepetablesApresVictoire();
        System.out.println("Tests d'intégration effets, journal et rencontres réussis.");
    }

    private static void testerEtourdissementEtPoison() {
        Heros herosDomaine = new Heros("Ariane", Espece.HUMAIN, Classe.GUERRIER,
                new Caracteristiques(14, 16, 12, 10, 10, 10));
        HerosParticipant heros = new HerosParticipant(herosDomaine);
        CreatureParticipant gobelin = new CreatureParticipant(new Gobelin());
        heros.ajouterEffet(new Etourdi());
        gobelin.ajouterEffet(new Empoisonne(2, (nb, faces, bonus) -> 4));

        Combat combat = new Combat(List.of(heros, gobelin));
        combat.configurerAttaque(new SystemeAttaque((nb, faces, bonus) -> 10 + bonus), 0, 1, 4, 0);
        combat.initialiserOrdreInitiative(new CalculateurInitiative((nb, faces, bonus) -> 10 + bonus));
        verifier(combat.getParticipantActif().getId().equals(heros.getId()), "Le héros devrait jouer en premier dans ce test.");

        ResultatAction etourdi = combat.executerActionPrincipale(heros.getId(),
                new ActionCombat(ActionType.DEFENDRE, null));
        verifier(!etourdi.estReussie(), "L'étourdissement doit empêcher l'action principale.");
        verifier(combat.getEvenements().stream().anyMatch(e -> e.contains("est étourdi")), "L'étourdissement doit être journalisé.");

        int pvGobelinAvant = gobelin.getPointsDeVie();
        combat.passerAuTourSuivant();
        verifier(combat.getParticipantActif().getId().equals(gobelin.getId()), "Le gobelin devrait ensuite jouer.");
        verifier(gobelin.getPointsDeVie() == pvGobelinAvant - 4, "Le poison doit utiliser le résultat de dé de test et infliger 4 dégâts au début du tour.");

        combat.passerAuTourSuivant();
        verifier(combat.getParticipantActif().getId().equals(heros.getId()), "Le héros doit retrouver son tour au cycle suivant.");
        ResultatAction actionApresEtourdissement = combat.executerActionPrincipale(heros.getId(),
                new ActionCombat(ActionType.DEFENDRE, null));
        verifier(actionApresEtourdissement.estReussie(), "L'étourdissement d'un tour doit expirer après le tour empêché.");
    }

    private static void testerJournalInjectable() {
        Participant heros = new ParticipantTest("journal-hero", "Héros journal", 2, EquipeCombat.HEROS);
        Participant creature = new ParticipantTest("journal-creature", "Créature journal", 1, EquipeCombat.CREATURES);
        List<String> journalExterne = new ArrayList<>();
        Combat combat = new Combat(List.of(heros, creature), "partie-123",
                (partieId, message) -> journalExterne.add(partieId + ":" + message));
        combat.configurerAttaque(new SystemeAttaque((nb, faces, bonus) -> faces == 20 ? 15 : nb + bonus), 0, 1, 4, 0);
        combat.initialiserOrdreInitiative(new CalculateurInitiative((nb, faces, bonus) -> bonus + 10));
        combat.executerActionPrincipale(heros.getId(), new ActionCombat(ActionType.ATTAQUER, creature.getId()));
        verifier(journalExterne.stream().allMatch(e -> e.startsWith("partie-123:")), "Le journal doit recevoir l'identifiant de partie.");
        verifier(!journalExterne.isEmpty(), "Le journal injecté doit recevoir les événements du combat.");
    }

    private static void testerDesInjectesDansLesSorts() {
        Heros mageDomaine = new Heros("MerlinTest", Espece.HUMAIN, Classe.MAGE,
                new Caracteristiques(8, 12, 10, 16, 14, 10));
        HerosParticipant mage = new HerosParticipant(mageDomaine);
        CreatureParticipant gobelin = new CreatureParticipant(new Gobelin());
        LanceurDeDes desForces = (nb, faces, bonus) -> faces == 6 ? 2 + bonus : 10 + bonus;
        Combat combat = new Combat(List.of(mage, gobelin), "partie-des", null, desForces);
        combat.initialiserOrdreInitiative(new CalculateurInitiative((nb, faces, bonus) -> bonus >= 0 ? 20 : 1));
        int pvAvant = gobelin.getPointsDeVie();
        ResultatAction resultat = combat.executerActionPrincipale(mage.getId(),
                new ActionCombat(ActionType.SORT, gobelin.getId(), "Projectile magique", List.of(gobelin.getId())));
        int degatsAttendus = 2 + mage.getModificateurIntelligence();
        verifier(resultat.estReussie(), "Le projectile magique doit réussir avec des dés injectés.");
        verifier(gobelin.getPointsDeVie() == pvAvant - degatsAttendus,
                "Le sort doit utiliser le moteur de dés injecté plutôt qu'un générateur aléatoire direct.");
    }

    private static void testerRencontresNonRepetablesApresVictoire() {
        GestionRencontres rencontres = new GestionRencontres();
        verifier(rencontres.creerRencontre(GestionRencontres.PATROUILLE_GOBELINE).size() == 3,
                "La patrouille doit contenir trois gobelins.");
        verifier(rencontres.creerRencontre(GestionRencontres.CAMPEMENT_ORC).size() == 3,
                "Le campement doit contenir deux orcs et un gobelin.");
        verifier(rencontres.creerRencontre(GestionRencontres.ANTRE_DU_TROLL).size() == 1,
                "L'antre doit contenir un troll.");
        rencontres.marquerGagnee(GestionRencontres.PATROUILLE_GOBELINE);
        boolean refusee = false;
        try {
            rencontres.creerRencontre(GestionRencontres.PATROUILLE_GOBELINE);
        } catch (IllegalStateException attendu) {
            refusee = true;
        }
        verifier(refusee, "Une rencontre gagnée ne doit pas pouvoir être recommencée dans la même instance de suivi.");
    }

    private static void verifier(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
