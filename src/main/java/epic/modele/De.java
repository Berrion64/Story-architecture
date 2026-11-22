package epic.modele;

import epic.shared.Des;

/** Notation de dés du PDF (§13) : {@code 2d4 + 2} = {@code new De(2, 4, 2)}. */
public record De(int nb, int faces, int bonus) {

    public De {
        if (nb < 1 || faces < 2) {
            throw new IllegalArgumentException("Dé invalide : " + nb + "d" + faces);
        }
    }

    /** Lance ces dés avec le module de dés fourni. */
    public Des.ResultatDe lancer(Des des) {
        return des.roll(nb, faces, bonus);
    }

    /** Notation lisible, par exemple « 2d4+2 ». */
    public String notation() {
        return nb + "d" + faces + formaterBonus();
    }

    private String formaterBonus() {
        if (bonus == 0) return "";
        return bonus > 0 ? "+" + bonus : String.valueOf(bonus);
    }
}
