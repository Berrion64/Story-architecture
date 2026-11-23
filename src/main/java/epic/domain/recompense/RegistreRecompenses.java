package epic.domain.recompense;

import epic.domain.heros.Objet;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public interface RegistreRecompenses {

    boolean estRecuperee(String partieId, String rencontreId);

    Optional<List<ButinEnAttente>> enregistrerSiNouvelle(String partieId, String rencontreId, List<Objet> objets);

    List<ButinEnAttente> butinEnAttente(String partieId);

    ButinEnAttente attribuer(String partieId, String butinId, Consumer<Objet> destinataire);
}
