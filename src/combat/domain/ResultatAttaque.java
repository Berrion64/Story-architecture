package combat.domain;

public class ResultatAttaque extends ResultatAction {

    private final boolean critique;
    private final int resultatDe;
    private final int totalAttaque;

    public ResultatAttaque(boolean reussie, boolean critique, int resultatDe, int totalAttaque, int degats, String message) {

        super(reussie, message, degats);

        this.critique = critique;
        this.resultatDe = resultatDe;
        this.totalAttaque = totalAttaque;
    }

    public boolean estCritique() {
        return critique;
    }

    public int getResultatDe() {
        return resultatDe;
    }

    public int getTotalAttaque() {
        return totalAttaque;
    }

    public int getDegats() {
        return getValeur();
    }
}
