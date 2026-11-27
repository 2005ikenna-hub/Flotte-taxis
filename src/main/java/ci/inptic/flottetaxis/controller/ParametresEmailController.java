package ci.inptic.flottetaxis.controller;

import ci.inptic.flottetaxis.service.NotificationEmailService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/parametres/email")
@PreAuthorize("hasRole('GESTIONNAIRE')")
public class ParametresEmailController {
    private final NotificationEmailService emailService;

    public ParametresEmailController(NotificationEmailService emailService) {
        this.emailService = emailService;
    }

    @GetMapping
    public String afficher(Model model) {
        model.addAttribute("configuration", emailService.configuration());
        return "parametres/email";
    }

    @PostMapping("/tester")
    public String tester(RedirectAttributes redirectAttributes) {
        var resultat = emailService.envoyerEmailTest();
        redirectAttributes.addFlashAttribute(
                resultat.envoye() ? "message" : "erreur", resultat.message());
        return "redirect:/parametres/email";
    }
}
