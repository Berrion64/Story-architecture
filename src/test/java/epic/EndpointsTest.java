package epic;

import com.jayway.jsonpath.JsonPath;
import epic.mock.DepotsMemoire;
import epic.modele.ClasseHeros;
import epic.modele.Heros;
import epic.modele.Partie;
import epic.modele.Rencontre;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Endpoints de E de bout en bout (§18 du PDF) : vraie configuration Spring, vrais contrôleurs, JSON réel.
 * Chaque test crée sa propre partie : les tests restent indépendants malgré le contexte Spring partagé.
 */
@SpringBootTest
@AutoConfigureMockMvc
class EndpointsTest {
    @Autowired private MockMvc mvc;
    @Autowired private DepotsMemoire depots;

    private Heros guerrier;
    private String partieId;

    @BeforeEach void creerUnePartieAvecUnGuerrier() {
        guerrier = depots.sauver(HerosMock.guerrier());
        partieId = "p-" + UUID.randomUUID();
        depots.sauver(new Partie(partieId, List.of(guerrier.getId())));
    }

    private ResultActions succes(ResultActions reponse) throws Exception {
        return reponse.andExpect(status().isOk()).andExpect(jsonPath("$.succes").value(true));
    }

    private ResultActions echec(ResultActions reponse, int statut, String code) throws Exception {
        return reponse.andExpect(status().is(statut))
                .andExpect(jsonPath("$.succes").value(false))
                .andExpect(jsonPath("$.erreur.code").value(code));
    }

    @Test void consulterLInventaire() throws Exception {
        succes(mvc.perform(get("/api/heros/{id}/inventaire", guerrier.getId())))
                .andExpect(jsonPath("$.donnees.capaciteMax").value(10))
                .andExpect(jsonPath("$.donnees.taille").value(0));
    }

    @Test void equiperUneArmePossedee() throws Exception {
        String hacheId = new ScenarioJeu().donner(guerrier, "hache").id();

        succes(mvc.perform(post("/api/heros/{id}/equiper/{objet}", guerrier.getId(), hacheId)))
                .andExpect(jsonPath("$.donnees.nom").value("Hache"));
    }

    @Test void utiliserUnePotion_puisElleDisparait() throws Exception {
        String potionId = new ScenarioJeu().donner(guerrier, "potion_soin").id();
        guerrier.setPvActuels(1);

        succes(mvc.perform(post("/api/heros/{id}/potions/{objet}/utiliser", guerrier.getId(), potionId)));
        echec(mvc.perform(post("/api/heros/{id}/potions/{objet}/utiliser", guerrier.getId(), potionId)),
                404, "OBJET_INTROUVABLE");
    }

    @Test void jeterUnObjet() throws Exception {
        String dagueId = new ScenarioJeu().donner(guerrier, "dague").id();

        succes(mvc.perform(delete("/api/heros/{id}/inventaire/{objet}", guerrier.getId(), dagueId)))
                .andExpect(jsonPath("$.donnees.nom").value("Dague"));
    }

    @Test void effectuerUnRepos_puisLeConsulterDansLeJournal() throws Exception {
        guerrier.setPvActuels(1);

        succes(mvc.perform(post("/api/parties/{id}/repos", partieId)))
                .andExpect(jsonPath("$.donnees[0].pvActuels").value(guerrier.getPvMax()));
        succes(mvc.perform(get("/api/parties/{id}/journal", partieId)))
                .andExpect(jsonPath("$.donnees[0].numero").value(1));
    }

    @Test void recupererLesRecompenses_uneSeuleFois() throws Exception {
        depots.enregistrerRencontreRemportee(partieId, new Rencontre("r1", "Antre du Troll", 300, List.of()));

        succes(mvc.perform(post("/api/parties/{id}/rencontres/r1/recompenses", partieId)))
                .andExpect(jsonPath("$.donnees.experience[0].nouveauNiveau").value(2));
        echec(mvc.perform(post("/api/parties/{id}/rencontres/r1/recompenses", partieId)),
                409, "RECOMPENSE_DEJA_RECUPEREE");
    }

    @Test void attribuerLeButinAUnHerosDuGroupe() throws Exception {
        depots.enregistrerRencontreRemportee(partieId, new Rencontre("r1", "Patrouille", 150, List.of("potion_soin")));
        mvc.perform(post("/api/parties/{id}/rencontres/r1/recompenses", partieId));
        String json = succes(mvc.perform(get("/api/parties/{id}/butin", partieId)))
                .andReturn().getResponse().getContentAsString();
        String butinId = JsonPath.read(json, "$.donnees[0].id");

        succes(mvc.perform(post("/api/parties/{id}/butin/{butin}/attribuer", partieId, butinId)
                .contentType(MediaType.APPLICATION_JSON).content("{\"herosId\":\"" + guerrier.getId() + "\"}")))
                .andExpect(jsonPath("$.donnees.nom").value("Potion de soin"));
    }

    @Test void lesErreursSontDuJsonClair() throws Exception {
        echec(mvc.perform(get("/api/heros/inconnu/inventaire")), 404, "HEROS_INTROUVABLE");
        echec(mvc.perform(post("/api/parties/{id}/butin/x/attribuer", partieId)
                .contentType(MediaType.APPLICATION_JSON).content("{pas du json")), 400, "PARAMETRE_INVALIDE");
    }
}
