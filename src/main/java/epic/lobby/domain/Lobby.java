package epic.lobby.domain;

import java.util.ArrayList;
import java.util.List;

public class Lobby {
    public static final int MAX_PLAYERS = 4;

    private final LobbyId id;
    private final List<Member> members;
    private LobbyState state;

    public Lobby(LobbyId id, List<Member> members, LobbyState state) {
        if (id == null || state == null) {
            throw new InvalidLobbyException("un lobby a toujours un identifiant et un état");
        }
        this.id = id;
        this.members = new ArrayList<>(requireValidMembers(members));
        this.state = state;
    }

    public static Lobby open(LobbyId id, PlayerId host) {
        return new Lobby(id, List.of(Member.withoutHero(host)), LobbyState.OPEN);
    }

    public LobbyId id() { return id; }

    public synchronized LobbyState state() { return state; }

    public synchronized PlayerId hostId() {
        if (state == LobbyState.CLOSED) {
            throw new LobbyClosedException();
        }

        return members.get(0).playerId();
    }

    public synchronized List<Member> members() { return List.copyOf(members); }

    public synchronized int availableSeats() { return MAX_PLAYERS - members.size(); }

    public synchronized boolean isOpenWith(PlayerId player) {
        return state == LobbyState.OPEN && members.stream().anyMatch(member -> member.is(player));
    }

    public synchronized void selectHero(PlayerId player, LobbyHero hero, ActiveGames activeGames) {
        requireNotStarted();
        int position = positionOf(player);
        requireOwnedBy(hero, player);
        requireAvailable(hero, activeGames);
        members.set(position, members.get(position).select(hero));
    }

    private void requireNotStarted() {
        if (state == LobbyState.STARTED) {
            throw new GameAlreadyStartedException();
        }

        if (state == LobbyState.CLOSED) {
            throw new LobbyClosedException();
        }
    }

    private int positionOf(PlayerId player) {
        for (int position = 0; position < members.size(); position++) {
            if (members.get(position).is(player)) {
                return position;
            }
        }
        throw new PlayerNotInLobbyException(player);
    }

    private static void requireOwnedBy(LobbyHero hero, PlayerId player) {
        if (!hero.isOwnedBy(player)) {
            throw new HeroNotOwnedException(hero.id());
        }
    }

    private static void requireAvailable(LobbyHero hero, ActiveGames activeGames) {
        if (activeGames.isHeroInActiveGame(hero.id())) {
            throw new HeroInGameException(hero.id());
        }
    }

    private static List<Member> requireValidMembers(List<Member> members) {
        if (members == null || members.isEmpty()) {
            throw new InvalidLobbyException("un lobby a toujours au moins son hôte");
        }
        if (members.size() > MAX_PLAYERS) {
            throw new InvalidLobbyException("un lobby accueille au plus " + MAX_PLAYERS + " joueurs");
        }
        return members;
    }

    public synchronized boolean containsMember(PlayerId player) {
        return members.stream()
                .anyMatch(member -> member.is(player));
    }

    public synchronized void join(PlayerId player) {
        requireNotStarted();

        if (containsMember(player)) {
            throw new AlreadyMemberException(player);
        }

        if (members.size() >= MAX_PLAYERS) {
            throw new LobbyFullException();
        }

        members.add(Member.withoutHero(player));
    }

    public synchronized void leave(PlayerId player) {
        requireNotStarted();

        int position = positionOf(player);

        members.remove(position);

        if (members.isEmpty()) {
            state = LobbyState.CLOSED;
        }
    }

    public synchronized boolean isClosed() {
        return state == LobbyState.CLOSED;
    }

    public synchronized boolean isJoinable() {
        return state == LobbyState.OPEN
                && members.size() < MAX_PLAYERS;
    }

    public synchronized List<LobbyHero> prepareStart(
            PlayerId caller,
            ActiveGames activeGames
    ) {
        requireNotStarted();

        if (!hostId().equals(caller)) {
            throw new NotHostException();
        }

        List<LobbyHero> selectedHeroes = members.stream()
                .map(member -> member.hero()
                        .orElseThrow(PlayersNotReadyException::new))
                .toList();

        selectedHeroes.forEach(
                hero -> requireAvailable(hero, activeGames)
        );

        return selectedHeroes;
    }

    public synchronized void markStarted() {
        requireNotStarted();
        state = LobbyState.STARTED;
    }
}
