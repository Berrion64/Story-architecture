package epic.lobby;

import epic.lobby.application.ActingForAnotherPlayerException;
import epic.lobby.application.LobbyOutput;
import epic.lobby.application.LobbyOutputAssembler;
import epic.lobby.application.SelectHeroCommand;
import epic.lobby.application.SelectHeroUseCase;
import epic.lobby.domain.HeroId;
import epic.lobby.domain.HeroNotFoundException;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.LobbyNotFoundException;
import epic.lobby.domain.LobbyState;
import epic.lobby.domain.PlayerId;
import epic.lobby.infrastructure.InMemoryStorage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static epic.lobby.Fixture.ARIA;
import static epic.lobby.Fixture.BRAM;
import static epic.lobby.Fixture.ELDRIN;
import static epic.lobby.Fixture.GARROK;
import static epic.lobby.Fixture.LOBBY;
import static epic.lobby.Fixture.LYRA;
import static epic.lobby.Fixture.THORIN;
import static epic.lobby.Fixture.lobbyOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SelectHeroUseCaseTest {
    private final InMemoryStorage storage = InMemoryStorage.empty();
    private SelectHeroUseCase useCase;

    @BeforeEach void preparer() {
        storage.players().register(ARIA, "Aria");
        storage.players().register(BRAM, "Bram");
        storage.heroes().add(THORIN);
        storage.heroes().add(LYRA);
        storage.heroes().add(ELDRIN);
        storage.heroes().add(GARROK);
        storage.lobbies().save(lobbyOf(LobbyState.OPEN, ARIA, BRAM));
        useCase = new SelectHeroUseCase(storage.lobbies(), storage.heroes(), storage.activeGames(),
                new LobbyOutputAssembler(storage.players()));
    }

    private static SelectHeroCommand commande(PlayerId appelant, PlayerId joueur, HeroId heros) {
        return new SelectHeroCommand(LOBBY, appelant, joueur, heros);
    }

    @Test void laSelectionEstConserveeEtRenvoyeeDansLaRepresentationDuLobby() {
        LobbyOutput lobby = useCase.execute(commande(ARIA, ARIA, THORIN.id()));

        assertEquals("l-12", lobby.id());
        assertEquals("OPEN", lobby.state());
        assertEquals("p-7f3a", lobby.hostId());
        assertEquals("Aria", lobby.players().get(0).pseudonym());
        assertEquals("Thorin", lobby.players().get(0).hero().name());
        assertNull(lobby.players().get(1).hero());
        assertEquals(2, lobby.availableSeats());
        assertEquals(THORIN, storage.lobbies().get(LOBBY).members().get(0).hero().orElseThrow());
    }

    @Test void selectionnerPourUnAutreJoueurEstInterdit() {
        assertThrows(ActingForAnotherPlayerException.class, () -> useCase.execute(commande(ARIA, BRAM, ELDRIN.id())));
    }

    @Test void unLobbyInexistantEstIntrouvable() {
        SelectHeroCommand commande = new SelectHeroCommand(new LobbyId("l-999"), ARIA, ARIA, THORIN.id());

        assertThrows(LobbyNotFoundException.class, () -> useCase.execute(commande));
    }

    @Test void unHerosInexistantEstIntrouvable() {
        assertThrows(HeroNotFoundException.class, () -> useCase.execute(commande(ARIA, ARIA, new HeroId("h-999"))));
    }
}
