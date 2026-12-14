package epic.domain.journal;

public record Pagination(int page, int taille) {
    public static final int TAILLE_MAX = 100;

    public Pagination {
        if (page < 0 || taille < 1 || taille > TAILLE_MAX) {
            throw new PaginationInvalideException(page, taille);
        }
    }

    public int premierIndex() {
        return page * taille;
    }
}
