package combat.domain;

import epic.domain.heros.Armure;
import epic.domain.heros.Inventaire;
import epic.domain.heros.Objet;
import epic.infrastructure.CatalogueMemoire;

import java.util.List;

public final class GestionInventaire {

    public static final int MAX_INVENTAIRE =
            Inventaire.CAPACITE_MAX;

    private static final CatalogueMemoire catalogue =
            CatalogueMemoire.parDefaut();

    private GestionInventaire() {}

    public static Objet ajouter(
            ParticipantAvecInventaire participant,
            String cle
    ) {
        Objet objet = catalogue.creer(cle);
        participant.ajouterObjetInventaire(objet);
        return objet;
    }

    public static List<Objet> consulter(
            ParticipantAvecInventaire participant
    ) {
        return List.copyOf(participant.getInventaire());
    }

    public static Objet retirer(
            ParticipantAvecInventaire participant,
            String objetId
    ) {
        Objet objet = trouver(participant, objetId);
        retirer(participant, objet);
        return objet;
    }

    public static Objet equiperArmure(
            ParticipantAvecInventaire participant,
            String objetId
    ) {
        Objet objet = trouver(participant, objetId);

        if (!(objet instanceof Armure armure)) {
            throw new IllegalArgumentException(
                    "L'objet doit être une armure."
            );
        }

        participant.setArmureEquipeeId(armure.id());

        return armure;
    }

    static Objet trouver(
            ParticipantAvecInventaire participant,
            String id
    ) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                    "L'identifiant de l'objet est obligatoire."
            );
        }

        return participant.getInventaire().stream()
                .filter(objet -> objet.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Objet absent de l'inventaire : " + id
                ));
    }

    static void retirer(
            ParticipantAvecInventaire participant,
            Objet objet
    ) {
        participant.retirerObjetInventaire(objet);
    }
}