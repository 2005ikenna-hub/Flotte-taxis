package ci.inptic.flottetaxis.controller;

import ci.inptic.flottetaxis.entity.Maintenance;
import ci.inptic.flottetaxis.entity.StatutVehicule;
import ci.inptic.flottetaxis.repository.MaintenanceRepository;
import ci.inptic.flottetaxis.repository.VehiculeRepository;
import ci.inptic.flottetaxis.service.MaintenanceService;
import ci.inptic.flottetaxis.service.JournalActionService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.validation.BindingResult;
import org.springframework.stereotype.Controller;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/maintenances")
@PreAuthorize("hasAnyRole('GESTIONNAIRE', 'MECANICIEN')")
public class MaintenanceController {
    private final MaintenanceRepository repository;
    private final MaintenanceService service;
    private final VehiculeRepository vehiculeRepository;
    private final JournalActionService journalActionService;

    public MaintenanceController(MaintenanceRepository repository, MaintenanceService service,
                                 VehiculeRepository vehiculeRepository,
                                 JournalActionService journalActionService) {
        this.repository = repository;
        this.service = service;
        this.vehiculeRepository = vehiculeRepository;
        this.journalActionService = journalActionService;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("maintenances", repository.findAll());
        return "maintenances/liste";
    }

    @GetMapping("/nouvelle")
    public String nouvelle(Model model) {
        model.addAttribute("maintenance", new Maintenance());
        model.addAttribute("vehicules", vehiculeRepository.findAll());
        return "maintenances/formulaire";
    }

    @PostMapping
    public String enregistrer(@Valid @ModelAttribute("maintenance") Maintenance maintenance,
                              BindingResult result, Model model,
                              Authentication authentication) {
        if (result.hasErrors()) {
            model.addAttribute("vehicules", vehiculeRepository.findAll());
            return "maintenances/formulaire";
        }
        boolean modification = maintenance.getId() != null;
        if (maintenance.getVehicule() != null
                && maintenance.getVehicule().getStatut() == StatutVehicule.EN_MAINTENANCE) {
            model.addAttribute("maintenance", maintenance);
            model.addAttribute("vehicules", vehiculeRepository.findAll());
            model.addAttribute("erreur", "Ce véhicule est déjà en maintenance.");
            return "maintenances/formulaire";
        }
        service.planifier(maintenance);
        journalActionService.enregistrer(authentication.getName(),
                modification ? "Modification" : "Création",
                "Maintenance #" + maintenance.getId());
        return "redirect:/maintenances";
    }

    @PostMapping("/{id}/terminer")
    public String terminer(@PathVariable String id, Authentication authentication) {
        Maintenance maintenance = repository.findById(id).orElseThrow();
        maintenance.setDateFin(java.time.LocalDate.now());
        service.terminer(maintenance);
        journalActionService.enregistrer(authentication.getName(), "Clôture", "Maintenance #" + id);
        return "redirect:/maintenances";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable String id, Model model) {
        model.addAttribute("maintenance", repository.findById(id).orElseThrow());
        model.addAttribute("vehicules", vehiculeRepository.findAll());
        return "maintenances/formulaire";
    }

    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable String id, @Valid @ModelAttribute("maintenance") Maintenance maintenance,
                           BindingResult result, Model model, Authentication authentication) {
        maintenance.setId(id);
        if (result.hasErrors()) {
            model.addAttribute("vehicules", vehiculeRepository.findAll());
            return "maintenances/formulaire";
        }
        if (maintenance.getVehicule() != null
                && maintenance.getVehicule().getStatut() == StatutVehicule.EN_MAINTENANCE
                && maintenance.getDateFin() == null) {
            Maintenance existante = repository.findById(id).orElseThrow();
            if (existante.getVehicule() == null
                    || !existante.getVehicule().getId().equals(maintenance.getVehicule().getId())) {
                model.addAttribute("maintenance", maintenance);
                model.addAttribute("vehicules", vehiculeRepository.findAll());
                model.addAttribute("erreur", "Ce véhicule est déjà en maintenance.");
                return "maintenances/formulaire";
            }
        }
        service.planifier(maintenance);
        journalActionService.enregistrer(authentication.getName(), "Modification", "Maintenance #" + id);
        return "redirect:/maintenances";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable String id, Authentication authentication) {
        Maintenance maintenance = repository.findById(id).orElseThrow();
        if (maintenance.getVehicule() != null
                && maintenance.getDateFin() == null
                && maintenance.getVehicule().getStatut() == StatutVehicule.EN_MAINTENANCE) {
            maintenance.getVehicule().setStatut(StatutVehicule.DISPONIBLE);
            vehiculeRepository.save(maintenance.getVehicule());
        }
        repository.delete(maintenance);
        journalActionService.enregistrer(authentication.getName(), "Suppression", "Maintenance #" + id);
        return "redirect:/maintenances";
    }
}
