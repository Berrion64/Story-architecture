package epic.domain.journal;

import java.util.List;

public record Page<T>(List<T> elements, Pagination pagination, int totalElements) {

    public Page {
        elements = List.copyOf(elements);
    }

    public static <T> Page<T> de(List<T> tous, Pagination pagination) {
        int debut = Math.min(pagination.premierIndex(), tous.size());
        int fin = Math.min(debut + pagination.taille(), tous.size());
        return new Page<>(tous.subList(debut, fin), pagination, tous.size());
    }

    public int totalPages() {
        return (totalElements + pagination.taille() - 1) / pagination.taille();
    }
}
