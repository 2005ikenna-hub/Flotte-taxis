package ci.inptic.flottetaxis.controller;

import ci.inptic.flottetaxis.entity.Maintenance;
import ci.inptic.flottetaxis.entity.StatutVehicule;
import ci.inptic.flottetaxis.repository.MaintenanceRepository;
import ci.inptic.flottetaxis.repository.VehiculeRepository;
import ci.inptic.flottetaxis.service.MaintenanceService;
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

    public MaintenanceController(MaintenanceRepository repository, MaintenanceService service,
                                 VehiculeRepository vehiculeRepository) {
        this.repository = repository;
        this.service = service;
        this.vehiculeRepository = vehiculeRepository;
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
    public String enregistrer(@ModelAttribute("maintenance") Maintenance maintenance, Model model) {
        if (maintenance.getVehicule() != null
                && maintenance.getVehicule().getStatut() == StatutVehicule.EN_MAINTENANCE) {
            model.addAttribute("maintenance", maintenance);
            model.addAttribute("vehicules", vehiculeRepository.findAll());
            model.addAttribute("erreur", "Ce véhicule est déjà en maintenance.");
            return "maintenances/formulaire";
        }
        service.planifier(maintenance);
        return "redirect:/maintenances";
    }

    @PostMapping("/{id}/terminer")
    public String terminer(@PathVariable Long id) {
        Maintenance maintenance = repository.findById(id).orElseThrow();
        maintenance.setDateFin(java.time.LocalDate.now());
        service.terminer(maintenance);
        return "redirect:/maintenances";
    }
}
