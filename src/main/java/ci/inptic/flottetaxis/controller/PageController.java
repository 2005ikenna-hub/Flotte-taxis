package ci.inptic.flottetaxis.controller;

import ci.inptic.flottetaxis.dto.StatistiqueEntite;
import ci.inptic.flottetaxis.repository.*;
import ci.inptic.flottetaxis.service.JournalConduiteService;
import ci.inptic.flottetaxis.service.RentabiliteService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Controller
public class PageController {
    private final VehiculeRepository vehiculeRepository;
    private final ChauffeurRepository chauffeurRepository;
    private final CourseRepository courseRepository;
    private final VersementRepository versementRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final DocumentRepository documentRepository;
    private final JournalConduiteService journalConduiteService;
    private final RentabiliteService rentabiliteService;

    public PageController(VehiculeRepository vehiculeRepository,
                          ChauffeurRepository chauffeurRepository,
                          CourseRepository courseRepository,
                          VersementRepository versementRepository,
                          MaintenanceRepository maintenanceRepository,
                          DocumentRepository documentRepository,
                          JournalConduiteService journalConduiteService,
                          RentabiliteService rentabiliteService) {
        this.vehiculeRepository = vehiculeRepository;
        this.chauffeurRepository = chauffeurRepository;
        this.courseRepository = courseRepository;
        this.versementRepository = versementRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.documentRepository = documentRepository;
        this.journalConduiteService = journalConduiteService;
        this.rentabiliteService = rentabiliteService;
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
        model.addAttribute("statistiquesChauffeurs", statistiquesChauffeurs());
        model.addAttribute("statistiquesVehicules", statistiquesVehicules());
        model.addAttribute("rentabiliteVehicules", rentabiliteService.calculerParVehicule());
        return "dashboard";
    }

    private List<StatistiqueEntite> statistiquesChauffeurs() {
        List<StatistiqueEntite> statistiques = new ArrayList<>();
        chauffeurRepository.findAll().forEach(chauffeur -> statistiques.add(new StatistiqueEntite(
                chauffeur.getPrenom() + " " + chauffeur.getNom(),
                courseRepository.countByChauffeurId(chauffeur.getId()),
                courseRepository.totalKilometresDuChauffeur(chauffeur.getId()),
                valeurRecette(courseRepository.recetteDuChauffeur(chauffeur.getId()))
        )));
        return statistiques;
    }

    private List<StatistiqueEntite> statistiquesVehicules() {
        List<StatistiqueEntite> statistiques = new ArrayList<>();
        vehiculeRepository.findAll().forEach(vehicule -> statistiques.add(new StatistiqueEntite(
                vehicule.getImmatriculation(),
                courseRepository.countByVehiculeId(vehicule.getId()),
                courseRepository.totalKilometresDuVehicule(vehicule.getId()),
                valeurRecette(courseRepository.recetteDuVehicule(vehicule.getId()))
        )));
        return statistiques;
    }

    private BigDecimal valeurRecette(BigDecimal recette) {
        return recette == null ? BigDecimal.ZERO : recette;
    }
}
