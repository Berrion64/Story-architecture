package rpg.effet;

import rpg.sort.CibleSort;

public abstract class EffetTemporaire {
    private int toursRestants;

    protected EffetTemporaire(int tours) {
        if (tours < 1) {
            throw new IllegalArgumentException(
                    "La durée doit être positive");
        }

        this.toursRestants = tours;
    }

    public int getToursRestants() {
        return toursRestants;
    }

    public boolean estTermine() {
        return toursRestants <= 0;
    }

    public int modifierCA() {
        return 0;
    }

    public boolean empecheAction() {
        return false;
    }

    public void auDebutTour(CibleSort cible) {
        // Aucun effet par défaut.
    }

    public void finTour() {
        if (toursRestants > 0) {
            toursRestants--;
        }
    }
}
