package epic.web;

import epic.inventaire.InventaireVue;
import epic.inventaire.ObjetVue;
import epic.inventaire.Potions;
import epic.inventaire.ServiceInventaire;
import epic.shared.ReponseApi;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Inventaire et équipement d'un héros (§18 du PDF : « consulter l'inventaire et modifier l'équipement »). */
@RestController
@RequestMapping("/api/heros/{herosId}")
public class InventaireController {
    private final ServiceInventaire service;

    public InventaireController(ServiceInventaire service) {
        this.service = service;
    }

    @GetMapping("/inventaire")
    public ReponseApi<InventaireVue> consulter(@PathVariable String herosId) {
        return ReponseApi.ok(service.consulter(herosId));
    }

    @DeleteMapping("/inventaire/{objetId}")
    public ReponseApi<ObjetVue> jeter(@PathVariable String herosId, @PathVariable String objetId) {
        return ReponseApi.ok(service.jeter(herosId, objetId));
    }

    @PostMapping("/equiper/{objetId}")
    public ReponseApi<ObjetVue> equiper(@PathVariable String herosId, @PathVariable String objetId) {
        return ReponseApi.ok(service.equiper(herosId, objetId));
    }

    @PostMapping("/potions/{objetId}/utiliser")
    public ReponseApi<Potions.ResultatPotion> utiliserPotion(@PathVariable String herosId,
                                                             @PathVariable String objetId) {
        return ReponseApi.ok(service.utiliserPotion(herosId, objetId));
    }
}
