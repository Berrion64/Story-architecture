package com.rpg.lobby.api.dto;

import java.util.List;

public record LobbyResponse(
        String id,
        String state,
        String hostId,
        List<LobbyPlayerResponse> players,
        int availableSeats
) {
}
