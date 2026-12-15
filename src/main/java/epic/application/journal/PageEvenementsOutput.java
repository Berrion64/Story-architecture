package epic.application.journal;

import java.util.List;

public record PageEvenementsOutput(List<EvenementOutput> elements, int page, int taille, int totalElements,
                                   int totalPages) {}
