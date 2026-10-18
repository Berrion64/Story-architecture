package combat.domain;

import java.util.List;


public interface ParticipantAvecInventaire extends Participant {
    String getClassePersonnage();
    List<ObjetInventaire> getInventaire();

    default void ajouterObjetInventaire(ObjetInventaire objet) {
        getInventaire().add(objet);
    }

    default boolean retirerObjetInventaire(ObjetInventaire objet) {
        return getInventaire().remove(objet);
    }

    @Override
    default int getClasseArmure() {
        String idArmure = getArmureEquipeeId();
        if (idArmure == null) return 10;
        return getInventaire().stream()
                .filter(o -> o.getId().equals(idArmure) && o.getType() == TypeObjet.ARMURE)
                .mapToInt(ObjetInventaire::getClasseArmure)
                .findFirst().orElse(10);
    }
    String getArmeEquipeeId();
    void setArmeEquipeeId(String id);
    String getArmureEquipeeId();
    void setArmureEquipeeId(String id);
    int getPointsDeVieMax();
    void recevoirSoins(int soins);
}
