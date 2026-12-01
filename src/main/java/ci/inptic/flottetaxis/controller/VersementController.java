package ci.inptic.flottetaxis.controller;

import ci.inptic.flottetaxis.entity.Versement;
import ci.inptic.flottetaxis.repository.ChauffeurRepository;
import ci.inptic.flottetaxis.repository.VersementRepository;
import ci.inptic.flottetaxis.service.VersementService;
import ci.inptic.flottetaxis.service.JournalActionService;
import org.springframework.security.core.Authentication;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@Controller
@RequestMapping("/versements")
@PreAuthorize("hasRole('GESTIONNAIRE')")
public class VersementController {
    private final VersementRepository repository;
    private final VersementService service;
    private final ChauffeurRepository chauffeurRepository;
    private final JournalActionService journalActionService;

    public VersementController(VersementRepository repository, VersementService service,
                               ChauffeurRepository chauffeurRepository,
                               JournalActionService journalActionService) {
        this.repository = repository;
        this.service = service;
        this.chauffeurRepository = chauffeurRepository;
        this.journalActionService = journalActionService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("versements", repository.findAll());
        return "versements/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        Versement versement = new Versement();
        versement.setDateVersement(LocalDate.now());
        model.addAttribute("versement", versement);
        model.addAttribute("chauffeurs", chauffeurRepository.findAll());
        return "versements/formulaire";
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("versement") Versement versement,
                              BindingResult result, Model model, Authentication authentication) {
        if (result.hasErrors()) {
            model.addAttribute("chauffeurs", chauffeurRepository.findAll());
            return "versements/formulaire";
        }
        Versement versementEnregistre = service.enregistrer(versement);
        journalActionService.enregistrer(authentication.getName(), "Création/modification",
                "Versement #" + versementEnregistre.getId());
        return "redirect:/versements";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id, Authentication authentication) {
        repository.deleteById(id);
        journalActionService.enregistrer(authentication.getName(), "Suppression", "Versement #" + id);
        return "redirect:/versements";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        model.addAttribute("versement", repository.findById(id).orElseThrow());
        model.addAttribute("chauffeurs", chauffeurRepository.findAll());
        return "versements/formulaire";
    }

    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, @Valid @ModelAttribute("versement") Versement versement,
                           BindingResult result, Model model, Authentication authentication) {
        versement.setId(id);
        if (result.hasErrors()) {
            model.addAttribute("chauffeurs", chauffeurRepository.findAll());
            return "versements/formulaire";
        }
        Versement versementEnregistre = service.enregistrer(versement);
        journalActionService.enregistrer(authentication.getName(), "Modification",
                "Versement #" + versementEnregistre.getId());
        return "redirect:/versements";
    }
}
