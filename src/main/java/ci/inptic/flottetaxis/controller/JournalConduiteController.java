package ci.inptic.flottetaxis.controller;

import ci.inptic.flottetaxis.dto.DemarrageForm;
import ci.inptic.flottetaxis.dto.FinJourneeForm;
import ci.inptic.flottetaxis.entity.JournalConduite;
import ci.inptic.flottetaxis.exception.ResourceNotFoundException;
import ci.inptic.flottetaxis.repository.ChauffeurRepository;
import ci.inptic.flottetaxis.repository.JournalConduiteRepository;
import ci.inptic.flottetaxis.repository.VehiculeRepository;
import ci.inptic.flottetaxis.service.JournalConduiteService;
import ci.inptic.flottetaxis.service.NotificationEmailService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Controller
@RequestMapping("/journees")
@PreAuthorize("hasAnyRole('GESTIONNAIRE', 'CHAUFFEUR')")
public class JournalConduiteController {
    private final JournalConduiteService journalService;
    private final JournalConduiteRepository journalRepository;
    private final ChauffeurRepository chauffeurRepository;
    private final VehiculeRepository vehiculeRepository;
    private final NotificationEmailService emailService;

    public JournalConduiteController(JournalConduiteService journalService,
                                     JournalConduiteRepository journalRepository,
                                     ChauffeurRepository chauffeurRepository,
                                     VehiculeRepository vehiculeRepository,
                                     NotificationEmailService emailService) {
        this.journalService = journalService;
        this.journalRepository = journalRepository;
        this.chauffeurRepository = chauffeurRepository;
        this.vehiculeRepository = vehiculeRepository;
        this.emailService = emailService;
    }

    @GetMapping
    public String liste(Model model, Authentication authentication) {
        boolean gestionnaire = estGestionnaire(authentication);
        List<JournalConduite> journees = gestionnaire
                ? journalService.historique()
                : journalRepository.findByChauffeurNomUtilisateurOrderByDateDebutDesc(authentication.getName());
        List<JournalConduite> journeesEnCours = gestionnaire
                ? journalService.enCours()
                : journalRepository.findByChauffeurNomUtilisateurAndDateFinIsNullOrderByDateDebutDesc(authentication.getName());
        model.addAttribute("journees", journees);
        model.addAttribute("journeesEnCours", journeesEnCours);
        List<JournalConduite> toutesLesJournees = new ArrayList<>(journees);
        toutesLesJournees.addAll(journeesEnCours);
        model.addAttribute("recettesParJournee", journalService.recettes(toutesLesJournees));
        model.addAttribute("chauffeurs", gestionnaire
                ? chauffeurRepository.findAll()
                : chauffeurRepository.findByNomUtilisateur(authentication.getName()).stream().toList());
        model.addAttribute("vehicules", vehiculeRepository.findByStatutOrderByImmatriculationAsc(
                ci.inptic.flottetaxis.entity.StatutVehicule.DISPONIBLE));
        model.addAttribute("demarrageForm", new DemarrageForm());
        return "journees/liste";
    }

    @PostMapping("/demarrer")
    @PreAuthorize("hasAnyRole('CHAUFFEUR', 'GESTIONNAIRE')")
    public String demarrer(@Valid @ModelAttribute("demarrageForm") DemarrageForm form,
                           BindingResult result, Model model,
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("erreur", "Sélectionnez un chauffeur, un véhicule et des relevés valides.");
            return "redirect:/journees";
        }
        try {
            verifierChauffeur(authentication, form.getChauffeurId());
            JournalConduite journal = journalService.demarrer(
                    form.getChauffeurId(), form.getVehiculeId(),
                    form.getKilometrageDepart(), form.getCarburantDepart());
            var resultatEmail = emailService.notifierDemarrage(journal);
            redirectAttributes.addFlashAttribute("message",
                    "Départ enregistré. " + resultatEmail.message());
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
        }
        return "redirect:/journees";
    }

    @PostMapping("/{id}/terminer")
    @PreAuthorize("hasAnyRole('CHAUFFEUR', 'GESTIONNAIRE')")
    public String terminer(@PathVariable Long id,
                           @Valid @ModelAttribute("finForm") FinJourneeForm form,
                           BindingResult result,
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            redirectAttributes.addFlashAttribute("erreur", "Saisissez un kilométrage final et un carburant valides.");
            return "redirect:/journees";
        }
        try {
            JournalConduite journee = journalRepository.findWithDetailsById(id)
                    .orElseThrow(() -> new ResourceNotFoundException("Journée de conduite introuvable."));
            verifierChauffeur(authentication, journee.getChauffeur().getId());
            BigDecimal recette = journalService.recetteDuJournal(id);
            JournalConduite journal = journalService.terminer(
                    id, form.getKilometrageFin(), form.getCarburantFin());
            var resultatEmail = emailService.notifierBilan(journal, recette);
            redirectAttributes.addFlashAttribute("message",
                    "Journée clôturée : " + journal.getKilometresParcourus()
                            + " km, " + journal.getPassagersTransportes() + " passager(s), recette brute "
                            + formaterMontant(recette) + " FCFA. "
                            + resultatEmail.message());
        } catch (IllegalArgumentException | ResourceNotFoundException exception) {
            redirectAttributes.addFlashAttribute("erreur", exception.getMessage());
        }
        return "redirect:/journees";
    }

    private void verifierChauffeur(Authentication authentication, Long chauffeurId) {
        boolean gestionnaire = estGestionnaire(authentication);
        if (!gestionnaire) {
            var chauffeur = chauffeurRepository.findById(chauffeurId)
                    .orElseThrow(() -> new ResourceNotFoundException("Chauffeur introuvable."));
            if (!authentication.getName().equals(chauffeur.getNomUtilisateur())) {
                throw new org.springframework.security.access.AccessDeniedException(
                        "Vous ne pouvez gérer que votre propre journée de conduite.");
            }
        }
    }

    private boolean estGestionnaire(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_GESTIONNAIRE"));
    }

    private String formaterMontant(BigDecimal montant) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.FRANCE);
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
        return format.format(montant);
    }
}
