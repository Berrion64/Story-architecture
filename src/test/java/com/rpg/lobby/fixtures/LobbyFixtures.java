package com.rpg.lobby.fixtures;

import com.rpg.lobby.domain.HerosMock;
import com.rpg.lobby.domain.Lobby;

public final class LobbyFixtures {
    public static final String LOBBY_ID = "l-12";
    public static final String HOST_ID = "p-7f3a";
    public static final String FIRST_MEMBER_ID = "p-91bc";
    public static final String SECOND_MEMBER_ID = "p-c204";
    public static final String THIRD_MEMBER_ID = "p-d555";
    public static final String OTHER_PLAYER_ID = "p-aaaa";
    public static final int INITIAL_PLAYER_COUNT = 1;

    private LobbyFixtures() {
    }

    public static Lobby aLobbyWithHost() {
        return new Lobby(LOBBY_ID, HOST_ID);
    }

    public static Lobby aLobbyWithFourPlayers() {
        Lobby lobby = aLobbyWithHost();
        lobby.rejoindre(FIRST_MEMBER_ID);
        lobby.rejoindre(SECOND_MEMBER_ID);
        lobby.rejoindre(THIRD_MEMBER_ID);
        return lobby;
    }

    public static HerosMock aHero() {
        return new HerosMock("h-3", "Thorin", 100);
    }
}
