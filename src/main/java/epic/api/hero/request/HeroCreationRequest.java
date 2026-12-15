package epic.api.hero.request;

public record HeroCreationRequest(
        String name,
        String species,
        String heroClass,
        Abilities abilities
) {
    public record Abilities(
            Integer strength,
            Integer dexterity,
            Integer constitution,
            Integer intelligence,
            Integer wisdom,
            Integer charisma
    ) {
        public boolean hasAllFields() {
            return strength != null
                    && dexterity != null
                    && constitution != null
                    && intelligence != null
                    && wisdom != null
                    && charisma != null;
        }
    }

    public boolean hasAllFields() {
        return name != null
                && species != null
                && heroClass != null
                && abilities != null
                && abilities.hasAllFields();
    }
}
