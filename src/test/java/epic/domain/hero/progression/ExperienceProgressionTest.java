package epic.domain.hero.progression;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExperienceProgressionTest {

    @Test
    void verifiesLevelThresholdsAndLevelFiveCap() {
        System.out.println("[ExperienceProgressionTest] 1. Verification des seuils de niveaux (1 a 5)");
        assertEquals(1, ExperienceProgression.levelForExperience(0));
        assertEquals(1, ExperienceProgression.levelForExperience(299));
        assertEquals(2, ExperienceProgression.levelForExperience(300));
        assertEquals(2, ExperienceProgression.levelForExperience(899));
        assertEquals(3, ExperienceProgression.levelForExperience(900));
        assertEquals(3, ExperienceProgression.levelForExperience(2699));
        assertEquals(4, ExperienceProgression.levelForExperience(2700));
        assertEquals(4, ExperienceProgression.levelForExperience(6499));
        assertEquals(5, ExperienceProgression.levelForExperience(6500));
        System.out.println("[ExperienceProgressionTest]    -> OK: seuils 300, 900, 2700, 6500 valides");

        System.out.println("[ExperienceProgressionTest] 2. Accumulation d'XP au-dela du niveau 5");
        var atMax = new ExperienceProgression(5, 6500).addExperience(300);
        assertEquals(5, atMax.updated().level());
        assertEquals(6800, atMax.updated().experience());
        assertEquals(0, atMax.levelsGained());
        System.out.println("[ExperienceProgressionTest]    -> OK: niveau bloque a 5, XP accumulee = 6800");

        System.out.println("[ExperienceProgressionTest] 3. Rejet des valeurs negatives");
        assertThrows(IllegalArgumentException.class, () -> ExperienceProgression.levelForExperience(-1));
        assertThrows(IllegalArgumentException.class, () -> ExperienceProgression.initial().addExperience(-10));
        System.out.println("[ExperienceProgressionTest]    -> OK: IllegalArgumentException levee");
    }
}
