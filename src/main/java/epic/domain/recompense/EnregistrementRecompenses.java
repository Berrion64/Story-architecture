package epic.domain.recompense;

import epic.domain.heros.CatalogueObjets;
import epic.domain.heros.Objet;
import epic.domain.partie.Rencontre;

import java.util.List;

public class EnregistrementRecompenses {
    private final CatalogueObjets catalogue;
    private final RegistreRecompenses registre;

    public EnregistrementRecompenses(CatalogueObjets catalogue, RegistreRecompenses registre) {
        this.catalogue = catalogue;
        this.registre = registre;
    }

    public List<ButinEnAttente> enregistrer(String partieId, Rencontre rencontre) {
        exigerNonRecuperee(partieId, rencontre);
        List<Objet> objets = rencontre.butin().stream().map(catalogue::creer).toList();
        return registre.enregistrerSiNouvelle(partieId, rencontre.id(), objets)
                .orElseThrow(() -> new RecompenseDejaRecupereeException(rencontre.nom()));
    }

    private void exigerNonRecuperee(String partieId, Rencontre rencontre) {
        if (registre.estRecuperee(partieId, rencontre.id())) {
            throw new RecompenseDejaRecupereeException(rencontre.nom());
        }
    }
}
