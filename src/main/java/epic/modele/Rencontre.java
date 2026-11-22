package epic.modele;

import java.util.List;

/**
 * Rencontre remportée par le groupe (fournie par D).
 *
 * @param xpTotal somme de l'expérience des créatures de la rencontre (§15 : Gobelin 50, Orc 100, Troll 300)
 * @param butin   clés du catalogue d'objets offerts par la rencontre (peut être vide)
 */
public record Rencontre(String id, String nom, int xpTotal, List<String> butin) {

    public Rencontre {
        if (xpTotal < 0) {
            throw new IllegalArgumentException("L'expérience d'une rencontre ne peut pas être négative");
        }
        butin = butin == null ? List.of() : List.copyOf(butin);
    }
}
