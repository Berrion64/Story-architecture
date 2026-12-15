package epic.api.rencontre;

import java.util.List;

public record RencontreResponse(
        String id,
        String name,
        boolean completed,
        boolean available,
        int experience,
        List<CreatureResponse> creatures
) {
    public record CreatureResponse(
            String name,
            int hitPoints,
            int armorClass,
            int initiative,
            int experience
    ) {
    }
}