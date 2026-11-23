package epic;

import epic.domain.heros.ClasseHeros;
import epic.domain.heros.Heros;
import epic.domain.heros.Objet;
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

    private String donner(Heros heros, String cle) {
        Objet objet = stockage.catalogue().creer(cle);
        heros.ajouterObjet(objet);
        return objet.id();
    }

    private String inventaire(Heros heros, String objetId, String action) {
        return "/heros/" + heros.getId() + "/inventaire/" + objetId + action;
    }

    private Response post(String chemin) {
        return target(chemin).request().post(Entity.text(""));
    }

    private static Map<?, ?> json(Response reponse) {
        return reponse.readEntity(Map.class);
    }

    private static void assertErreur(Response reponse, int statut, String code) {
        assertEquals(statut, reponse.getStatus());
        Map<?, ?> erreur = json(reponse);
        assertEquals(code, erreur.get("error"));
        assertEquals(2, erreur.size());
    }

    @Test void consulterLInventaire_200() {
        Response reponse = target("/heros/" + guerrier.getId() + "/inventaire").request().get();

        assertEquals(200, reponse.getStatus());
        assertEquals(10, json(reponse).get("capaciteMax"));
    }

    @Test void equiperUneArmePossedee_200() {
        Response reponse = post(inventaire(guerrier, donner(guerrier, "hache"), "/equiper"));

        assertEquals(200, reponse.getStatus());
        assertEquals("Hache", json(reponse).get("nom"));
    }

    @Test void equiperUneArmeInterditeALaClasse_422() {
        Heros mage = stockage.depots().sauver(HerosMock.creer(ClasseHeros.MAGE));

        assertErreur(post(inventaire(mage, donner(mage, "epee_longue"), "/equiper")), 422, "EQUIPEMENT_INCOMPATIBLE");
    }

    @Test void utiliserUnePotion_200_puisElleDisparait_404() {
        String potion = donner(guerrier, "potion_soin");
        HerosMock.blesser(guerrier, 1);

        Response reponse = post(inventaire(guerrier, potion, "/utiliser"));

        assertEquals(200, reponse.getStatus());
        assertEquals(6, json(reponse).get("pvRendus"));
        assertErreur(post(inventaire(guerrier, potion, "/utiliser")), 404, "OBJET_INTROUVABLE");
    }

    @Test void jeterUnObjet_204SansCorps() {
        Response reponse = target(inventaire(guerrier, donner(guerrier, "dague"), "")).request().delete();

        assertEquals(204, reponse.getStatus());
        assertEquals(0, guerrier.nombreObjets());
    }

    @Test void pendantUnCombat_lesActionsDInventaireSontRefusees_409() {
        String hache = donner(guerrier, "hache");
        stockage.depots().obtenirPartie("p1").demarrerCombat("c1");

        assertErreur(post(inventaire(guerrier, hache, "/equiper")), 409, "ACTION_INTERDITE_EN_COMBAT");
    }

    @Test void effectuerUnRepos_200_puisLeJournalPagine() {
        HerosMock.blesser(guerrier, 1);

        assertEquals(200, post("/parties/p1/repos").getStatus());
        Map<?, ?> page = json(target("/parties/p1/journal").queryParam("taille", "1").request().get());
        assertEquals(1, ((List<?>) page.get("elements")).size());
        assertEquals(1, page.get("totalElements"));
        assertEquals(0, page.get("page"));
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
        assertEquals(2, ((Map<?, ?>) ((List<?>) json(premiere).get("experience")).get(0)).get("nouveauNiveau"));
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

    @Test void unHerosOuUnePartieInconnus_404() {
        assertErreur(target("/heros/inconnu/inventaire").request().get(), 404, "HEROS_INTROUVABLE");
        assertErreur(post("/parties/inconnue/repos"), 404, "PARTIE_INTROUVABLE");
    }

    @Test void uneRouteInconnueResteUn404_etPasUn500() {
        assertEquals(404, target("/inconnue").request().get().getStatus());
    }
}
