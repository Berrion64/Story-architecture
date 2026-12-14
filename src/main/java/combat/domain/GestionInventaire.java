package combat.domain;

import java.util.List;

public final class GestionInventaire {
    public static final int MAX_INVENTAIRE = 10;
    private GestionInventaire() {}

    public static ObjetInventaire ajouter(ParticipantAvecInventaire p, String cle) {
        verifierParticipant(p);
        if (p.getInventaire().size() >= MAX_INVENTAIRE) {
            throw new IllegalStateException("Inventaire plein (maximum " + MAX_INVENTAIRE + ").");
        }
        ObjetInventaire objet = CatalogueObjets.creerObjet(cle);
        p.ajouterObjetInventaire(objet);
        return objet;
    }

    public static List<ObjetInventaire> consulter(ParticipantAvecInventaire p) {
        verifierParticipant(p);
        return List.copyOf(p.getInventaire());
    }

    public static ObjetInventaire retirer(ParticipantAvecInventaire p, String objetId) {
        verifierParticipant(p);
        ObjetInventaire objet = trouver(p, objetId);
        retirer(p, objet);
        return objet;
    }

    public static ObjetInventaire equiperArmure(ParticipantAvecInventaire p, String objetId) {
        verifierParticipant(p);
        ObjetInventaire armure = trouver(p, objetId);
        if (armure.getType() != TypeObjet.ARMURE) {
            throw new IllegalArgumentException("« " + armure.getNom() + " » n'est pas une armure.");
        }
        verifierClasse(p, armure);
        p.setArmureEquipeeId(armure.getId());
        return armure;
    }

    static ObjetInventaire trouver(ParticipantAvecInventaire p, String id) {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("L'identifiant de l'objet est obligatoire.");
        return p.getInventaire().stream().filter(o -> o.getId().equals(id)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Objet absent de l'inventaire : " + id));
    }

    static void retirer(ParticipantAvecInventaire p, ObjetInventaire objet) {
        p.retirerObjetInventaire(objet);
        if (objet.getId().equals(p.getArmeEquipeeId())) p.setArmeEquipeeId(null);
        if (objet.getId().equals(p.getArmureEquipeeId())) p.setArmureEquipeeId(null);
    }

    static void verifierClasse(ParticipantAvecInventaire p, ObjetInventaire objet) {
        if (!objet.getClassesAutorisees().isEmpty()
                && !objet.getClassesAutorisees().contains(p.getClassePersonnage())) {
            throw new IllegalArgumentException(p.getClassePersonnage() + " ne peut pas utiliser « " + objet.getNom() + " ».");
        }
    }

    private static void verifierParticipant(ParticipantAvecInventaire p) {
        if (p == null || p.getInventaire() == null) throw new IllegalArgumentException("Le participant et son inventaire sont obligatoires.");
    }
}
