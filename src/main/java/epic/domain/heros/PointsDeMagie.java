package epic.domain.heros;

public record PointsDeMagie(int actuels, int max) {
    public PointsDeMagie {
        max = Math.max(0, max);
        actuels = Math.max(0, Math.min(actuels, max));
    }

    public static PointsDeMagie complets(int max) {
        return new PointsDeMagie(max, max);
    }

    public PointsDeMagie depenser(int cout) {
        if (cout > actuels) {
            throw new MagieInsuffisanteException(cout, actuels);
        }
        return new PointsDeMagie(actuels - cout, max);
    }

    public PointsDeMagie restaurer() {
        return complets(max);
    }
}
