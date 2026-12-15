package rpg.effet;

public class Etourdi extends EffetTemporaire {

    public Etourdi() {
        super(1);
    }

    @Override
    public boolean empecheAction() {
        return true;
    }
}
