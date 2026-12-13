package epic.domain.hero.resource;

// TODO(D, E) : Harmoniser ce type avec les points de magie évolutifs utilisés pour les sorts et le repos.
public record MagicPoints(int current, int max) {

    public MagicPoints {
        if (max < 0 || current < 0 || current > max) {
            throw new IllegalArgumentException("Invalid magic points");
        }
    }

    public static MagicPoints full(int max) {
        return new MagicPoints(max, max);
    }
}
