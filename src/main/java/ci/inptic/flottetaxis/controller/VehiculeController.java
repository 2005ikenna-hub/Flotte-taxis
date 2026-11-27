package ci.inptic.flottetaxis.controller;

import ci.inptic.flottetaxis.entity.StatutVehicule;
import ci.inptic.flottetaxis.entity.Vehicule;
import ci.inptic.flottetaxis.repository.VehiculeRepository;
import ci.inptic.flottetaxis.service.PhotoStorageService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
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
    private final PhotoStorageService photoStorageService;

    public VehiculeController(VehiculeRepository repository, PhotoStorageService photoStorageService) {
        this.repository = repository;
        this.photoStorageService = photoStorageService;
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
                              Model model) {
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

        String nouvellePhoto;
        try {
            nouvellePhoto = photoStorageService.store(photo);
        } catch (PhotoStorageService.InvalidPhotoException e) {
            preparerFormulaire(model, photoActuelle);
            model.addAttribute("photoError", e.getMessage());
            return "vehicules/formulaire";
        }
        vehicule.setPhotoFilename(nouvellePhoto == null ? photoActuelle : nouvellePhoto);
        repository.save(vehicule);
        if (nouvellePhoto != null && photoActuelle != null) {
            photoStorageService.delete(photoActuelle);
        }
        return "redirect:/vehicules";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        Vehicule vehicule = repository.findById(id).orElseThrow();
        model.addAttribute("vehicule", vehicule);
        preparerFormulaire(model, vehicule.getPhotoFilename());
        return "vehicules/formulaire";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id) {
        String photo = repository.findById(id).orElseThrow().getPhotoFilename();
        repository.deleteById(id);
        photoStorageService.delete(photo);
        return "redirect:/vehicules";
    }

    private void preparerFormulaire(Model model, String photoActuelle) {
        model.addAttribute("statuts", StatutVehicule.values());
        model.addAttribute("photoActuelle", photoActuelle);
    }
}
