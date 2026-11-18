package epic.domaineE;

import epic.modele.Heros;
import epic.modele.Objet;
import epic.modele.Partie;
import epic.modele.Rencontre;
import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

import java.util.ArrayList;
import java.util.List;

public final class Recompenses {
    public record ButinAttribue(String herosId, Objet objet) {}
    public record Resultat(List<Progression.ResultatXP> xp, List<ButinAttribue> butin) {}

    private Recompenses() {}

    /** ⚠ Hypothèse : XP = xpTotal de la rencontre (somme des créatures, fournie par D). Une seule fois par rencontre. */
    public static Resultat recuperer(Partie partie, Rencontre rencontre, List<Heros> groupe) {
        if (partie.getRencontresRecompensees().contains(rencontre.id())) {
            throw new ErreurJeu(CodeErreur.RECOMPENSE_DEJA_RECUPEREE,
                    "Récompenses de « " + rencontre.nom() + " » déjà récupérées", 409);
        }
        var xp = Progression.distribuerXP(groupe, rencontre.xpTotal(), partie.getId());

        // Butin distribué en round-robin, en sautant les inventaires pleins.
        List<ButinAttribue> butin = new ArrayList<>();
        List<String> cles = rencontre.butin() == null ? List.of() : rencontre.butin();
        for (int i = 0; i < cles.size(); i++) {
            boolean place = false;
            for (int k = 0; k < groupe.size() && !place; k++) {
                Heros h = groupe.get((i + k) % groupe.size());
                try {
                    Objet o = Inventaire.ajouterObjet(h, Catalogue.creerObjet(cles.get(i)));
                    butin.add(new ButinAttribue(h.getId(), o));
                    Journal.logEvenement(partie.getId(), h.getNom() + " reçoit " + o.nom());
                    place = true;
                } catch (ErreurJeu e) {
                    if (e.getCode() != CodeErreur.INVENTAIRE_PLEIN) throw e;
                }
            }
            if (!place) Journal.logEvenement(partie.getId(), "Butin perdu (inventaires pleins) : " + cles.get(i));
        }
        partie.getRencontresRecompensees().add(rencontre.id());
        return new Resultat(xp, butin);
    }
}
