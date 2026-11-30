package com.rpg.lobby.api.dto;

public record LobbyPlayerResponse(String playerId, String pseudonym, HeroResponse hero) {
}
