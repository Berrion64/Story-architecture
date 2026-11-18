package epic.domaineE;

import epic.modele.Heros;
import epic.modele.Objet;
import epic.modele.Partie;
import epic.modele.Rencontre;
import epic.shared.CodeErreur;
import epic.shared.ErreurJeu;

import java.util.List;

/** Façade du domaine E : ce que le contrôleur (et les tests) appellent. Sans annotation Spring. */
public class ServiceE {
    private final DepotsMemoire depots;

    public ServiceE(DepotsMemoire depots) { this.depots = depots; }

    private Heros heros(String id) {
        Heros h = depots.getHeros(id);
        if (h == null) throw new ErreurJeu(CodeErreur.HEROS_INTROUVABLE, "Héros " + id + " introuvable", 404);
        return h;
    }
    private Partie partie(String id) {
        Partie p = depots.getPartie(id);
        if (p == null) throw new ErreurJeu(CodeErreur.PARTIE_INTROUVABLE, "Partie " + id + " introuvable", 404);
        return p;
    }
    private List<Heros> groupe(Partie p) { return p.getGroupe().stream().map(this::heros).toList(); }

    public Inventaire.Vue consulterInventaire(String herosId) { return Inventaire.consulter(heros(herosId)); }

    public Objet ajouterObjet(String herosId, String cle) {
        if (cle == null || cle.isBlank())
            throw new ErreurJeu(CodeErreur.PARAMETRE_INVALIDE, "Paramètre « cle » requis");
        return Inventaire.ajouterObjetParCle(heros(herosId), cle);
    }

    public Objet retirerObjet(String herosId, String objetId) { return Inventaire.retirerObjet(heros(herosId), objetId); }
    public Objet equiper(String herosId, String objetId) { return Equipement.equiper(heros(herosId), objetId); }
    public Potions.ResultatPotion utiliserPotion(String herosId, String objetId) {
        return Potions.utiliserPotionSoin(heros(herosId), objetId);
    }
    public List<Journal.Evenement> consulterJournal(String partieId) {
        partie(partieId);
        return Journal.getJournal(partieId);
    }
    public List<Repos.EtatRepos> repos(String partieId) {
        Partie p = partie(partieId);
        return Repos.effectuer(p, groupe(p));
    }
    public Recompenses.Resultat recompenses(String partieId, Rencontre rencontre) {
        if (rencontre == null) throw new ErreurJeu(CodeErreur.PARAMETRE_INVALIDE, "Paramètre « rencontre » requis");
        Partie p = partie(partieId);
        return Recompenses.recuperer(p, rencontre, groupe(p));
    }
}
