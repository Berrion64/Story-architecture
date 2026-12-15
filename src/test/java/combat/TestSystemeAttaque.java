package combat;

import combat.domain.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestSystemeAttaque {

    @Test
    void testerAttaqueReussie() {
        Participant heros = new ParticipantTest(
                "H1", "Heros", 2, EquipeCombat.HEROS);
        Participant creature = new ParticipantTest(
                "C1", "Gobelin", 1, EquipeCombat.CREATURES);

        SystemeAttaque systeme = new SystemeAttaque(
                new LanceurDeDesTest(15, 6));

        ResultatAttaque resultat =
                systeme.attaquer(heros, creature, 3, 1, 6, 2);

        assertTrue(resultat.estReussie());
        assertEquals(8, resultat.getDegats());
        assertEquals(12, creature.getPointsDeVieActuels());
    }

    @Test
    void attaqueAllieAutoriseeUniquementAvecOptionH9() {
        Participant herosA = new ParticipantTest("H1", "Heros A", 2, EquipeCombat.HEROS);
        Participant herosB = new ParticipantTest("H2", "Heros B", 2, EquipeCombat.HEROS);
        SystemeAttaque systeme = new SystemeAttaque(new LanceurDeDesTest(20, 2, 2));

        assertThrows(IllegalArgumentException.class,
                () -> systeme.attaquer(herosA, herosB, 3, 1, 6, 0));

        ResultatAttaque resultat = systeme.attaquer(
                herosA, herosB, 3, 1, 6, 0, 0, true);

        assertTrue(resultat.estReussie());
        assertEquals(16, herosB.getPointsDeVieActuels());
    }

    @Test
    void testerAttaqueRatee() {
        Participant heros = new ParticipantTest(
                "H1", "Heros", 2, EquipeCombat.HEROS);
        Participant creature = new ParticipantTest(
                "C1", "Gobelin", 1, EquipeCombat.CREATURES);

        SystemeAttaque systeme = new SystemeAttaque(
                new LanceurDeDesTest(5));

        ResultatAttaque resultat =
                systeme.attaquer(heros, creature, 0, 1, 6, 2);

        assertFalse(resultat.estReussie());
        assertEquals(0, resultat.getDegats());
        assertEquals(20, creature.getPointsDeVieActuels());
    }

    @Test
    void testerEchecNaturel() {
        Participant heros = new ParticipantTest(
                "H1", "Heros", 2, EquipeCombat.HEROS);
        Participant creature = new ParticipantTest(
                "C1", "Gobelin", 1, EquipeCombat.CREATURES);

        SystemeAttaque systeme = new SystemeAttaque(
                new LanceurDeDesTest(1));

        ResultatAttaque resultat =
                systeme.attaquer(heros, creature, 10, 1, 6, 2);

        assertFalse(resultat.estReussie());
        assertEquals(0, resultat.getDegats());
        assertEquals(20, creature.getPointsDeVieActuels());
    }

    @Test
    void testerCoupCritique() {
        Participant heros = new ParticipantTest(
                "H1", "Heros", 2, EquipeCombat.HEROS);
        Participant creature = new ParticipantTest(
                "C1", "Gobelin", 1, EquipeCombat.CREATURES);

        SystemeAttaque systeme = new SystemeAttaque(
                new LanceurDeDesTest(20, 4, 5));

        ResultatAttaque resultat =
                systeme.attaquer(heros, creature, 3, 1, 8, 3);

        assertTrue(resultat.estReussie());
        assertTrue(resultat.estCritique());
        assertEquals(12, resultat.getDegats());
        assertEquals(8, creature.getPointsDeVieActuels());
    }

    @Test
    void testerFinCombat() {
        Participant heros = new ParticipantTest(
                "H1", "Heros", 2, EquipeCombat.HEROS);
        Participant creature = new ParticipantTest(
                "C1", "Gobelin", 1, EquipeCombat.CREATURES);

        Combat combat = new Combat(List.of(heros, creature));

        creature.recevoirDegats(20);
        combat.verifierFinCombat();

        assertEquals(EtatCombat.TERMINE, combat.getEtat());
        assertEquals(EquipeCombat.HEROS, combat.getEquipeGagnante());
    }
}