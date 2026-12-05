package ci.inptic.flottetaxis.controller;

import ci.inptic.flottetaxis.entity.Document;
import ci.inptic.flottetaxis.repository.DocumentRepository;
import ci.inptic.flottetaxis.repository.VehiculeRepository;
import ci.inptic.flottetaxis.service.JournalActionService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/documents")
@PreAuthorize("hasRole('GESTIONNAIRE')")
public class DocumentController {
    private final DocumentRepository repository;
    private final VehiculeRepository vehiculeRepository;
    private final JournalActionService journalActionService;

    public DocumentController(DocumentRepository repository, VehiculeRepository vehiculeRepository,
                              JournalActionService journalActionService) {
        this.repository = repository;
        this.vehiculeRepository = vehiculeRepository;
        this.journalActionService = journalActionService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("documents", repository.findAll());
        return "documents/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("document", new Document());
        model.addAttribute("vehicules", vehiculeRepository.findAll());
        return "documents/formulaire";
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("document") Document document,
                              BindingResult result, Model model, Authentication authentication) {
        if (result.hasErrors()) {
            model.addAttribute("vehicules", vehiculeRepository.findAll());
            return "documents/formulaire";
        }
        Document documentEnregistre = repository.save(document);
        journalActionService.enregistrer(authentication.getName(), "Création/modification",
                "Document #" + documentEnregistre.getId());
        return "redirect:/documents";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable String id, Authentication authentication) {
        repository.deleteById(id);
        journalActionService.enregistrer(authentication.getName(), "Suppression", "Document #" + id);
        return "redirect:/documents";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable String id, Model model) {
        model.addAttribute("document", repository.findById(id).orElseThrow());
        model.addAttribute("vehicules", vehiculeRepository.findAll());
        return "documents/formulaire";
    }

    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable String id, @Valid @ModelAttribute("document") Document document,
                           BindingResult result, Model model, Authentication authentication) {
        document.setId(id);
        if (result.hasErrors()) {
            model.addAttribute("vehicules", vehiculeRepository.findAll());
            return "documents/formulaire";
        }
        Document documentEnregistre = repository.save(document);
        journalActionService.enregistrer(authentication.getName(), "Modification",
                "Document #" + documentEnregistre.getId());
        return "redirect:/documents";
    }
}
