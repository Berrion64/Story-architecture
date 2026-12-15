package combat;

import combat.domain.*;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestCombat {

    @Test
    void testerOrdreInitiative() {
        Participant a = new ParticipantTest(
                "1", "Heros A", 3, EquipeCombat.HEROS);
        Participant b = new ParticipantTest(
                "2", "Creature B", 2, EquipeCombat.CREATURES);
        Participant c = new ParticipantTest(
                "3", "Heros C", 4, EquipeCombat.HEROS);

        List<Participant> participants = List.of(a, b, c);

        CalculateurInitiative calculateur =
                new CalculateurInitiative(
                        new LanceurDeDesTest(15, 12, 8));

        List<Participant> ordre =
                calculateur.calculerOrdre(participants);

        assertEquals(List.of(a, b, c), ordre);
    }

    @Test
    void testerVictoireDesHeros() {
        Participant a = new ParticipantTest(
                "1", "Heros A", 3, EquipeCombat.HEROS);
        Participant b = new ParticipantTest(
                "2", "Creature B", 2, EquipeCombat.CREATURES);
        Participant c = new ParticipantTest(
                "3", "Heros C", 4, EquipeCombat.HEROS);

        Combat combat = new Combat(List.of(a, b, c));

        b.recevoirDegats(20);
        combat.verifierFinCombat();

        assertEquals(EtatCombat.TERMINE, combat.getEtat());
        assertEquals(EquipeCombat.HEROS, combat.getEquipeGagnante());
    }

    @Test
    void testerPassageDesTours() {
        Participant d = new ParticipantTest(
                "4", "Heros D", 3, EquipeCombat.HEROS);
        Participant e = new ParticipantTest(
                "5", "Creature E", 2, EquipeCombat.CREATURES);
        Participant f = new ParticipantTest(
                "6", "Heros F", 4, EquipeCombat.HEROS);

        Combat combat = new Combat(List.of(d, e, f));

        CalculateurInitiative calculateur =
                new CalculateurInitiative(
                        new LanceurDeDesTest(15, 12, 8));

        combat.initialiserOrdreInitiative(calculateur);

        assertEquals(1, combat.getRoundActuel());
        assertEquals("4", combat.getParticipantActif().getId());

        combat.passerAuTourSuivant();

        assertEquals("5", combat.getParticipantActif().getId());

        combat.passerAuTourSuivant();

        assertEquals("6", combat.getParticipantActif().getId());
        assertEquals(1, combat.getRoundActuel());

        combat.passerAuTourSuivant();

        assertEquals("4", combat.getParticipantActif().getId());
        assertEquals(2, combat.getRoundActuel());
    }
}