package epic.shared;

/**
 * Codes d'erreur exposés par l'API (§18 du PDF).
 * Chaque code porte son statut HTTP : le domaine ne manipule donc aucun « nombre magique » HTTP.
 * <ul>
 *   <li>400 : demande mal formée</li>
 *   <li>404 : ressource introuvable</li>
 *   <li>409 : action interdite dans l'état actuel du jeu</li>
 *   <li>422 : demande bien formée mais contraire à une règle du jeu</li>
 * </ul>
 */
public enum CodeErreur {
    HEROS_INTROUVABLE(404),
    PARTIE_INTROUVABLE(404),
    OBJET_INTROUVABLE(404),
    BUTIN_INTROUVABLE(404),

    INVENTAIRE_PLEIN(409),
    ACTION_INTERDITE_EN_COMBAT(409),
    HEROS_HORS_COMBAT(409),
    PARTIE_TERMINEE(409),
    RENCONTRE_NON_REMPORTEE(409),
    RECOMPENSE_DEJA_RECUPEREE(409),

    EQUIPEMENT_INCOMPATIBLE(422),
    HEROS_HORS_GROUPE(422),

    TYPE_OBJET_INVALIDE(400),
    PARAMETRE_INVALIDE(400),
    REQUETE_INVALIDE(400),

    ERREUR_INTERNE(500);

    private final int statutHttp;

    CodeErreur(int statutHttp) { this.statutHttp = statutHttp; }

    public int getStatutHttp() { return statutHttp; }
}
