package epic.api.rencontre;

import epic.application.rencontre.RencontreOutput;

final class RencontreMapper {

    private RencontreMapper() {
    }

    static RencontreResponse convertir(
            RencontreOutput output
    ) {
        return new RencontreResponse(
                output.id(),
                output.name(),
                output.completed(),
                output.available(),
                output.experience(),
                output.creatures()
                        .stream()
                        .map(RencontreMapper::convertirCreature)
                        .toList()
        );
    }

    private static RencontreResponse.CreatureResponse
    convertirCreature(
            RencontreOutput.CreatureOutput creature
    ) {
        return new RencontreResponse.CreatureResponse(
                creature.name(),
                creature.hitPoints(),
                creature.armorClass(),
                creature.initiative(),
                creature.experience()
        );
    }
}