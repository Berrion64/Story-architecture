package epic.web;

import epic.journal.Evenement;
import epic.journal.ServiceJournal;
import epic.shared.ReponseApi;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Consultation du journal des événements d'une partie (§16 et §18 du PDF). */
@RestController
@RequestMapping("/api/parties/{partieId}/journal")
public class JournalController {
    private final ServiceJournal service;

    public JournalController(ServiceJournal service) {
        this.service = service;
    }

    @GetMapping
    public ReponseApi<List<Evenement>> consulter(@PathVariable String partieId) {
        return ReponseApi.ok(service.consulter(partieId));
    }
}
