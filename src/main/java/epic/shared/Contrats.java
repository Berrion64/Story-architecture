package epic.shared;

public final class Contrats {
    private Contrats() {}

    public static int getModificateur(int valeur) {
        return Math.floorDiv(valeur - 10, 2);
    }
}
