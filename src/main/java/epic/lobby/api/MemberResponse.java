package epic.lobby.api;

public record MemberResponse(String playerId, String pseudonym, HeroResponse hero) {}
