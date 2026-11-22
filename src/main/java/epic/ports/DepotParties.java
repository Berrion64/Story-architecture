package epic.ports;

import epic.modele.Partie;
import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

import java.util.Optional;

/** Ce que E attend du dépôt des parties de B. En attendant, {@code mock.DepotsMemoire}. */
public interface DepotParties {

    Optional<Partie> trouverPartie(String partieId);

    /** La partie dont le groupe contient ce héros (vide si le héros n'est dans aucune partie). */
    Optional<Partie> trouverPartieDuHeros(String herosId);

    default Partie obtenirPartie(String partieId) {
        return trouverPartie(partieId).orElseThrow(() ->
                new ErreurJeu(CodeErreur.PARTIE_INTROUVABLE, "Partie " + partieId + " introuvable"));
    }
}
