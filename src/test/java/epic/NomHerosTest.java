package epic;

import epic.domain.heros.NomHeros;
import epic.domain.heros.NomHerosInvalideException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NomHerosTest {

    @ParameterizedTest
    @ValueSource(strings = {"Aria", "Thorin", "Eldrin", "Jean Pierre", "Él", "Abcdefghijklmnopqrstuvwxyzabcd"})
    void unNomValideEstAccepte(String nom) {
        assertEquals(nom, new NomHeros(nom).valeur());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"Mage123", "Thorin!", "_Gandalf_", "Player#42", "A", " Aria", "Aria ", "",
            "Abcdefghijklmnopqrstuvwxyzabcde"})
    void unNomInvalideEstRefuse(String nom) {
        assertThrows(NomHerosInvalideException.class, () -> new NomHeros(nom));
    }
}
