package epic.ports;

import epic.modele.Rencontre;

import java.util.Optional;

/**
 * Ce que E attend de D : retrouver une rencontre REMPORTÉE dans une partie.
 * C'est le serveur (et non le client) qui connaît l'expérience et le butin d'une rencontre (§1 du PDF :
 * « le serveur constitue la source de vérité »). Vide si la rencontre est inconnue ou pas encore remportée.
 */
public interface RencontresRemportees {

    Optional<Rencontre> trouver(String partieId, String rencontreId);
}
