package combat.domain;

public final class DesAleatoires implements LanceurDeDes {
    private final combat.domain.des.DesAleatoires delegate = new combat.domain.des.DesAleatoires();

    @Override
    public int roll(int nb, int faces, int bonus) {
        return delegate.roll(nb, faces, bonus);
    }
}
