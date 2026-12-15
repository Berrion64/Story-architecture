package combat.domain.des;

@FunctionalInterface
public interface LanceurDeDes {
    int roll(int nb, int faces, int bonus);
}
