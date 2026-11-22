package epic.web;

import epic.repos.ServiceRepos;
import epic.shared.ReponseApi;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** « Effectuer un repos » (§15 et §18 du PDF). */
@RestController
@RequestMapping("/api/parties/{partieId}/repos")
public class ReposController {
    private final ServiceRepos service;

    public ReposController(ServiceRepos service) {
        this.service = service;
    }

    @PostMapping
    public ReponseApi<List<ServiceRepos.EtatRepos>> effectuer(@PathVariable String partieId) {
        return ReponseApi.ok(service.effectuer(partieId));
    }
}
