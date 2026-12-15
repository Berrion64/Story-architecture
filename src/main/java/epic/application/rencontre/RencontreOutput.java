package epic.application.rencontre;

import java.util.List;

public record RencontreOutput(
        String id,
        String name,
        boolean completed,
        boolean available,
        int experience,
        List<CreatureOutput> creatures
) {
    public record CreatureOutput(
            String name,
            int hitPoints,
            int armorClass,
            int initiative,
            int experience
    ) {
    }
}