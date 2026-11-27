package ci.inptic.flottetaxis.controller;

import ci.inptic.flottetaxis.entity.Document;
import ci.inptic.flottetaxis.repository.DocumentRepository;
import ci.inptic.flottetaxis.repository.VehiculeRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/documents")
@PreAuthorize("hasRole('GESTIONNAIRE')")
public class DocumentController {
    private final DocumentRepository repository;
    private final VehiculeRepository vehiculeRepository;

    public DocumentController(DocumentRepository repository, VehiculeRepository vehiculeRepository) {
        this.repository = repository;
        this.vehiculeRepository = vehiculeRepository;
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
                              BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("vehicules", vehiculeRepository.findAll());
            return "documents/formulaire";
        }
        repository.save(document);
        return "redirect:/documents";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id) {
        repository.deleteById(id);
        return "redirect:/documents";
    }
}
