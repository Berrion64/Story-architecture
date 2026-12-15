package epic;

import epic.application.inventaire.AutorisationInventaire;
import epic.application.player.session.ForbiddenActionException;
import epic.application.player.session.NotAuthenticatedException;
import epic.domain.erreur.CodeErreur;
import epic.domain.hero.ability.BaseAbilities;
import epic.domain.hero.creation.HeroFactory;
import epic.domain.hero.entity.Hero;
import epic.domain.hero.heroClass.HeroClass;
import epic.domain.hero.identity.HeroName;
import epic.domain.hero.repository.HeroRepository;
import epic.domain.hero.species.Species;
import epic.domain.heros.HerosIntrouvableException;
import epic.domain.player.identity.PlayerId;
import epic.infrastructure.persistence.memory.hero.InMemoryHeroRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AutorisationInventaireTest {

    private final HeroRepository heroes =
            new InMemoryHeroRepository();

    private final AutorisationInventaire autorisation =
            new AutorisationInventaire(heroes);

    private final PlayerId proprietaire =
            PlayerId.generate();

    private final PlayerId autreJoueur =
            PlayerId.generate();

    private Hero hero;

    @BeforeEach
    void preparer() {
        hero = new HeroFactory().create(
                proprietaire,
                new HeroName("Aria"),
                Species.HUMAN,
                HeroClass.WARRIOR,
                new BaseAbilities(14, 14, 14, 10, 10, 10)
        );

        heroes.add(hero);
    }

    @Test
    void proprietaireEstAutorise() {
        assertDoesNotThrow(
                () -> autorisation.verifier(
                        proprietaire,
                        hero.getId().toString()
                )
        );
    }

    @Test
    void autreJoueurEstRefuse() {
        assertThrows(
                ForbiddenActionException.class,
                () -> autorisation.verifier(
                        autreJoueur,
                        hero.getId().toString()
                )
        );
    }

    @Test
    void joueurNonAuthentifieEstRefuse() {
        assertThrows(
                NotAuthenticatedException.class,
                () -> autorisation.verifier(
                        null,
                        hero.getId().toString()
                )
        );
    }

    @Test
    void heroInexistantEstRefuse() {
        HerosIntrouvableException erreur = assertThrows(
                HerosIntrouvableException.class,
                () -> autorisation.verifier(
                        proprietaire,
                        UUID.randomUUID().toString()
                )
        );

        assertEquals(
                CodeErreur.HEROS_INTROUVABLE,
                erreur.getCode()
        );
    }

    @Test
    void identifiantHeroInvalideEstRefuse() {
        HerosIntrouvableException erreur = assertThrows(
                HerosIntrouvableException.class,
                () -> autorisation.verifier(
                        proprietaire,
                        "invalide"
                )
        );

        assertEquals(
                CodeErreur.HEROS_INTROUVABLE,
                erreur.getCode()
        );
    }

    @Test
    void authentificationEstVerifieeAvantRecherche() {
        assertThrows(
                NotAuthenticatedException.class,
                () -> autorisation.verifier(
                        null,
                        "invalide"
                )
        );
    }
}