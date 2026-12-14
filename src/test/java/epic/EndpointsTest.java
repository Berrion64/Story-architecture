package epic;


import epic.domain.heros.Heros;
import epic.domain.partie.Partie;
import epic.domain.partie.Rencontre;
import epic.infrastructure.Stockage;
import epic.installer.EpicInstaller;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.test.JerseyTest;
import org.glassfish.jersey.test.TestProperties;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EndpointsTest extends JerseyTest {
    private Stockage stockage;
    private Heros guerrier;

    @Override
    protected Application configure() {
        forceSet(TestProperties.CONTAINER_PORT, "0");
        stockage = Stockage.enMemoire(Clock.systemUTC());
        guerrier = stockage.depots().sauver(HerosMock.guerrier());
        stockage.depots().sauver(new Partie("p1", List.of(guerrier.getId())));
        return new EpicInstaller(stockage, new DesFixes(2, 2)).installer(new ResourceConfig());
    }


    private Response post(String chemin) {
        return target(chemin).request().post(Entity.text(""));
    }

    private static Map<?, ?> json(Response reponse) {
        return reponse.readEntity(Map.class);
    }

    private static int entier(Object valeur) {
        return new java.math.BigDecimal(valeur.toString()).intValueExact();
    }

    private static void assertErreur(Response reponse, int statut, String code) {
        assertEquals(statut, reponse.getStatus());
        Map<?, ?> erreur = json(reponse);
        assertEquals(code, erreur.get("error"));
        assertEquals(2, erreur.size());
    }
    @Test
    void consulterLeJournalPagine_200() {
        stockage.journal().logEvenement("p1", "Premier evenement");
        stockage.journal().logEvenement("p1", "Deuxieme evenement");

        Response reponse = target("/parties/p1/journal")
                .queryParam("taille", "1")
                .request()
                .get();

        assertEquals(200, reponse.getStatus());

        Map<?, ?> page = json(reponse);

        assertEquals(1, ((List<?>) page.get("elements")).size());
        assertEquals(2, entier(page.get("totalElements")));
        assertEquals(0, entier(page.get("page")));
    }

    @Test void uneMauvaisePagination_400() {
        assertErreur(target("/parties/p1/journal").queryParam("taille", "500").request().get(), 400,
                "PARAMETRE_INVALIDE");
        assertErreur(target("/parties/p1/journal").queryParam("page", "-1").request().get(), 400,
                "PARAMETRE_INVALIDE");
    }

    @Test void recupererLesRecompenses_uneSeuleFois() {
        stockage.depots().enregistrerRencontreRemportee("p1", new Rencontre("r1", "Antre du Troll", 300, List.of()));

        Response premiere = post("/parties/p1/rencontres/r1/recompenses");

        assertEquals(200, premiere.getStatus());
        assertEquals(2, entier(((Map<?, ?>) ((List<?>) json(premiere).get("experience")).get(0)).get("nouveauNiveau")));
        assertErreur(post("/parties/p1/rencontres/r1/recompenses"), 409, "RECOMPENSE_DEJA_RECUPEREE");
    }

    @Test void attribuerLeButinAUnHerosDuGroupe() {
        stockage.depots().enregistrerRencontreRemportee("p1",
                new Rencontre("r1", "Patrouille", 150, List.of("potion_soin")));
        post("/parties/p1/rencontres/r1/recompenses");
        Map<?, ?> butin = (Map<?, ?>) target("/parties/p1/butin").request().get(List.class).get(0);

        Response reponse = target("/parties/p1/butin/" + butin.get("id") + "/attribuer").request()
                .post(Entity.json(Map.of("herosId", guerrier.getId())));

        assertEquals(200, reponse.getStatus());
        assertEquals("Potion de soin", json(reponse).get("nom"));
    }

    @Test void attribuerSansHerosOuAvecUnJsonIllisible_400() {
        assertErreur(target("/parties/p1/butin/x/attribuer").request().post(Entity.json(Map.of())), 400,
                "PARAMETRE_INVALIDE");
        assertErreur(target("/parties/p1/butin/x/attribuer").request().post(Entity.json("{pas du json")), 400,
                "PARAMETRE_INVALIDE");
    }


    @Test void uneRouteInconnueResteUn404_etPasUn500() {
        assertEquals(404, target("/inconnue").request().get().getStatus());
    }
}
