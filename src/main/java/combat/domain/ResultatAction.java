package combat.domain;

public class ResultatAction {

    private final boolean reussie;
    private final String message;
    private final int valeur;

    public ResultatAction(boolean reussie, String message, int valeur) {
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Le message est obligatoire.");
        }

        if (valeur < 0) {
            throw new IllegalArgumentException("La valeur ne peut pas être négative.");
        }

        this.reussie = reussie;
        this.message = message;
        this.valeur = valeur;
    }

    public boolean estReussie() {
        return reussie;
    }

    public String getMessage() {
        return message;
    }

    public int getValeur() {
        return valeur;
    }
}
