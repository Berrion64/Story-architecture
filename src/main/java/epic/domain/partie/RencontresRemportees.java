package epic.domain.partie;

import java.util.Optional;

public interface RencontresRemportees {
    Optional<Rencontre> trouver(String partieId, String rencontreId);

    void enregistrerRencontreRemportee(
            String partieId,
            Rencontre rencontre
    );
}
