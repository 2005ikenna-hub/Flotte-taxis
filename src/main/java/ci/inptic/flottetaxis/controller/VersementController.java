package ci.inptic.flottetaxis.controller;

import ci.inptic.flottetaxis.entity.Versement;
import ci.inptic.flottetaxis.repository.ChauffeurRepository;
import ci.inptic.flottetaxis.repository.VersementRepository;
import ci.inptic.flottetaxis.service.VersementService;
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

    public VersementController(VersementRepository repository, VersementService service,
                               ChauffeurRepository chauffeurRepository) {
        this.repository = repository;
        this.service = service;
        this.chauffeurRepository = chauffeurRepository;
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
                              BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("chauffeurs", chauffeurRepository.findAll());
            return "versements/formulaire";
        }
        service.enregistrer(versement);
        return "redirect:/versements";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id) {
        repository.deleteById(id);
        return "redirect:/versements";
    }
}
