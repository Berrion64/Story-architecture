package epic.domain.heros;

public record PointsDeVie(int actuels, int max) {
    private static final int MAX_MINIMUM = 1;

    public PointsDeVie {
        max = Math.max(MAX_MINIMUM, max);
        actuels = Math.max(0, Math.min(actuels, max));
    }

    public static PointsDeVie complets(int max) {
        return new PointsDeVie(max, max);
    }

    public boolean estAZero() {
        return actuels == 0;
    }

    public PointsDeVie soigner(int soin) {
        return new PointsDeVie(actuels + soin, max);
    }

    public PointsDeVie subirDegats(int degats) {
        return new PointsDeVie(actuels - degats, max);
    }

    public PointsDeVie restaurer() {
        return complets(max);
    }

    public PointsDeVie augmenterMax(int gain) {
        return new PointsDeVie(actuels, max + gain);
    }
}
