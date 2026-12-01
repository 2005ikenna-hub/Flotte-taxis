package ci.inptic.flottetaxis.controller;

import ci.inptic.flottetaxis.entity.Chauffeur;
import ci.inptic.flottetaxis.entity.Course;
import ci.inptic.flottetaxis.entity.DirectionPassager;
import ci.inptic.flottetaxis.entity.PortePassager;
import ci.inptic.flottetaxis.repository.ChauffeurRepository;
import ci.inptic.flottetaxis.repository.CourseRepository;
import ci.inptic.flottetaxis.repository.EvenementPassagerRepository;
import ci.inptic.flottetaxis.repository.VehiculeRepository;
import ci.inptic.flottetaxis.exception.CompteurPassagerException;
import ci.inptic.flottetaxis.exception.ResourceNotFoundException;
import ci.inptic.flottetaxis.service.CompteurPassagerService;
import ci.inptic.flottetaxis.service.CourseService;
import ci.inptic.flottetaxis.service.NotificationEmailService;
import ci.inptic.flottetaxis.service.JournalActionService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/courses")
@PreAuthorize("hasAnyRole('GESTIONNAIRE', 'CHAUFFEUR')")
public class CourseController {
    private final CourseRepository repository;
    private final CourseService service;
    private final ChauffeurRepository chauffeurRepository;
    private final VehiculeRepository vehiculeRepository;
    private final CompteurPassagerService compteurService;
    private final EvenementPassagerRepository evenementRepository;
    private final NotificationEmailService emailService;
    private final JournalActionService journalActionService;

    public CourseController(CourseRepository repository, CourseService service,
                            ChauffeurRepository chauffeurRepository,
                            VehiculeRepository vehiculeRepository,
                            CompteurPassagerService compteurService,
                            EvenementPassagerRepository evenementRepository,
                            NotificationEmailService emailService,
                            JournalActionService journalActionService) {
        this.repository = repository;
        this.service = service;
        this.chauffeurRepository = chauffeurRepository;
        this.vehiculeRepository = vehiculeRepository;
        this.compteurService = compteurService;
        this.evenementRepository = evenementRepository;
        this.emailService = emailService;
        this.journalActionService = journalActionService;
    }

    @GetMapping
    public String liste(Model model, Authentication authentication) {
        boolean gestionnaire = estGestionnaire(authentication);
        model.addAttribute("courses", gestionnaire
                ? repository.findAll()
                : repository.findAllByChauffeurNomUtilisateurOrderByDateCourseDesc(authentication.getName()));
        if (!gestionnaire) {
            BigDecimal recette = repository.recetteJourneeEnCoursDuChauffeur(authentication.getName());
            model.addAttribute("recetteJournee", recette == null ? BigDecimal.ZERO : recette);
        }
        return "courses/liste";
    }

    @GetMapping("/{id}/compteur")
    public String compteur(@PathVariable Long id, Model model, Authentication authentication) {
        Course course = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course introuvable."));
        verifierAccesCourse(authentication, course);
        model.addAttribute("course", course);
        model.addAttribute("portes", PortePassager.values());
        model.addAttribute("evenements",
                evenementRepository.findByCourseIdOrderByDateHeureDesc(id));
        return "courses/compteur";
    }

    @PostMapping("/{id}/compteur")
    @PreAuthorize("hasAnyRole('CHAUFFEUR', 'GESTIONNAIRE')")
    public String enregistrerPassager(@PathVariable Long id,
                                      @RequestParam PortePassager porte,
                                      @RequestParam DirectionPassager direction,
                                      Authentication authentication,
                                      RedirectAttributes redirectAttributes) {
        try {
            Course course = repository.findById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Course introuvable."));
            verifierAccesCourse(authentication, course);
            compteurService.enregistrer(id, porte, direction, authentication.getName());
            redirectAttributes.addFlashAttribute("message",
                    direction == DirectionPassager.ENTREE
                            ? "Entrée enregistrée dans le compteur."
                            : "Sortie enregistrée dans le compteur.");
        } catch (CompteurPassagerException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
        }
        return "redirect:/courses/" + id + "/compteur";
    }

    @GetMapping("/nouvelle")
    @PreAuthorize("hasAnyRole('CHAUFFEUR', 'GESTIONNAIRE')")
    public String nouvelle(Model model, Authentication authentication) {
        Course course = new Course();
        course.setDateCourse(LocalDateTime.now());
        model.addAttribute("course", course);
        model.addAttribute("chauffeurs", chauffeursDisponibles(authentication));
        model.addAttribute("vehicules", vehiculeRepository.findAll());
        return "courses/formulaire";
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('CHAUFFEUR', 'GESTIONNAIRE')")
    public String enregistrer(@Valid @ModelAttribute("course") Course course,
                              BindingResult result, Model model, Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors() || !chauffeurAutorise(authentication, course.getChauffeur())) {
            if (!chauffeurAutorise(authentication, course.getChauffeur())) {
                result.reject("course.chauffeur", "Vous ne pouvez enregistrer une course qu'au nom de votre profil chauffeur.");
            }
            model.addAttribute("chauffeurs", chauffeursDisponibles(authentication));
            model.addAttribute("vehicules", vehiculeRepository.findAll());
            return "courses/formulaire";
        }
        Course courseEnregistree = service.enregistrer(course);
        journalActionService.enregistrer(authentication.getName(), "Création", "Course #" + courseEnregistree.getId());
        var resultatEmail = emailService.notifierCourseTerminee(courseEnregistree);
        if (resultatEmail.envoye()) {
            redirectAttributes.addFlashAttribute("message",
                    "Course enregistrée. Un email de fin de course a été envoyé au propriétaire.");
        } else {
            redirectAttributes.addFlashAttribute("avertissement",
                    "Course enregistrée, mais l’email de fin de course n’a pas été envoyé. "
                            + resultatEmail.message());
        }
        return "redirect:/courses";
    }

    @PostMapping("/{id}/supprimer")
    @PreAuthorize("hasRole('GESTIONNAIRE')")
    public String supprimer(@PathVariable Long id, Authentication authentication) {
        repository.deleteById(id);
        journalActionService.enregistrer(authentication.getName(), "Suppression", "Course #" + id);
        return "redirect:/courses";
    }

    private boolean estGestionnaire(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_GESTIONNAIRE"));
    }

    private java.util.List<Chauffeur> chauffeursDisponibles(Authentication authentication) {
        if (estGestionnaire(authentication)) {
            return chauffeurRepository.findAll();
        }
        return chauffeurRepository.findByNomUtilisateur(authentication.getName()).stream().toList();
    }

    private boolean chauffeurAutorise(Authentication authentication,
                                      Chauffeur chauffeur) {
        return chauffeur != null && (estGestionnaire(authentication)
                || authentication.getName().equals(chauffeur.getNomUtilisateur()));
    }

    private void verifierAccesCourse(Authentication authentication, Course course) {
        if (!chauffeurAutorise(authentication, course.getChauffeur())) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "Vous ne pouvez consulter que les courses de votre profil chauffeur.");
        }
    }
}
