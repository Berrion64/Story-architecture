package epic.lobby;

import epic.lobby.domain.ActiveGames;
import epic.lobby.domain.GameAlreadyStartedException;
import epic.lobby.domain.HeroInGameException;
import epic.lobby.domain.HeroNotOwnedException;
import epic.lobby.domain.InvalidLobbyException;
import epic.lobby.domain.Lobby;
import epic.lobby.domain.LobbyState;
import epic.lobby.domain.Member;
import epic.lobby.domain.PlayerId;
import epic.lobby.domain.PlayerNotInLobbyException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static epic.lobby.Fixture.ARIA;
import static epic.lobby.Fixture.BRAM;
import static epic.lobby.Fixture.CARA;
import static epic.lobby.Fixture.ELDRIN;
import static epic.lobby.Fixture.GARROK;
import static epic.lobby.Fixture.LOBBY;
import static epic.lobby.Fixture.LYRA;
import static epic.lobby.Fixture.THORIN;
import static epic.lobby.Fixture.lobbyOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LobbyTest {
    private static final ActiveGames AUCUNE_PARTIE = heroId -> false;
    private static final ActiveGames GARROK_EN_PARTIE = heroId -> heroId.equals(GARROK.id());

    @Test void unMembreSelectionneUnDeSesHeros_etLesAutresLeVoient() {
        Lobby lobby = lobbyOf(LobbyState.OPEN, ARIA, BRAM);

        lobby.selectHero(ARIA, THORIN, AUCUNE_PARTIE);

        assertEquals(THORIN, lobby.members().get(0).hero().orElseThrow());
        assertTrue(lobby.members().get(1).hero().isEmpty());
    }

    @Test void uneNouvelleSelectionRemplaceLaPrecedente() {
        Lobby lobby = lobbyOf(LobbyState.OPEN, ARIA);
        lobby.selectHero(ARIA, THORIN, AUCUNE_PARTIE);

        lobby.selectHero(ARIA, LYRA, AUCUNE_PARTIE);

        assertEquals(LYRA, lobby.members().get(0).hero().orElseThrow());
        assertEquals(1, lobby.members().size());
    }

    @Test void unJoueurNePeutPasSelectionnerLeHerosDUnAutre() {
        Lobby lobby = lobbyOf(LobbyState.OPEN, ARIA, BRAM);

        assertThrows(HeroNotOwnedException.class, () -> lobby.selectHero(ARIA, ELDRIN, AUCUNE_PARTIE));
        assertTrue(lobby.members().get(0).hero().isEmpty());
    }

    @Test void unHerosDejaEngageDansUnePartieEnCoursEstRefuse() {
        Lobby lobby = lobbyOf(LobbyState.OPEN, ARIA, BRAM);

        assertThrows(HeroInGameException.class, () -> lobby.selectHero(BRAM, GARROK, GARROK_EN_PARTIE));
    }

    @Test void unNonMembreNePeutPasSelectionner() {
        Lobby lobby = lobbyOf(LobbyState.OPEN, ARIA);

        assertThrows(PlayerNotInLobbyException.class, () -> lobby.selectHero(CARA, THORIN, AUCUNE_PARTIE));
    }

    @Test void uneFoisLaPartieLanceePersonneNeChangeDeHeros() {
        Lobby lobby = lobbyOf(LobbyState.STARTED, ARIA);

        assertThrows(GameAlreadyStartedException.class, () -> lobby.selectHero(ARIA, THORIN, AUCUNE_PARTIE));
    }

    @Test void lHoteEstLePremierMembre_etLesPlacesRestantesSontCalculees() {
        Lobby lobby = lobbyOf(LobbyState.OPEN, ARIA, BRAM);

        assertEquals(ARIA, lobby.hostId());
        assertEquals(2, lobby.availableSeats());
    }

    @Test void unLobbyInvalideNePeutPasEtreCree() {
        List<Member> cinqJoueurs = List.of(ARIA, BRAM, CARA, new PlayerId("p-4"),
                new PlayerId("p-5")).stream().map(Member::withoutHero).toList();

        assertThrows(InvalidLobbyException.class, () -> new Lobby(LOBBY, List.of(), LobbyState.OPEN));
        assertThrows(InvalidLobbyException.class, () -> new Lobby(LOBBY, cinqJoueurs, LobbyState.OPEN));
    }

    @Test void lesMembresRetournesNeModifientPasLeLobby() {
        Lobby lobby = lobbyOf(LobbyState.OPEN, ARIA);

        assertThrows(UnsupportedOperationException.class, () -> lobby.members().add(Member.withoutHero(BRAM)));
    }
}
