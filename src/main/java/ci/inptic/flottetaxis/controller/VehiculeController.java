package ci.inptic.flottetaxis.controller;

import ci.inptic.flottetaxis.entity.StatutVehicule;
import ci.inptic.flottetaxis.entity.Vehicule;
import ci.inptic.flottetaxis.repository.ChauffeurRepository;
import ci.inptic.flottetaxis.repository.VehiculeRepository;
import ci.inptic.flottetaxis.service.PhotoStorageService;
import ci.inptic.flottetaxis.service.JournalActionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.security.core.Authentication;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequestMapping("/vehicules")
@PreAuthorize("hasRole('GESTIONNAIRE')")
public class VehiculeController {
    private static final Map<String, String> IMAGES_VEHICULES = Map.of(
            "toyota", "toyota-corolla.jpg",
            "hyundai", "hyundai.jpg",
            "nissan", "nissan.jpg",
            "suzuki", "suzuki.jpg"
    );

    private final VehiculeRepository repository;
    private final ChauffeurRepository chauffeurRepository;
    private final PhotoStorageService photoStorageService;
    private final JournalActionService journalActionService;

    public VehiculeController(VehiculeRepository repository, ChauffeurRepository chauffeurRepository,
                              PhotoStorageService photoStorageService,
                              JournalActionService journalActionService) {
        this.repository = repository;
        this.chauffeurRepository = chauffeurRepository;
        this.photoStorageService = photoStorageService;
        this.journalActionService = journalActionService;
    }

    @GetMapping
    public String liste(@RequestParam(defaultValue = "") String recherche,
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {
        var result = recherche.isBlank()
                ? repository.findAll(PageRequest.of(page, 10, Sort.by("immatriculation").ascending()))
                : repository.findByImmatriculationContainingIgnoreCaseOrMarqueContainingIgnoreCase(
                        recherche, recherche, PageRequest.of(page, 10, Sort.by("immatriculation").ascending()));
        model.addAttribute("vehicules", result);
        model.addAttribute("recherche", recherche);
        model.addAttribute("imagesVehicules", IMAGES_VEHICULES);
        return "vehicules/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("vehicule", new Vehicule());
        preparerFormulaire(model, null);
        return "vehicules/formulaire";
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String enregistrer(@Valid @ModelAttribute("vehicule") Vehicule vehicule,
                              BindingResult result,
                              @RequestParam(value = "photo", required = false) MultipartFile photo,
                              Model model, Authentication authentication) {
        String photoActuelle = vehicule.getId() == null ? null
                : repository.findById(vehicule.getId()).orElseThrow().getPhotoFilename();
        if (result.hasErrors()) {
            preparerFormulaire(model, photoActuelle);
            return "vehicules/formulaire";
        }
        if (vehicule.getId() == null
                && repository.findByImmatriculationIgnoreCase(vehicule.getImmatriculation()).isPresent()) {
            result.rejectValue("immatriculation", "unique", "Cette immatriculation existe déjà.");
            preparerFormulaire(model, photoActuelle);
            return "vehicules/formulaire";
        }
        if (vehicule.getChauffeurAffecte() != null
                && (vehicule.getStatut() == StatutVehicule.EN_MAINTENANCE
                || vehicule.getStatut() == StatutVehicule.HORS_SERVICE)) {
            result.rejectValue("chauffeurAffecte", "affectation",
                    "Un véhicule en maintenance ou hors service ne peut pas être affecté.");
            preparerFormulaire(model, photoActuelle);
            return "vehicules/formulaire";
        }
        if (vehicule.getStatut() == StatutVehicule.AFFECTE
                && vehicule.getChauffeurAffecte() == null) {
            result.rejectValue("chauffeurAffecte", "required",
                    "Sélectionnez le chauffeur affecté à ce véhicule.");
            preparerFormulaire(model, photoActuelle);
            return "vehicules/formulaire";
        }

        String nouvellePhoto;
        try {
            nouvellePhoto = photoStorageService.store(photo);
        } catch (PhotoStorageService.InvalidPhotoException e) {
            preparerFormulaire(model, photoActuelle);
            model.addAttribute("photoError", e.getMessage());
            return "vehicules/formulaire";
        }
        vehicule.setPhotoFilename(nouvellePhoto == null ? photoActuelle : nouvellePhoto);
        boolean modification = vehicule.getId() != null;
        Vehicule vehiculeEnregistre = repository.save(vehicule);
        journalActionService.enregistrer(authentication.getName(),
                modification ? "Modification" : "Création",
                "Véhicule #" + vehiculeEnregistre.getId());
        if (nouvellePhoto != null && photoActuelle != null) {
            photoStorageService.delete(photoActuelle);
        }
        return "redirect:/vehicules";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable String id, Model model) {
        Vehicule vehicule = repository.findById(id).orElseThrow();
        model.addAttribute("vehicule", vehicule);
        preparerFormulaire(model, vehicule.getPhotoFilename());
        return "vehicules/formulaire";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable String id, Authentication authentication) {
        String photo = repository.findById(id).orElseThrow().getPhotoFilename();
        repository.deleteById(id);
        photoStorageService.delete(photo);
        journalActionService.enregistrer(authentication.getName(), "Suppression", "Véhicule #" + id);
        return "redirect:/vehicules";
    }

    private void preparerFormulaire(Model model, String photoActuelle) {
        model.addAttribute("statuts", StatutVehicule.values());
        model.addAttribute("chauffeurs", chauffeurRepository.findAll());
        model.addAttribute("photoActuelle", photoActuelle);
    }
}
