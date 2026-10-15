package combat.domain;

public class ResultatAttaque {

    private final boolean reussie;
    private final boolean critique;
    private final int resultatDe;
    private final int totalAttaque;
    private final int degats;
    private final String message;

    public ResultatAttaque(boolean reussie, boolean critique, int resultatDe, int totalAttaque, int degats, String message) {

        this.reussie = reussie;
        this.critique = critique;
        this.resultatDe = resultatDe;
        this.totalAttaque = totalAttaque;
        this.degats = degats;
        this.message = message;
    }

    public boolean estReussie() {
        return reussie;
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
        return degats;
    }

    public String getMessage() {
        return message;
    }
}