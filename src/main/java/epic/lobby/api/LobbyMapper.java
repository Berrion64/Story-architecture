package epic.lobby.api;

import epic.lobby.application.LobbyOutput;
import epic.lobby.application.MemberOutput;
import epic.lobby.application.SelectHeroCommand;
import epic.lobby.domain.HeroId;
import epic.lobby.domain.LobbyId;
import epic.lobby.domain.PlayerId;
import epic.lobby.application.LobbySummaryOutput;
import epic.lobby.application.StartedGameOutput;

final class LobbyMapper {
    private LobbyMapper() {}

    static SelectHeroCommand toCommand(String lobbyId, PlayerId caller, String playerId, SelectHeroRequest request) {
        return new SelectHeroCommand(new LobbyId(lobbyId), caller, new PlayerId(playerId), new HeroId(request.heroId()));
    }

    static LobbyResponse toResponse(LobbyOutput output) {
        return new LobbyResponse(output.id(), output.state(), output.hostId(),
                output.players().stream().map(LobbyMapper::toResponse).toList(), output.availableSeats());
    }

    private static MemberResponse toResponse(MemberOutput member) {
        HeroResponse hero = member.hero() == null ? null : new HeroResponse(member.hero().id(), member.hero().name());
        return new MemberResponse(member.playerId(), member.pseudonym(), hero);
    }

    static LobbySummaryResponse toSummaryResponse(
            LobbySummaryOutput output
    ) {
        return new LobbySummaryResponse(
                output.id(),
                output.hostId(),
                output.playerCount(),
                output.maxPlayers()
        );
    }

    static StartedGameResponse toGameResponse(
            StartedGameOutput output
    ) {
        return new StartedGameResponse(
                output.id(),
                output.lobbyId(),
                output.heroes().stream()
                        .map(hero -> new StartedGameResponse.Hero(
                                hero.id(),
                                hero.name(),
                                hero.playerId()
                        ))
                        .toList()
        );
    }
}
