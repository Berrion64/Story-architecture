package combat.domain;

public class ActionCombat {

    private final ActionType type;
    private final String cibleId;

    public ActionCombat(ActionType type, String cibleId) {
        if (type == null) {
            throw new IllegalArgumentException("Le type d'action est obligatoire.");
        }

        this.type = type;
        this.cibleId = cibleId;
    }

    public ActionType getType() {
        return type;
    }

    public String getCibleId() {
        return cibleId;
    }
}
