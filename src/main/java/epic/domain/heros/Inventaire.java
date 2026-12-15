package epic.domain.heros;

import epic.domain.erreur.Exiger;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class Inventaire {
    public static final int CAPACITE_MAX = 10;

    private final List<Objet> objets = new ArrayList<>();
    private Arme armeEquipee;
    private Armure armureEquipee;

    public synchronized void ajouter(Objet objet) {
        Exiger.present(objet, "objet");
        if (estPlein()) {
            throw new InventairePleinException(CAPACITE_MAX);
        }
        objets.add(objet);
    }

    public synchronized Objet trouver(String objetId) {
        return objets.stream()
                .filter(objet -> objet.id().equals(objetId))
                .findFirst()
                .orElseThrow(() -> new ObjetAbsentException(objetId));
    }

    public synchronized Optional<Objet> premierDeCle(String cle) {
        return objets.stream()
                .filter(objet -> objet.cle().equals(cle))
                .findFirst();
    }

    public synchronized Objet retirer(String objetId) {
        Objet objet = trouver(objetId);
        objets.removeIf(autre -> autre.id().equals(objetId));
        desequiperSiEquipe(objetId);
        return objet;
    }

    public synchronized void equiperArme(Arme arme) {
        Objet objet = trouver(arme.id());

        if (!(objet instanceof Arme armePossedee)) {
            throw new IllegalArgumentException(
                    "L'objet doit être une arme."
            );
        }

        armeEquipee = armePossedee;
    }

    public synchronized void equiperArmure(Armure armure) {
        Objet objet = trouver(armure.id());

        if (!(objet instanceof Armure armurePossedee)) {
            throw new IllegalArgumentException(
                    "L'objet doit être une armure."
            );
        }

        armureEquipee = armurePossedee;
    }

    public synchronized void desequiperArme() {
        armeEquipee = null;
    }

    public synchronized void desequiperArmure() {
        armureEquipee = null;
    }

    public synchronized Optional<Arme> armeEquipee() { return Optional.ofNullable(armeEquipee); }

    public synchronized Optional<Armure> armureEquipee() { return Optional.ofNullable(armureEquipee); }

    public synchronized List<Objet> objets() { return List.copyOf(objets); }

    public synchronized int taille() { return objets.size(); }

    public synchronized boolean estPlein() { return objets.size() >= CAPACITE_MAX; }

    private boolean estArmeEquipee(String objetId) {
        return armeEquipee != null && armeEquipee.id().equals(objetId);
    }

    private boolean estArmureEquipee(String objetId) {
        return armureEquipee != null && armureEquipee.id().equals(objetId);
    }

    private void desequiperSiEquipe(String objetId) {
        if (estArmeEquipee(objetId)) armeEquipee = null;
        if (estArmureEquipee(objetId)) armureEquipee = null;
    }
}
