package epic.ports;

import epic.modele.Heros;

import java.util.List;
import java.util.Optional;

public interface DepotHeros {
    Optional<Heros> trouverHeros(String herosId);

    default Heros obtenirHeros(String herosId) {
        return trouverHeros(herosId).orElseThrow(() -> new HerosIntrouvableException(herosId));
    }

    default List<Heros> obtenirGroupe(List<String> herosIds) {
        return herosIds.stream().map(this::obtenirHeros).toList();
    }
}
