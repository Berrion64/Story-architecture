package epic.domain.heros;

import epic.domain.des.Des;

public record De(int nb, int faces, int bonus) {
    private static final int NB_MINIMUM = 1;
    private static final int FACES_MINIMUM = 2;

    public De {
        if (nb < NB_MINIMUM || faces < FACES_MINIMUM) {
            throw new DeInvalideException(nb, faces);
        }
    }

    public Des.ResultatDe lancer(Des des) {
        return des.roll(nb, faces, bonus);
    }

    public String notation() {
        return nb + "d" + faces + formaterBonus();
    }

    private String formaterBonus() {
        if (bonus == 0) return "";
        return bonus > 0 ? "+" + bonus : String.valueOf(bonus);
    }
}
