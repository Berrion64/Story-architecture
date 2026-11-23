package epic;

import epic.modele.Arme;
import epic.modele.Armure;
import epic.modele.Caracteristique;
import epic.modele.CategorieEquipement;
import epic.modele.ClasseArmureInvalideException;
import epic.modele.De;
import epic.modele.Partie;
import epic.modele.PotionSoin;
import epic.modele.Rencontre;
import epic.shared.ValeurRequiseException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ObjetsValidesTest {
    private static final De UN_D8 = new De(1, 8, 0);
    private static final Set<CategorieEquipement> EPEE = Set.of(CategorieEquipement.EPEE);

    @Test void uneArmeSansNomOuSansDegatsEstRefusee() {
        assertThrows(ValeurRequiseException.class,
                () -> new Arme("id", "epee", " ", UN_D8, Caracteristique.FORCE, EPEE));
        assertThrows(ValeurRequiseException.class,
                () -> new Arme("id", "epee", "Épée", null, Caracteristique.FORCE, EPEE));
    }

    @Test void uneArmureAvecUneClasseDArmureNulleOuNegativeEstRefusee() {
        assertThrows(ClasseArmureInvalideException.class,
                () -> new Armure("id", "cuir", "Cuir", 0, true, Set.of(CategorieEquipement.ARMURE_LEGERE)));
    }

    @Test void unePotionSansSoinEstRefusee() {
        assertThrows(ValeurRequiseException.class, () -> new PotionSoin("id", "potion", "Potion", null));
    }

    @Test void uneRencontreSansIdentifiantEstRefusee() {
        assertThrows(ValeurRequiseException.class, () -> new Rencontre(null, "Antre", 300, List.of()));
    }

    @Test void unePartieSansGroupeEstRefusee() {
        assertThrows(ValeurRequiseException.class, () -> new Partie("p1", null));
    }
}
