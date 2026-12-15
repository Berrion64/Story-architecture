package epic.api.hero.response;

public record ItemUseResponse(String equipmentId, int healed, HitPoints hitPoints) {

    public record HitPoints(int current, int max) {}
}
