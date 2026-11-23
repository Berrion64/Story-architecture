package epic;

import epic.domain.heros.Caracteristique;
import epic.domain.heros.CaracteristiqueInvalideException;
import epic.domain.heros.Caracteristiques;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CaracteristiquesTest {

    private static Map<Caracteristique, Integer> toutesA(int valeur) {
        Map<Caracteristique, Integer> valeurs = new EnumMap<>(Caracteristique.class);
        for (Caracteristique caracteristique : Caracteristique.values()) {
            valeurs.put(caracteristique, valeur);
        }
        return valeurs;
    }

    @ParameterizedTest
    @CsvSource({"3,-4", "4,-3", "5,-3", "8,-1", "9,-1", "10,0", "11,0", "12,1", "14,2", "16,3", "18,4", "19,4", "20,5"})
    void leModificateurSuitLaTableDuPdf(int valeur, int modificateurAttendu) {
        Caracteristiques caracteristiques = new Caracteristiques(toutesA(valeur));

        assertEquals(modificateurAttendu, caracteristiques.modificateur(Caracteristique.FORCE));
    }

    @Test void uneCaracteristiqueNePeutPasDepasser20() {
        Map<Caracteristique, Integer> valeurs = toutesA(10);
        valeurs.put(Caracteristique.FORCE, 21);

        assertThrows(CaracteristiqueInvalideException.class, () -> new Caracteristiques(valeurs));
    }

    @Test void lesSixCaracteristiquesSontObligatoires() {
        Map<Caracteristique, Integer> valeurs = toutesA(10);
        valeurs.remove(Caracteristique.CHARISME);

        assertThrows(CaracteristiqueInvalideException.class, () -> new Caracteristiques(valeurs));
    }

    @Test void deuxEnsemblesIdentiquesSontEgaux() {
        assertEquals(new Caracteristiques(toutesA(12)), new Caracteristiques(toutesA(12)));
    }
}
