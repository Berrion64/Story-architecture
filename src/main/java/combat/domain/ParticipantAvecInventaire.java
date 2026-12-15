package combat.domain;

import epic.domain.heros.Objet;

import java.util.List;

public interface ParticipantAvecInventaire extends Participant {

    String getClassePersonnage();

    List<Objet> getInventaire();

    void ajouterObjetInventaire(Objet objet);

    boolean retirerObjetInventaire(Objet objet);

    String getArmeEquipeeId();

    void setArmeEquipeeId(String id);

    String getArmureEquipeeId();

    void setArmureEquipeeId(String id);

    int getPointsDeVieMax();

    void recevoirSoins(int soins);
}