package epic.modele;

import epic.shared.Des;

public record PotionSoin(String id, String cle, String nom, De soin) implements Objet {

    public int tirerSoin(Des des) {
        return soin.lancer(des).total();
    }

    @Override public TypeObjet type() { return TypeObjet.POTION; }

    @Override public String description() { return "Soigne " + soin.notation() + " PV"; }
}
