package combat.domain;

public interface ParticipantAvecEffets {
    void traiterDebutTourEffets();

    void traiterFinTourEffets();

    boolean estEmpecheDAgir();
}
