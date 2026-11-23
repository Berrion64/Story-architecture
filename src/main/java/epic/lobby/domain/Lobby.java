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

    public LobbyId id() { return id; }

    public synchronized LobbyState state() { return state; }

    public synchronized PlayerId hostId() { return members.get(0).playerId(); }

    public synchronized List<Member> members() { return List.copyOf(members); }

    public synchronized List<LobbyHero> start(PlayerId caller) {
        requireNotStarted();
        requireHost(caller);
        requireEveryoneReady();
        state = LobbyState.STARTED;
        return members.stream().flatMap(member -> member.hero().stream()).toList();
    }

    private void requireNotStarted() {
        if (state == LobbyState.STARTED) {
            throw new GameAlreadyStartedException();
        }
    }

    private void requireHost(PlayerId caller) {
        if (!hostId().equals(caller)) {
            throw new NotHostException(caller);
        }
    }

    private void requireEveryoneReady() {
        if (!members.stream().allMatch(Member::hasSelectedHero)) {
            throw new PlayersNotReadyException();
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
}
