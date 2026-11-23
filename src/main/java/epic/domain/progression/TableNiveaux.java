package epic.domain.progression;

public class TableNiveaux {
    private static final int NIVEAU_INITIAL = 1;

    private final int[] xpRequisParNiveau;

    public TableNiveaux(int... xpRequisParNiveau) {
        exigerTableValide(xpRequisParNiveau);
        this.xpRequisParNiveau = xpRequisParNiveau.clone();
    }

    public static TableNiveaux parDefaut() {
        return new TableNiveaux(0, 300, 900, 2700, 6500);
    }

    public int niveauMax() {
        return xpRequisParNiveau.length;
    }

    public int niveauPour(int xpTotal) {
        int niveau = NIVEAU_INITIAL;
        while (niveau < niveauMax() && xpTotal >= xpRequisParNiveau[niveau]) {
            niveau++;
        }
        return niveau;
    }

    private static void exigerTableValide(int[] xpRequis) {
        if (xpRequis.length == 0 || xpRequis[0] != 0) {
            throw new TableNiveauxInvalideException("le niveau 1 doit exiger 0 XP");
        }
        for (int i = 1; i < xpRequis.length; i++) {
            if (xpRequis[i] <= xpRequis[i - 1]) {
                throw new TableNiveauxInvalideException("les seuils d'XP doivent être strictement croissants");
            }
        }
    }
}
