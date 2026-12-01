package ci.inptic.flottetaxis.controller;

import ci.inptic.flottetaxis.service.JournalActionService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/journal-actions")
@PreAuthorize("hasRole('GESTIONNAIRE')")
public class JournalActionController {
    private final JournalActionService service;

    public JournalActionController(JournalActionService service) {
        this.service = service;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("actions", service.historique());
        return "journal-actions/liste";
    }
}
