package ci.inptic.flottetaxis.controller;

import ci.inptic.flottetaxis.entity.Versement;
import ci.inptic.flottetaxis.repository.ChauffeurRepository;
import ci.inptic.flottetaxis.repository.VersementRepository;
import ci.inptic.flottetaxis.service.VersementService;
import ci.inptic.flottetaxis.service.VersementExportService;
import ci.inptic.flottetaxis.service.JournalActionService;
import org.springframework.security.core.Authentication;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/versements")
@PreAuthorize("hasRole('GESTIONNAIRE')")
public class VersementController {
    private final VersementRepository repository;
    private final VersementService service;
    private final ChauffeurRepository chauffeurRepository;
    private final JournalActionService journalActionService;
    private final VersementExportService exportService;

    public VersementController(VersementRepository repository, VersementService service,
                               ChauffeurRepository chauffeurRepository,
                               JournalActionService journalActionService,
                               VersementExportService exportService) {
        this.repository = repository;
        this.service = service;
        this.chauffeurRepository = chauffeurRepository;
        this.journalActionService = journalActionService;
        this.exportService = exportService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("versements", repository.findAll());
        model.addAttribute("moisCourant", LocalDate.now().getMonthValue());
        model.addAttribute("anneeCourante", LocalDate.now().getYear());
        return "versements/liste";
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exporter(@RequestParam int mois, @RequestParam int annee) {
        byte[] contenu = exportService.exporter(annee, mois);
        String nomFichier = "versements-%04d-%02d.csv".formatted(annee, mois);
        return ResponseEntity.ok()
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(nomFichier, StandardCharsets.UTF_8).build().toString())
                .body(contenu);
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
    public String supprimer(@PathVariable String id, Authentication authentication) {
        repository.deleteById(id);
        journalActionService.enregistrer(authentication.getName(), "Suppression", "Versement #" + id);
        return "redirect:/versements";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable String id, Model model) {
        model.addAttribute("versement", repository.findById(id).orElseThrow());
        model.addAttribute("chauffeurs", chauffeurRepository.findAll());
        return "versements/formulaire";
    }

    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable String id, @Valid @ModelAttribute("versement") Versement versement,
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
