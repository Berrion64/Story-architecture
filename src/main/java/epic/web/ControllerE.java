package epic.web;

import epic.domaineE.ServiceE;
import epic.modele.Rencontre;
import epic.shared.ReponseApi;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ControllerE {
    public record AjoutObjet(String cle) {}
    public record DemandeRecompenses(Rencontre rencontre) {}

    private final ServiceE service;
    public ControllerE(ServiceE service) { this.service = service; }

    @GetMapping("/heros/{herosId}/inventaire")
    public ReponseApi<?> inventaire(@PathVariable String herosId) { return ReponseApi.ok(service.consulterInventaire(herosId)); }

    @PostMapping("/heros/{herosId}/inventaire") @ResponseStatus(HttpStatus.CREATED)
    public ReponseApi<?> ajouter(@PathVariable String herosId, @RequestBody AjoutObjet body) {
        return ReponseApi.ok(service.ajouterObjet(herosId, body == null ? null : body.cle()));
    }

    @DeleteMapping("/heros/{herosId}/inventaire/{objetId}")
    public ReponseApi<?> retirer(@PathVariable String herosId, @PathVariable String objetId) {
        return ReponseApi.ok(service.retirerObjet(herosId, objetId));
    }

    @PostMapping("/heros/{herosId}/equiper/{objetId}")
    public ReponseApi<?> equiper(@PathVariable String herosId, @PathVariable String objetId) {
        return ReponseApi.ok(service.equiper(herosId, objetId));
    }

    @PostMapping("/heros/{herosId}/potions/{objetId}/utiliser")
    public ReponseApi<?> potion(@PathVariable String herosId, @PathVariable String objetId) {
        return ReponseApi.ok(service.utiliserPotion(herosId, objetId));
    }

    @GetMapping("/parties/{partieId}/journal")
    public ReponseApi<?> journal(@PathVariable String partieId) { return ReponseApi.ok(service.consulterJournal(partieId)); }

    @PostMapping("/parties/{partieId}/repos")
    public ReponseApi<?> repos(@PathVariable String partieId) { return ReponseApi.ok(service.repos(partieId)); }

    @PostMapping("/parties/{partieId}/recompenses")
    public ReponseApi<?> recompenses(@PathVariable String partieId, @RequestBody DemandeRecompenses body) {
        return ReponseApi.ok(service.recompenses(partieId, body == null ? null : body.rencontre()));
    }
}
