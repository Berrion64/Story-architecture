package epic.ports;

import epic.modele.Rencontre;

import java.util.Optional;

public interface RencontresRemportees {
    Optional<Rencontre> trouver(String partieId, String rencontreId);
}
