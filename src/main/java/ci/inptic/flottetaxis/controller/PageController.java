package ci.inptic.flottetaxis.controller;

import ci.inptic.flottetaxis.repository.*;
import ci.inptic.flottetaxis.service.JournalConduiteService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {
    private final VehiculeRepository vehiculeRepository;
    private final ChauffeurRepository chauffeurRepository;
    private final CourseRepository courseRepository;
    private final VersementRepository versementRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final DocumentRepository documentRepository;
    private final JournalConduiteService journalConduiteService;

    public PageController(VehiculeRepository vehiculeRepository,
                          ChauffeurRepository chauffeurRepository,
                          CourseRepository courseRepository,
                          VersementRepository versementRepository,
                          MaintenanceRepository maintenanceRepository,
                          DocumentRepository documentRepository,
                          JournalConduiteService journalConduiteService) {
        this.vehiculeRepository = vehiculeRepository;
        this.chauffeurRepository = chauffeurRepository;
        this.courseRepository = courseRepository;
        this.versementRepository = versementRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.documentRepository = documentRepository;
        this.journalConduiteService = journalConduiteService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("vehicules", vehiculeRepository.findAll(Sort.by("immatriculation")));
        model.addAttribute("nombreVehicules", vehiculeRepository.count());
        model.addAttribute("nombreChauffeurs", chauffeurRepository.count());
        model.addAttribute("nombreCourses", courseRepository.count());
        model.addAttribute("nombreVersements", versementRepository.count());
        model.addAttribute("nombreMaintenances", maintenanceRepository.count());
        model.addAttribute("nombreDocuments", documentRepository.count());
        model.addAttribute("journeesEnCours", journalConduiteService.enCours().size());
        return "dashboard";
    }
}
