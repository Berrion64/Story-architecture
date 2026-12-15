package epic.domain.heros;

import epic.domain.des.Des;
import epic.domain.erreur.Exiger;

public record PotionSoin(String id, String cle, String nom, De soin) implements Objet {

    public PotionSoin {
        Exiger.texte(id, "id");
        Exiger.texte(cle, "cle");
        Exiger.texte(nom, "nom");
        Exiger.present(soin, "soin");
    }

    public int tirerSoin(Des des) {
        return soin.lancer(des).total();
    }

    @Override public TypeObjet type() { return TypeObjet.POTION; }

    @Override public String description() { return "Soigne " + soin.notation() + " PV"; }
}
