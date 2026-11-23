package epic.shared;

public record ReponseApi<T>(boolean succes, T donnees, Erreur erreur) {
    public record Erreur(String code, String message) {}

    public static <T> ReponseApi<T> ok(T donnees) {
        return new ReponseApi<>(true, donnees, null);
    }

    public static <T> ReponseApi<T> echec(String code, String message) {
        return new ReponseApi<>(false, null, new Erreur(code, message));
    }
}
