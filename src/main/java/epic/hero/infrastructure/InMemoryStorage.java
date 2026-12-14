package epic.hero.infrastructure;

public record InMemoryStorage(InMemoryHeroRepository heroes, InMemoryAuthentication authentication) {

    public static InMemoryStorage empty() {
        return new InMemoryStorage(new InMemoryHeroRepository(), new InMemoryAuthentication());
    }
}
