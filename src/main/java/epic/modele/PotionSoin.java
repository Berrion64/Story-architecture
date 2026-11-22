package epic.modele;

/** Potion de soin (§7 du PDF) : soigne {@code 2d4 + 2} PV (plafonné aux PV max) puis disparaît. */
public record PotionSoin(String id, String cle, String nom, De soin) implements Objet {

    @Override public TypeObjet type() { return TypeObjet.POTION; }

    @Override public String description() { return "Soigne " + soin.notation() + " PV"; }
}
