package epic.domain.partie;

import java.util.Optional;

public interface DepotParties {
    Optional<Partie> trouverPartie(String partieId);

    Optional<Partie> trouverPartieDuHeros(String herosId);

    default Partie obtenirPartie(String partieId) {
        return trouverPartie(partieId).orElseThrow(() -> new PartieIntrouvableException(partieId));
    }

    Partie sauver(Partie partie);
}
