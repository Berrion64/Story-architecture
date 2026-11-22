package epic.progression;

/**
 * Table de progression (§15 du PDF) : XP TOTAL requis pour atteindre chaque niveau.
 * Première version : niveau 1 = 0, 2 = 300, 3 = 900, 4 = 2700, 5 = 6500. Ajouter un niveau = ajouter une valeur.
 */
public class TableNiveaux {
    private final int[] xpRequisParNiveau;

    /** @param xpRequisParNiveau XP requis du niveau 1, puis du niveau 2, etc. (strictement croissant, débute à 0). */
    public TableNiveaux(int... xpRequisParNiveau) {
        verifier(xpRequisParNiveau);
        this.xpRequisParNiveau = xpRequisParNiveau.clone();
    }

    public static TableNiveaux parDefaut() {
        return new TableNiveaux(0, 300, 900, 2700, 6500);
    }

    public int niveauMax() {
        return xpRequisParNiveau.length;
    }

    /** Niveau correspondant à une expérience totale, plafonné au niveau maximum. */
    public int niveauPour(int xpTotal) {
        int niveau = 1;
        while (niveau < niveauMax() && xpTotal >= xpRequisParNiveau[niveau]) {
            niveau++;
        }
        return niveau;
    }

    private static void verifier(int[] xpRequis) {
        if (xpRequis.length == 0 || xpRequis[0] != 0) {
            throw new IllegalArgumentException("Le niveau 1 doit exiger 0 XP");
        }
        for (int i = 1; i < xpRequis.length; i++) {
            if (xpRequis[i] <= xpRequis[i - 1]) {
                throw new IllegalArgumentException("Les seuils d'XP doivent être strictement croissants");
            }
        }
    }
}
