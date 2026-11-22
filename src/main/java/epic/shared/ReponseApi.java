package epic.shared;

/**
 * Format JSON standard des réponses et des erreurs.
 * Le PDF (§18) laisse la structure JSON libre : si l'équipe change de format, ce fichier est le seul à modifier.
 */
public record ReponseApi<T>(boolean succes, T donnees, Erreur erreur) {

    public record Erreur(String code, String message) {}

    public static <T> ReponseApi<T> ok(T donnees) {
        return new ReponseApi<>(true, donnees, null);
    }

    public static <T> ReponseApi<T> echec(String code, String message) {
        return new ReponseApi<>(false, null, new Erreur(code, message));
    }
}
