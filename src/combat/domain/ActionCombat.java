package combat.domain;

import java.util.List;

public class ActionCombat {

    private final ActionType type;
    private final String cibleId;
    private final String nomSort;
    private final List<String> ciblesIds;

    public ActionCombat(ActionType type, String cibleId) {
        this(type, cibleId, null, cibleId == null ? List.of() : List.of(cibleId));
    }

    public ActionCombat(ActionType type, String cibleId, String nomSort, List<String> ciblesIds) {
        if (type == null) {
            throw new IllegalArgumentException("Le type d'action est obligatoire.");
        }
        this.type = type;
        this.cibleId = cibleId;
        this.nomSort = nomSort;
        this.ciblesIds = ciblesIds == null ? List.of() : List.copyOf(ciblesIds);
    }

    public ActionType getType() {
        return type;
    }

    public String getCibleId() {
        return cibleId;
    }

    public String getNomSort() {
        return nomSort;
    }

    public List<String> getCiblesIds() {
        return ciblesIds;
    }
}
