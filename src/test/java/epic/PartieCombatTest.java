package epic;

import combat.domain.Combat;
import combat.domain.EquipeCombat;
import combat.domain.EtatCombat;
import combat.domain.Participant;
import epic.domain.partie.Partie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PartieCombatTest {

    private Partie partie;
    private Participant heros;
    private Participant creature;
    private Combat combat;

    @BeforeEach
    void preparer() {
        partie = new Partie(
                "partie-1",
                List.of("heros-1")
        );

        heros = mock(Participant.class);
        when(heros.getId()).thenReturn("heros-1");
        when(heros.getEquipe()).thenReturn(EquipeCombat.HEROS);
        when(heros.estCapableDeCombattre()).thenReturn(true);

        creature = mock(Participant.class);
        when(creature.getId()).thenReturn("creature-1");
        when(creature.getEquipe()).thenReturn(EquipeCombat.CREATURES);
        when(creature.estCapableDeCombattre()).thenReturn(true);

        combat = new Combat(
                List.of(heros, creature),
                "partie-1",
                null
        );
    }

    @Test
    void partieSansCombat() {
        assertFalse(partie.estEnCombat());
        assertTrue(partie.getCombat().isEmpty());
    }

    @Test
    void partieAvecCombatActif() {
        partie.associerCombat(combat);

        assertTrue(partie.estEnCombat());
        assertSame(combat, partie.getCombat().orElseThrow());
    }

    @Test
    void victoireDesHerosTermineLeCombat() {
        partie.associerCombat(combat);

        when(creature.estCapableDeCombattre())
                .thenReturn(false);

        combat.verifierFinCombat();

        assertEquals(EtatCombat.TERMINE, combat.getEtat());
        assertEquals(EquipeCombat.HEROS, combat.getEquipeGagnante());
        assertFalse(partie.estEnCombat());
    }

    @Test
    void victoireDesCreaturesTermineLeCombat() {
        partie.associerCombat(combat);

        when(heros.estCapableDeCombattre())
                .thenReturn(false);

        combat.verifierFinCombat();

        assertEquals(EtatCombat.TERMINE, combat.getEtat());
        assertEquals(EquipeCombat.CREATURES, combat.getEquipeGagnante());
        assertFalse(partie.estEnCombat());
    }

    @Test
    void deuxCombatsSimultanesSontInterdits() {
        partie.associerCombat(combat);

        Combat autreCombat = new Combat(
                List.of(heros, creature),
                "partie-1",
                null
        );

        assertThrows(
                IllegalStateException.class,
                () -> partie.associerCombat(autreCombat)
        );

        assertSame(combat, partie.getCombat().orElseThrow());
    }

    @Test
    void combatDuneAutrePartieEstRefuse() {
        Combat autreCombat = new Combat(
                List.of(heros, creature),
                "partie-2",
                null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> partie.associerCombat(autreCombat)
        );

        assertTrue(partie.getCombat().isEmpty());
    }

    @Test
    void partieTermineeRefuseUnCombat() {
        partie.terminer();

        assertThrows(
                IllegalStateException.class,
                () -> partie.associerCombat(combat)
        );
    }

    @Test
    void combatDejaTermineEstRefuse() {
        when(creature.estCapableDeCombattre())
                .thenReturn(false);

        combat.verifierFinCombat();

        assertThrows(
                IllegalArgumentException.class,
                () -> partie.associerCombat(combat)
        );
    }

    @Test
    void nouveauCombatPossibleApresUneVictoire() {
        partie.associerCombat(combat);

        when(creature.estCapableDeCombattre())
                .thenReturn(false);

        combat.verifierFinCombat();

        when(creature.estCapableDeCombattre())
                .thenReturn(true);

        Combat nouveauCombat = new Combat(
                List.of(heros, creature),
                "partie-1",
                null
        );

        partie.associerCombat(nouveauCombat);

        assertTrue(partie.estEnCombat());
        assertSame(nouveauCombat, partie.getCombat().orElseThrow());
    }

    @Test
    void ancienMecanismeResteCompatible() {
        partie.demarrerCombat("combat-1");

        assertTrue(partie.estEnCombat());

        partie.terminerCombat();

        assertFalse(partie.estEnCombat());
    }

    @Test
    void heroExterieurAuGroupeEstRefuse() {
        when(heros.getId()).thenReturn("heros-exterieur");

        Combat autreCombat = new Combat(
                List.of(heros, creature),
                "partie-1",
                null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> partie.associerCombat(autreCombat)
        );

        assertTrue(partie.getCombat().isEmpty());
    }

    @Test
    void groupeIncompletEstRefuse() {
        Partie autrePartie = new Partie(
                "partie-1",
                List.of("heros-1", "heros-2")
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> autrePartie.associerCombat(combat)
        );
    }

    @Test
    void combatSansCreatureEstRefuse() {
        Combat combatSansCreature = new Combat(
                List.of(heros),
                "partie-1",
                null
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> partie.associerCombat(combatSansCreature)
        );
    }

    @Test
    void ancienMecanismeNePeutPasRemplacerCombatActif() {
        partie.associerCombat(combat);

        assertThrows(
                IllegalStateException.class,
                () -> partie.demarrerCombat("combat-simule")
        );

        assertSame(combat, partie.getCombat().orElseThrow());
        assertTrue(partie.estEnCombat());
    }

    @Test
    void ancienMecanismeNePeutPasTerminerCombatActif() {
        partie.associerCombat(combat);

        assertThrows(
                IllegalStateException.class,
                partie::terminerCombat
        );

        assertTrue(partie.estEnCombat());
    }

    @Test
    void terminerPartiePendantCombatEstInterdit() {
        partie.associerCombat(combat);

        assertThrows(
                IllegalStateException.class,
                partie::terminer
        );

        assertFalse(partie.estTerminee());
        assertTrue(partie.estEnCombat());
    }
}