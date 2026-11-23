package epic.web;

import epic.inventaire.ObjetVue;
import epic.recompenses.ButinVue;
import epic.recompenses.ServiceButin;
import epic.recompenses.ServiceRecompenses;
import epic.shared.ReponseApi;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/parties/{partieId}")
public class RecompensesController {
    public record AttributionButin(String herosId) {}

    private final ServiceRecompenses recompenses;
    private final ServiceButin butin;

    public RecompensesController(ServiceRecompenses recompenses, ServiceButin butin) {
        this.recompenses = recompenses;
        this.butin = butin;
    }

    @PostMapping("/rencontres/{rencontreId}/recompenses")
    public ReponseApi<ServiceRecompenses.Resultat> recuperer(@PathVariable String partieId,
                                                             @PathVariable String rencontreId) {
        return ReponseApi.ok(recompenses.recuperer(partieId, rencontreId));
    }

    @GetMapping("/butin")
    public ReponseApi<List<ButinVue>> butinEnAttente(@PathVariable String partieId) {
        return ReponseApi.ok(butin.consulter(partieId).stream().map(ButinVue::de).toList());
    }

    @PostMapping("/butin/{butinId}/attribuer")
    public ReponseApi<ObjetVue> attribuer(@PathVariable String partieId, @PathVariable String butinId,
                                          @RequestBody AttributionButin attribution) {
        return ReponseApi.ok(butin.attribuer(partieId, butinId, attribution.herosId()));
    }
}
