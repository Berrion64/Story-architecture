package com.rpg.lobby.api.mapper;

import com.rpg.lobby.api.dto.HeroResponse;
import com.rpg.lobby.api.dto.LobbyPlayerResponse;
import com.rpg.lobby.api.dto.LobbyResponse;
import com.rpg.lobby.application.port.PlayerDirectory;
import com.rpg.lobby.domain.EtatLobby;
import com.rpg.lobby.domain.HerosMock;
import com.rpg.lobby.domain.Lobby;

import java.util.List;

public class LobbyResponseMapper {
    private final PlayerDirectory playerDirectory;

    public LobbyResponseMapper(PlayerDirectory playerDirectory) {
        this.playerDirectory = playerDirectory;
    }

    public LobbyResponse toResponse(Lobby lobby) {
        List<LobbyPlayerResponse> players = lobby.getJoueursPresents().stream()
                .map(playerId -> toPlayerResponse(playerId, lobby.getSelectionsParJoueur().get(playerId)))
                .toList();
        return new LobbyResponse(
                lobby.getId(),
                toApiState(lobby.getEtat()),
                lobby.getHostId(),
                players,
                lobby.getNombrePlacesDisponibles()
        );
    }

    private LobbyPlayerResponse toPlayerResponse(String playerId, HerosMock hero) {
        HeroResponse heroResponse = hero == null ? null : new HeroResponse(hero.getId(), hero.getNom());
        return new LobbyPlayerResponse(playerId, playerDirectory.pseudonymePour(playerId), heroResponse);
    }

    private String toApiState(EtatLobby state) {
        return switch (state) {
            case OUVERT -> "OPEN";
            case PARTIE_DEMARREE -> "STARTED";
        };
    }
}
