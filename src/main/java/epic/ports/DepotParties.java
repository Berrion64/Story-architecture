package epic.ports;

import epic.modele.Partie;

import java.util.Optional;

public interface DepotParties {
    Optional<Partie> trouverPartie(String partieId);

    Optional<Partie> trouverPartieDuHeros(String herosId);

    default Partie obtenirPartie(String partieId) {
        return trouverPartie(partieId).orElseThrow(() -> new PartieIntrouvableException(partieId));
    }
}
