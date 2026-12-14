package epic.api.journal;

import java.util.List;

public record PageEvenementsResponse(List<EvenementResponse> elements, int page, int taille, int totalElements,
                                     int totalPages) {}
