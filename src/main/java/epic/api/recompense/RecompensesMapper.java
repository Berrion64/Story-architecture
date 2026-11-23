package epic.api.recompense;

import epic.api.inventaire.InventaireMapper;
import epic.application.recompense.AttribuerButinCommande;
import epic.application.recompense.ButinOutput;
import epic.application.recompense.ExperienceOutput;
import epic.application.recompense.RecompensesOutput;
import epic.application.recompense.RecupererRecompensesCommande;

final class RecompensesMapper {
    private RecompensesMapper() {}

    static RecupererRecompensesCommande versCommande(String partieId, String rencontreId) {
        return new RecupererRecompensesCommande(partieId, rencontreId);
    }

    static AttribuerButinCommande versCommande(String partieId, String butinId, AttribuerButinRequest requete) {
        return new AttribuerButinCommande(partieId, butinId, requete.herosId());
    }

    static RecompensesResponse versReponse(RecompensesOutput recompenses) {
        return new RecompensesResponse(recompenses.experience().stream().map(RecompensesMapper::versReponse).toList(),
                recompenses.butin().stream().map(RecompensesMapper::versReponse).toList());
    }

    static ButinResponse versReponse(ButinOutput butin) {
        return new ButinResponse(butin.id(), InventaireMapper.versReponse(butin.objet()));
    }

    private static ExperienceResponse versReponse(ExperienceOutput xp) {
        return new ExperienceResponse(xp.herosId(), xp.herosNom(), xp.xpGagne(), xp.ancienNiveau(), xp.nouveauNiveau(),
                xp.niveauxGagnes().stream()
                        .map(gain -> new NiveauGagneResponse(gain.niveau(), gain.pvMaxGagnes()))
                        .toList());
    }
}
