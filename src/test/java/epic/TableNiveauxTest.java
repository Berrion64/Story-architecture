package epic;

import epic.progression.TableNiveaux;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Table de progression du §15 du PDF : niveau 1 = 0 XP, 2 = 300, 3 = 900, 4 = 2700, 5 = 6500. */
class TableNiveauxTest {
    private final TableNiveaux table = TableNiveaux.parDefaut();

    @Test void niveauxDe1a5() {
        assertEquals(5, table.niveauMax());
    }

    @Test void chaqueSeuilDonneSonNiveau_etLaValeurJusteEnDessousDonneLePrecedent() {
        assertEquals(1, table.niveauPour(0));
        assertEquals(1, table.niveauPour(299));
        assertEquals(2, table.niveauPour(300));
        assertEquals(2, table.niveauPour(899));
        assertEquals(3, table.niveauPour(900));
        assertEquals(3, table.niveauPour(2699));
        assertEquals(4, table.niveauPour(2700));
        assertEquals(4, table.niveauPour(6499));
        assertEquals(5, table.niveauPour(6500));
    }

    @Test void leNiveauEstPlafonneAuMaximum() {
        assertEquals(5, table.niveauPour(1_000_000));
    }

    @Test void ajouterUnNiveauNExigeQueDeLAjouterUneValeur() {
        TableNiveaux avecNiveau6 = new TableNiveaux(0, 300, 900, 2700, 6500, 12000);

        assertEquals(6, avecNiveau6.niveauMax());
        assertEquals(6, avecNiveau6.niveauPour(12000));
    }

    @Test void uneTableInvalideEstRefusee() {
        assertThrows(IllegalArgumentException.class, () -> new TableNiveaux());
        assertThrows(IllegalArgumentException.class, () -> new TableNiveaux(10, 300));
        assertThrows(IllegalArgumentException.class, () -> new TableNiveaux(0, 300, 300));
        assertThrows(IllegalArgumentException.class, () -> new TableNiveaux(0, 300, 200));
    }
}
