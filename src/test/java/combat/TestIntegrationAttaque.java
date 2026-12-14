package combat;

import combat.domain.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

public class TestIntegrationAttaque {

    private static void verifier(boolean condition, String message) {
        assertTrue(condition, message);
    }

    @Test
    void testerIntegrationAttaque() {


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




        boolean deuxiemeAttaqueBloquee = false;

        try {
            combat.executerAttaque(gobelin, systeme, 3, 1, 6, 2);
        } catch (IllegalStateException e) {
            deuxiemeAttaqueBloquee = true;
        }

        verifier(deuxiemeAttaqueBloquee, "Une deuxième attaque devait être interdite.");




        combat.passerAuTourSuivant();

        verifier(combat.getParticipantActif().getId().equals("C1"), "Le gobelin devait jouer après le héros.");


    }


    @Test
    void testerVictoireApresAttaque() {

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


    }


    @Test
    void testerDefense() {

        Participant heros = new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);

        Participant gobelin = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros, gobelin));

        combat.initialiserOrdreInitiative(new CalculateurInitiative(new LanceurDeDesTest(15, 12)));

        combat.defendre();

        combat.passerAuTourSuivant();

        SystemeAttaque systeme = new SystemeAttaque(new LanceurDeDesTest(10));

        ResultatAttaque resultat = combat.executerAttaque(heros, systeme, 0, 1, 6, 0);


        if (resultat.estReussie()) {
            throw new AssertionError("L'attaque aurait dû échouer contre la CA augmentée.");
        }

        if (heros.getPointsDeVieActuels() != 20) {
            throw new AssertionError("Le héros ne devait pas perdre de PV.");
        }


    }


    @Test
    void testerExpirationDefense() {
        Participant heros = new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);
        Participant gobelin = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros, gobelin));

        combat.initialiserOrdreInitiative(new CalculateurInitiative(new LanceurDeDesTest(15, 12)));

        combat.defendre();
        combat.passerAuTourSuivant();

        SystemeAttaque systeme = new SystemeAttaque(new LanceurDeDesTest(10, 10, 3));

        ResultatAttaque premiereAttaque = combat.executerAttaque(heros, systeme, 0, 1, 6, 0);

        if (premiereAttaque.estReussie()) {
            throw new AssertionError("La première attaque aurait dû échouer.");
        }

        combat.passerAuTourSuivant();
        combat.passerAuTourSuivant();

        ResultatAttaque deuxiemeAttaque = combat.executerAttaque(heros, systeme, 0, 1, 6, 0);

        if (!deuxiemeAttaque.estReussie()) {
            throw new AssertionError("La deuxième attaque aurait dû toucher après l'expiration.");
        }


    }


    @Test
    void testerParticipantMortNePeutPasAttaquer() {
        ParticipantTest herosMort = new ParticipantTest(
                "H1", "Heros mort", 10, EquipeCombat.HEROS);

        ParticipantTest herosVivant = new ParticipantTest(
                "H2", "Heros vivant", 2, EquipeCombat.HEROS);

        ParticipantTest gobelin = new ParticipantTest(
                "C1", "Gobelin", 1, EquipeCombat.CREATURES);

        herosMort.recevoirDegats(20);

        Combat combat = new Combat(
                List.of(herosMort, herosVivant, gobelin));

        combat.initialiserOrdreInitiative(
                new CalculateurInitiative(
                        new LanceurDeDesTest(20, 15, 10)));

        combat.configurerAttaque(
                new SystemeAttaque(new LanceurDeDesTest(15, 4)),
                0, 1, 6, 0);

        assertEquals(0, herosMort.getPointsDeVieActuels());
        assertEquals(EtatCombat.EN_COURS, combat.getEtat());
        assertEquals("H2", combat.getParticipantActif().getId());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> combat.executerActionPrincipale(
                        "H1", new ActionCombat(ActionType.ATTAQUER, "C1")));

        assertEquals(
                "Ce n'est pas le tour de ce participant.",
                exception.getMessage());

        assertEquals(20, gobelin.getPointsDeVieActuels());

        ResultatAction resultat = combat.executerActionPrincipale(
                "H2", new ActionCombat(ActionType.ATTAQUER, "C1"));

        assertTrue(resultat.estReussie());
        assertEquals(16, gobelin.getPointsDeVieActuels());
    }


    @Test
    void testerUneActionParTour() {
        Participant heros = new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);

        Participant gobelin = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros, gobelin));

        combat.initialiserOrdreInitiative(new CalculateurInitiative(new LanceurDeDesTest(15, 12)));

        SystemeAttaque systeme = new SystemeAttaque(new LanceurDeDesTest(15, 4));


        combat.executerAttaque(gobelin, systeme, 0, 1, 6, 0);


        try {
            combat.executerAttaque(gobelin, systeme, 0, 1, 6, 0);

            throw new AssertionError("Une deuxième action aurait dû être refusée.");

        } catch (IllegalStateException e) {
            if (!e.getMessage().equals("L'action principale a déjà été utilisée ce tour-ci.")) {
                throw e;
            }
        }


    }


    @Test
    void testerAttaqueSurAllieRefusee() {
        Participant heros1 = new ParticipantTest("H1", "Heros 1", 3, EquipeCombat.HEROS);

        Participant heros2 = new ParticipantTest("H2", "Heros 2", 2, EquipeCombat.HEROS);

        Participant gobelin = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros1, heros2, gobelin));

        combat.initialiserOrdreInitiative(new CalculateurInitiative(new LanceurDeDesTest(15, 12, 10)));

        SystemeAttaque systeme = new SystemeAttaque(new LanceurDeDesTest(15));

        try {
            combat.executerAttaque(heros2, systeme, 0, 1, 6, 0);

            throw new AssertionError("Une attaque contre un allié aurait dû être refusée.");

        } catch (IllegalArgumentException e) {
            if (!e.getMessage().equals("La cible doit appartenir à l'équipe adverse.")) {
                throw e;
            }
        }


    }


    @Test
    void testerAttaqueApresFinCombatRefusee() {
        Participant heros = new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);

        Participant gobelin = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros, gobelin));

        combat.initialiserOrdreInitiative(new CalculateurInitiative(new LanceurDeDesTest(15, 12)));

        gobelin.recevoirDegats(20);
        combat.verifierFinCombat();

        if (combat.getEtat() != EtatCombat.TERMINE) {
            throw new AssertionError("Le combat aurait dû être terminé.");
        }

        SystemeAttaque systeme = new SystemeAttaque(new LanceurDeDesTest(15));

        try {
            combat.executerAttaque(gobelin, systeme, 0, 1, 6, 0);

            throw new AssertionError("Une attaque après la fin du combat aurait dû être refusée.");

        } catch (IllegalStateException e) {
            if (!e.getMessage().equals("Le combat est terminé.")) {
                throw e;
            }
        }


    }

    @Test
    void testerPassageAuTourSuivant() {
        Participant heros = new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);

        Participant gobelin = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros, gobelin));

        combat.initialiserOrdreInitiative(new CalculateurInitiative(new LanceurDeDesTest(15, 12)));

        if (!combat.getParticipantActif().getId().equals("H1")) {
            throw new AssertionError("Le héros devrait jouer en premier.");
        }

        combat.passerAuTourSuivant();

        if (!combat.getParticipantActif().getId().equals("C1")) {
            throw new AssertionError("Le gobelin devrait jouer en deuxième.");
        }


    }


    @Test
    void testerParticipantMortIgnore() {
        Participant heros1 = new ParticipantTest("H1", "Heros 1", 3, EquipeCombat.HEROS);

        Participant gobelinMort = new ParticipantTest("C1", "Gobelin mort", 1, EquipeCombat.CREATURES);

        Participant heros2 = new ParticipantTest("H2", "Heros 2", 2, EquipeCombat.HEROS);

        Participant gobelinVivant = new ParticipantTest("C2", "Gobelin vivant", 0, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros1, gobelinMort, heros2, gobelinVivant));

        combat.initialiserOrdreInitiative(new CalculateurInitiative(new LanceurDeDesTest(18, 15, 12, 10)));

        if (!combat.getParticipantActif().getId().equals("H1")) {
            throw new AssertionError("Le héros 1 devrait commencer.");
        }

        gobelinMort.recevoirDegats(20);

        combat.passerAuTourSuivant();

        if (!combat.getParticipantActif().getId().equals("H2")) {
            throw new AssertionError("Le gobelin mort aurait dû être ignoré.");
        }


    }

    @Test
    void testerChangementDeRound() {
        Participant heros1 = new ParticipantTest("H1", "Heros 1", 3, EquipeCombat.HEROS);
        Participant gobelin1 = new ParticipantTest("C1", "Gobelin 1", 1, EquipeCombat.CREATURES);
        Participant heros2 = new ParticipantTest("H2", "Heros 2", 2, EquipeCombat.HEROS);
        Participant gobelin2 = new ParticipantTest("C2", "Gobelin 2", 0, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros1, gobelin1, heros2, gobelin2));

        combat.initialiserOrdreInitiative(new CalculateurInitiative(new LanceurDeDesTest(18, 15, 12, 10)));

        if (combat.getRoundActuel() != 1) {
            throw new AssertionError("Le combat devrait commencer au round 1.");
        }

        combat.passerAuTourSuivant();
        combat.passerAuTourSuivant();
        combat.passerAuTourSuivant();

        if (combat.getRoundActuel() != 1) {
            throw new AssertionError("Le round ne devrait pas encore être terminé.");
        }

        combat.passerAuTourSuivant();

        if (combat.getRoundActuel() != 2) {
            throw new AssertionError("Le round devrait être passé à 2.");
        }


    }


    @Test
    void testerOrdreInitiative() {
        Participant heros1 = new ParticipantTest("H1", "Heros 1", 3, EquipeCombat.HEROS);

        Participant gobelin = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        Participant heros2 = new ParticipantTest("H2", "Heros 2", 2, EquipeCombat.HEROS);

        Participant gobelin2 = new ParticipantTest("C2", "Gobelin 2", 0, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros1, gobelin, heros2, gobelin2));

        combat.initialiserOrdreInitiative(new CalculateurInitiative(new LanceurDeDesTest(18, 15, 12, 10)));

        if (!combat.getParticipantActif().getId().equals("H1")) {
            throw new AssertionError("Le participant avec la meilleure initiative devrait commencer.");
        }

        combat.passerAuTourSuivant();

        if (!combat.getParticipantActif().getId().equals("C1")) {
            throw new AssertionError("Le deuxième participant devrait être le gobelin.");
        }


    }


    @Test
    void testerDoubleInitialisationInitiative() {
        Participant heros = new ParticipantTest("H1", "Heros", 3, EquipeCombat.HEROS);

        Participant gobelin = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros, gobelin));

        CalculateurInitiative calculateur = new CalculateurInitiative(new LanceurDeDesTest(18, 12));

        combat.initialiserOrdreInitiative(calculateur);

        boolean exceptionLevee = false;

        try {
            combat.initialiserOrdreInitiative(calculateur);
        } catch (IllegalStateException e) {
            exceptionLevee = true;
        }

        if (!exceptionLevee) {
            throw new AssertionError("Une deuxième initialisation aurait dû être refusée.");
        }


    }


    @Test
    void testerVictoireDesCreatures() {
        Participant heros = new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);

        Participant gobelin = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros, gobelin));

        combat.initialiserOrdreInitiative(new CalculateurInitiative(new LanceurDeDesTest(10, 18)));

        heros.recevoirDegats(12);

        SystemeAttaque systeme = new SystemeAttaque(new LanceurDeDesTest(15, 6));

        ResultatAttaque resultat = combat.executerAttaque(heros, systeme, 3, 1, 6, 2);

        if (!resultat.estReussie()) {
            throw new AssertionError("Le gobelin devait toucher le héros.");
        }

        if (heros.getPointsDeVieActuels() != 0) {
            throw new AssertionError("Le héros devait être vaincu.");
        }

        if (combat.getEtat() != EtatCombat.TERMINE) {
            throw new AssertionError("Le combat devait être terminé.");
        }

        if (combat.getEquipeGagnante() != EquipeCombat.CREATURES) {
            throw new AssertionError("Les créatures devaient gagner.");
        }


    }


    @Test
    void testerPassageTourApresFinCombatRefuse() {
        Participant heros = new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);

        Participant gobelin = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros, gobelin));

        combat.initialiserOrdreInitiative(new CalculateurInitiative(new LanceurDeDesTest(15, 12)));

        gobelin.recevoirDegats(20);
        combat.verifierFinCombat();

        if (combat.getEtat() != EtatCombat.TERMINE) {
            throw new AssertionError("Le combat aurait dû être terminé.");
        }

        boolean exceptionLevee = false;

        try {
            combat.passerAuTourSuivant();
        } catch (IllegalStateException e) {
            exceptionLevee = true;
        }

        if (!exceptionLevee) {
            throw new AssertionError("Le passage au tour suivant aurait dû être refusé.");
        }


    }


    @Test
    void testerIdentifiantsDupliquesRefuses() {
        Participant heros = new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);

        Participant gobelin = new ParticipantTest("H1", "Gobelin", 1, EquipeCombat.CREATURES);

        boolean exceptionLevee = false;

        try {
            new Combat(List.of(heros, gobelin));
        } catch (IllegalArgumentException e) {
            exceptionLevee = true;
        }

        if (!exceptionLevee) {
            throw new AssertionError("Les identifiants en double auraient dû être refusés.");
        }


    }


    @Test
    void testerOrdreInitiativeInvalideRefuse() {
        Participant heros = new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);

        Participant gobelin = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros, gobelin));

        CalculateurInitiative calculateurInvalide = new CalculateurInitiative(new LanceurDeDesTest(15, 12)) {
            @Override
            public List<Participant> calculerOrdre(List<Participant> participants) {
                return List.of(heros, heros);
            }
        };

        boolean exceptionLevee = false;

        try {
            combat.initialiserOrdreInitiative(calculateurInvalide);
        } catch (IllegalStateException e) {
            exceptionLevee = true;
        }

        if (!exceptionLevee) {
            throw new AssertionError("Un ordre d'initiative contenant un doublon aurait dû être refusé.");
        }


    }

    @Test
    void testerActionPrincipaleDefendre() {
        ParticipantTest heros = new ParticipantTest("H1", "Heros", 5, EquipeCombat.HEROS);

        ParticipantTest monstre = new ParticipantTest("M1", "Monstre", 2, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros, monstre));
        combat.initialiserOrdreInitiative(new CalculateurInitiative(new LanceurDeDesTest(15, 12)));

        Participant actif = combat.getParticipantActif();

        ResultatAction resultat = combat.executerActionPrincipale(actif.getId(), new ActionCombat(ActionType.DEFENDRE, null));

        verifier(resultat.estReussie(), "La défense aurait dû réussir.");


    }

    @Test
    void testerActionPrincipaleAttaquer() {
        ParticipantTest heros = new ParticipantTest("H1", "Héros", 5, EquipeCombat.HEROS);

        ParticipantTest monstre = new ParticipantTest("M1", "Monstre", 2, EquipeCombat.CREATURES);

        LanceurDeDesTest des = new LanceurDeDesTest(15, 4);

        Combat combat = new Combat(List.of(heros, monstre));

        combat.initialiserOrdreInitiative(new CalculateurInitiative(new LanceurDeDesTest(15, 12)));

        combat.configurerAttaque(new SystemeAttaque(des), 5, 1, 6, 0);

        Participant actif = combat.getParticipantActif();

        String cibleId = actif.getId().equals("H1") ? "M1" : "H1";

        ResultatAction resultat = combat.executerActionPrincipale(actif.getId(), new ActionCombat(ActionType.ATTAQUER, cibleId));

        if (!resultat.estReussie()) {
            throw new AssertionError("L'attaque aurait dû réussir avec un résultat de 15.");
        }


    }


    @Test
    void testerUneActionParTourAvecNouvelleMethode() {
        ParticipantTest heros = new ParticipantTest("H1", "Heros", 5, EquipeCombat.HEROS);

        ParticipantTest monstre = new ParticipantTest("M1", "Monstre", 2, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros, monstre));

        combat.initialiserOrdreInitiative(new CalculateurInitiative(new LanceurDeDesTest(15, 12)));

        combat.configurerAttaque(new SystemeAttaque(new LanceurDeDesTest(15, 4)), 5, 1, 6, 0);

        Participant actif = combat.getParticipantActif();

        String cibleId = actif.getId().equals("H1") ? "M1" : "H1";

        ActionCombat action = new ActionCombat(ActionType.ATTAQUER, cibleId);


        ResultatAction resultat = combat.executerActionPrincipale(actif.getId(), action);

        verifier(resultat.estReussie(), "La première attaque devait réussir.");

        boolean deuxiemeActionBloquee = false;

        try {
            combat.executerActionPrincipale(actif.getId(), action);
        } catch (IllegalStateException e) {
            deuxiemeActionBloquee = true;
        }

        verifier(deuxiemeActionBloquee, "Une deuxième action devait être interdite.");


    }


    @Test
    void testerParticipantMortBloqueNouvelleAction() {
        ParticipantTest heros = new ParticipantTest(
                "H1", "Heros", 5, EquipeCombat.HEROS);

        ParticipantTest allie = new ParticipantTest(
                "H2", "Allie", 3, EquipeCombat.HEROS);

        ParticipantTest monstre = new ParticipantTest(
                "M1", "Monstre", 2, EquipeCombat.CREATURES);

        Combat combat = new Combat(
                List.of(heros, allie, monstre));

        combat.initialiserOrdreInitiative(
                new CalculateurInitiative(
                        new LanceurDeDesTest(20, 15, 10)));

        assertEquals("H1", combat.getParticipantActif().getId());

        heros.recevoirDegats(20);
        combat.verifierFinCombat();

        combat.configurerAttaque(
                new SystemeAttaque(new LanceurDeDesTest(15, 4)),
                5, 1, 6, 0);

        assertEquals(0, heros.getPointsDeVieActuels());
        assertEquals(EtatCombat.EN_COURS, combat.getEtat());
        assertEquals("H1", combat.getParticipantActif().getId());

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> combat.executerActionPrincipale(
                        "H1", new ActionCombat(ActionType.ATTAQUER, "M1")));

        assertEquals(
                "L'attaquant ne peut plus combattre.",
                exception.getMessage());

        assertEquals(20, monstre.getPointsDeVieActuels());
    }


    @Test
    void testerAttaqueInvalideNeConsommePasAction() {
        ParticipantTest heros = new ParticipantTest("H1", "Heros", 5, EquipeCombat.HEROS);

        ParticipantTest allie = new ParticipantTest("H2", "Allie", 3, EquipeCombat.HEROS);

        ParticipantTest monstre = new ParticipantTest("M1", "Monstre", 2, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros, allie, monstre));

        combat.initialiserOrdreInitiative(new CalculateurInitiative(new LanceurDeDesTest(20, 10, 5)));

        combat.configurerAttaque(new SystemeAttaque(new LanceurDeDesTest(15, 4)), 5, 1, 6, 0);

        boolean attaqueAllieRefusee = false;

        try {
            combat.executerActionPrincipale("H1", new ActionCombat(ActionType.ATTAQUER, "H2"));
        } catch (IllegalArgumentException e) {
            attaqueAllieRefusee = true;
        }

        verifier(attaqueAllieRefusee, "Le moteur aurait dû refuser une attaque contre un allié.");

        ResultatAction resultat = combat.executerActionPrincipale("H1", new ActionCombat(ActionType.ATTAQUER, "M1"));

        verifier(resultat.estReussie(), "Le héros aurait dû pouvoir attaquer le monstre après l'erreur.");

        verifier(monstre.getPointsDeVieActuels() < 20, "Le monstre aurait dû subir des dégâts.");


    }


    @Test
    void testerActionImpossibleApresFinCombat() {
        ParticipantTest heros = new ParticipantTest("H1", "Heros", 5, EquipeCombat.HEROS);

        ParticipantTest monstre = new ParticipantTest("M1", "Monstre", 2, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros, monstre));

        combat.initialiserOrdreInitiative(new CalculateurInitiative(new LanceurDeDesTest(15, 12)));


        combat.configurerAttaque(new SystemeAttaque(new LanceurDeDesTest(20, 6, 6)), 5, 1, 6, 10);

        combat.executerActionPrincipale("H1", new ActionCombat(ActionType.ATTAQUER, "M1"));

        verifier(combat.getEtat() == EtatCombat.TERMINE, "Le combat aurait dû être terminé.");

        boolean actionBloquee = false;

        try {
            combat.executerActionPrincipale("H1", new ActionCombat(ActionType.DEFENDRE, null));
        } catch (IllegalStateException e) {
            actionBloquee = true;
        }

        verifier(actionBloquee, "Une action aurait dû être refusée après la fin du combat.");


    }


    @Test
    void testerEgaliteInitiative() {
        ParticipantTest heros = new ParticipantTest("H1", "Heros", 0, EquipeCombat.HEROS);

        ParticipantTest monstre = new ParticipantTest("M1", "Monstre", 0, EquipeCombat.CREATURES);

        ParticipantTest autreHeros = new ParticipantTest("H2", "Autre heros", 0, EquipeCombat.HEROS);

        List<Participant> participants = List.of(heros, monstre, autreHeros);

        CalculateurInitiative calculateur = new CalculateurInitiative(new LanceurDeDesTest(10, 10, 10));

        List<Participant> ordre = calculateur.calculerOrdre(participants);

        verifier(ordre.get(0).getId().equals("H1") && ordre.get(1).getId().equals("M1") && ordre.get(2).getId().equals("H2"), "Les égalités d'initiative doivent conserver l'ordre initial.");


    }


    @Test
    void testerCycleCompletRound() {
        ParticipantTest a = new ParticipantTest("H1", "Heros 1", 5, EquipeCombat.HEROS);

        ParticipantTest b = new ParticipantTest("M1", "Monstre 1", 3, EquipeCombat.CREATURES);

        ParticipantTest c = new ParticipantTest("H2", "Heros 2", 1, EquipeCombat.HEROS);

        Combat combat = new Combat(List.of(a, b, c));

        combat.initialiserOrdreInitiative(new CalculateurInitiative(new LanceurDeDesTest(15, 10, 5)));

        verifier(combat.getRoundActuel() == 1, "Le combat doit commencer au round 1.");

        String premier = combat.getParticipantActif().getId();

        combat.passerAuTourSuivant();
        String deuxieme = combat.getParticipantActif().getId();

        combat.passerAuTourSuivant();
        String troisieme = combat.getParticipantActif().getId();

        combat.passerAuTourSuivant();
        String retourPremier = combat.getParticipantActif().getId();

        verifier(!premier.equals(deuxieme), "Le premier et le deuxième participant doivent être différents.");

        verifier(!deuxieme.equals(troisieme), "Le deuxième et le troisième participant doivent être différents.");

        verifier(premier.equals(retourPremier), "Le cycle doit revenir au premier participant.");

        verifier(combat.getRoundActuel() == 2, "Le round doit passer à 2 après un cycle complet.");


    }


    @Test
    void testerCoupCritique() {
        Participant heros = new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);

        Participant gobelin = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros, gobelin));

        LanceurDeDes lanceurInitiative = new LanceurDeDesTest(15, 10);

        combat.initialiserOrdreInitiative(new CalculateurInitiative(lanceurInitiative));

        LanceurDeDes lanceurAttaque = new LanceurDeDesTest(20, 4, 5);

        SystemeAttaque systeme = new SystemeAttaque(lanceurAttaque);

        ResultatAttaque resultat = combat.executerAttaque(gobelin, systeme, 3, 1, 6, 2);

        verifier(resultat.estReussie(), "Le coup critique devait réussir.");

        verifier(resultat.estCritique(), "Le résultat devait être reconnu comme critique.");

        verifier(resultat.getDegats() == 11, "Les dégâts critiques devaient être de 11.");

        verifier(gobelin.getPointsDeVieActuels() == 9, "Le gobelin devait avoir 9 PV après le critique.");


    }


    @Test
    void testerEchecAutomatique() {
        Participant heros = new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);

        Participant gobelin = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros, gobelin));

        LanceurDeDes lanceurInitiative = new LanceurDeDesTest(15, 10);

        combat.initialiserOrdreInitiative(new CalculateurInitiative(lanceurInitiative));

        LanceurDeDes lanceurAttaque = new LanceurDeDesTest(1);

        SystemeAttaque systeme = new SystemeAttaque(lanceurAttaque);

        ResultatAttaque resultat = combat.executerAttaque(gobelin, systeme, 100, 1, 6, 2);

        verifier(!resultat.estReussie(), "Un 1 naturel devait faire échouer l'attaque.");

        verifier(!resultat.estCritique(), "Un 1 naturel ne devait pas être un coup critique.");

        verifier(resultat.getDegats() == 0, "Un 1 naturel ne devait infliger aucun dégât.");

        verifier(gobelin.getPointsDeVieActuels() == 20, "Le gobelin devait conserver ses 20 PV.");


    }


    @Test
    void testerDegatsFixesCreature() {
        Participant heros = new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);

        Participant gobelin = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        LanceurDeDes lanceur = new LanceurDeDesTest(15);

        SystemeAttaque systeme = new SystemeAttaque(lanceur);

        ResultatAttaque resultat = systeme.attaquerDegatsFixes(heros, gobelin, 3, 5, 0);

        verifier(resultat.estReussie(), "L'attaque à dégâts fixes devait réussir.");

        verifier(resultat.getDegats() == 5, "L'attaque devait infliger exactement 5 dégâts.");

        verifier(gobelin.getPointsDeVieActuels() == 15, "Le gobelin devait conserver 15 PV.");


    }


    @Test
    void testerAttaqueDegatsFixesDansCombat() {
        Participant heros = new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);

        Participant gobelin = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros, gobelin));

        combat.initialiserOrdreInitiative(new CalculateurInitiative(new LanceurDeDesTest(15, 10)));

        SystemeAttaque systeme = new SystemeAttaque(new LanceurDeDesTest(15));

        ResultatAttaque resultat = combat.executerAttaqueDegatsFixes(gobelin, systeme, 3, 5);

        verifier(resultat.estReussie(), "L'attaque à dégâts fixes devait réussir.");

        verifier(resultat.getDegats() == 5, "L'attaque devait infliger 5 dégâts.");

        verifier(gobelin.getPointsDeVieActuels() == 15, "Le gobelin devait avoir 15 PV.");

        boolean deuxiemeAttaqueBloquee = false;

        try {
            combat.executerAttaqueDegatsFixes(gobelin, systeme, 3, 5);
        } catch (IllegalStateException e) {
            deuxiemeAttaqueBloquee = true;
        }

        verifier(deuxiemeAttaqueBloquee, "Une deuxième attaque devait être interdite.");


    }


    @Test
    void testerActionPrincipaleDegatsFixes() {
        Participant heros = new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);

        Participant gobelin = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros, gobelin));

        combat.initialiserOrdreInitiative(new CalculateurInitiative(new LanceurDeDesTest(15, 10)));

        SystemeAttaque systeme = new SystemeAttaque(new LanceurDeDesTest(15));

        combat.configurerAttaqueDegatsFixes(systeme, 3, 5);

        ResultatAction resultat = combat.executerActionPrincipale("H1", new ActionCombat(ActionType.ATTAQUER, "C1"));

        verifier(resultat.estReussie(), "L'action d'attaque à dégâts fixes devait réussir.");

        verifier(resultat.getValeur() == 5, "L'action devait infliger 5 dégâts.");

        verifier(gobelin.getPointsDeVieActuels() == 15, "Le gobelin devait avoir 15 PV.");


    }


    @Test
    void testerJournalEvenements() {
        Participant heros = new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);

        Participant gobelin = new ParticipantTest("C1", "Gobelin", 1, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros, gobelin));

        combat.initialiserOrdreInitiative(new CalculateurInitiative(new LanceurDeDesTest(15, 10)));

        SystemeAttaque systeme = new SystemeAttaque(new LanceurDeDesTest(15, 6));

        combat.configurerAttaque(systeme, 3, 1, 6, 2);

        combat.executerActionPrincipale("H1", new ActionCombat(ActionType.ATTAQUER, "C1"));

        List<String> evenements = combat.getEvenements();

        verifier(!evenements.isEmpty(), "Le journal devrait contenir un événement.");

        verifier(evenements.get(0).contains("Heros attaque Gobelin"), "Le journal devrait enregistrer l'attaque.");


    }

    @Test
    void testerParticipantActifMort() {
        ParticipantTest heros =
                new ParticipantTest("H1", "Heros", 2, EquipeCombat.HEROS);

        ParticipantTest gobelinMort =
                new ParticipantTest("G1", "Gobelin mort", 10, EquipeCombat.CREATURES);

        ParticipantTest gobelinVivant =
                new ParticipantTest("G2", "Gobelin vivant", 0, EquipeCombat.CREATURES);

        gobelinMort.definirPointsDeVie(0);

        List<Participant> participants =
                List.of(heros, gobelinMort, gobelinVivant);

        LanceurDeDesTest des = new LanceurDeDesTest(10, 15, 12);
        CalculateurInitiative calculateur = new CalculateurInitiative(des);

        Combat combat = new Combat(participants);
        combat.initialiserOrdreInitiative(calculateur);

        verifier(
                combat.getEtat() == EtatCombat.EN_COURS,
                "Le combat devait continuer avec des participants vivants."
        );

        verifier(
                combat.getParticipantActif().getId().equals("H1"),
                "Le participant mort devait être ignoré."
        );


    }


    @Test
    void testerCycleDesTours() {
        ParticipantTest heros =
                new ParticipantTest("H1", "Heros", 3, EquipeCombat.HEROS);

        ParticipantTest gobelin =
                new ParticipantTest("G1", "Gobelin", 1, EquipeCombat.CREATURES);

        ParticipantTest orc =
                new ParticipantTest("G2", "Orc", 0, EquipeCombat.CREATURES);

        Combat combat = new Combat(
                List.of(heros, gobelin, orc)
        );

        CalculateurInitiative calculateur =
                new CalculateurInitiative(
                        new LanceurDeDesTest(15, 12, 10)
                );

        combat.initialiserOrdreInitiative(calculateur);

        verifier(
                combat.getParticipantActif().getId().equals("H1"),
                "Le héros devait commencer."
        );

        combat.passerAuTourSuivant();

        verifier(
                combat.getParticipantActif().getId().equals("G1"),
                "Le gobelin devait jouer après le héros."
        );

        combat.passerAuTourSuivant();

        verifier(
                combat.getParticipantActif().getId().equals("G2"),
                "L'orc devait jouer après le gobelin."
        );


    }


    @Test
    void testerPassageAuRoundSuivant() {
        ParticipantTest heros =
                new ParticipantTest("H1", "Heros", 3, EquipeCombat.HEROS);

        ParticipantTest gobelin =
                new ParticipantTest("G1", "Gobelin", 1, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros, gobelin));

        CalculateurInitiative calculateur =
                new CalculateurInitiative(
                        new LanceurDeDesTest(15, 10)
                );

        combat.initialiserOrdreInitiative(calculateur);

        verifier(
                combat.getRoundActuel() == 1,
                "Le combat devait commencer au round 1."
        );

        combat.passerAuTourSuivant();

        verifier(
                combat.getParticipantActif().getId().equals("G1"),
                "Le gobelin devait jouer après le héros."
        );

        verifier(
                combat.getRoundActuel() == 1,
                "Le round devait rester à 1."
        );

        combat.passerAuTourSuivant();

        verifier(
                combat.getParticipantActif().getId().equals("H1"),
                "Le héros devait recommencer après le dernier participant."
        );

        verifier(
                combat.getRoundActuel() == 2,
                "Le round devait passer à 2."
        );


    }

    @Test
    void testerParticipantMortPendantLeCycle() {
        ParticipantTest heros =
                new ParticipantTest("H1", "Heros", 3, EquipeCombat.HEROS);

        ParticipantTest gobelin =
                new ParticipantTest("G1", "Gobelin", 2, EquipeCombat.CREATURES);

        ParticipantTest orc =
                new ParticipantTest("G2", "Orc", 1, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros, gobelin, orc));

        CalculateurInitiative calculateur =
                new CalculateurInitiative(
                        new LanceurDeDesTest(15, 12, 10)
                );

        combat.initialiserOrdreInitiative(calculateur);

        verifier(
                combat.getParticipantActif().getId().equals("H1"),
                "Le héros devait commencer."
        );

        gobelin.definirPointsDeVie(0);

        combat.passerAuTourSuivant();

        verifier(
                combat.getParticipantActif().getId().equals("G2"),
                "Le gobelin mort devait être ignoré et l'orc devait jouer."
        );


    }


    @Test
    void testerParticipantMortActifPuisPasserAuSuivant() {
        ParticipantTest heros =
                new ParticipantTest("H1", "Heros", 5, EquipeCombat.HEROS);

        ParticipantTest autreHeros =
                new ParticipantTest("H2", "Autre heros", 3, EquipeCombat.HEROS);

        ParticipantTest monstre =
                new ParticipantTest("M1", "Monstre", 1, EquipeCombat.CREATURES);

        Combat combat = new Combat(
                List.of(heros, autreHeros, monstre)
        );

        combat.initialiserOrdreInitiative(
                new CalculateurInitiative(
                        new LanceurDeDesTest(20, 15, 10)
                )
        );

        verifier(
                combat.getParticipantActif().getId().equals("H1"),
                "H1 devait commencer."
        );

        // H1 meurt après l'initialisation.
        heros.definirPointsDeVie(0);

        combat.passerAuTourSuivant();

        verifier(
                combat.getParticipantActif().getId().equals("H2"),
                "H2 devait jouer après le héros mort."
        );


    }




}
