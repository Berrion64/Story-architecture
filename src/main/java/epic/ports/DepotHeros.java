package epic.ports;

import epic.modele.Heros;
import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

import java.util.List;
import java.util.Optional;

/** Ce que E attend du dépôt des héros de A. En attendant, {@code mock.DepotsMemoire}. */
public interface DepotHeros {

    Optional<Heros> trouverHeros(String herosId);

    default Heros obtenirHeros(String herosId) {
        return trouverHeros(herosId).orElseThrow(() ->
                new ErreurJeu(CodeErreur.HEROS_INTROUVABLE, "Héros " + herosId + " introuvable"));
    }

    /** Les héros d'un groupe, dans l'ordre des identifiants fournis. */
    default List<Heros> obtenirGroupe(List<String> herosIds) {
        return herosIds.stream().map(this::obtenirHeros).toList();
    }
}
