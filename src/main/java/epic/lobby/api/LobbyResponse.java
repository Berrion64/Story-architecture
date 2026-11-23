package epic.lobby.api;

import java.util.List;

public record LobbyResponse(String id, String state, String hostId, List<MemberResponse> players, int availableSeats) {}
