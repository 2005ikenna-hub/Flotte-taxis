package ci.inptic.flottetaxis.controller;

import ci.inptic.flottetaxis.entity.Chauffeur;
import ci.inptic.flottetaxis.repository.ChauffeurRepository;
import ci.inptic.flottetaxis.service.PhotoStorageService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/chauffeurs")
@PreAuthorize("hasRole('GESTIONNAIRE')")
public class ChauffeurController {
    private final ChauffeurRepository repository;
    private final PhotoStorageService photoStorageService;

    public ChauffeurController(ChauffeurRepository repository, PhotoStorageService photoStorageService) {
        this.repository = repository;
        this.photoStorageService = photoStorageService;
    }

    @GetMapping
    public String liste(@RequestParam(defaultValue = "") String recherche,
                        @RequestParam(defaultValue = "0") int page,
                        Model model) {
        var result = recherche.isBlank()
                ? repository.findAll(PageRequest.of(page, 10, Sort.by("nom").ascending()))
                : repository.findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(
                        recherche, recherche, PageRequest.of(page, 10, Sort.by("nom").ascending()));
        model.addAttribute("chauffeurs", result);
        model.addAttribute("recherche", recherche);
        return "chauffeurs/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        model.addAttribute("chauffeur", new Chauffeur());
        model.addAttribute("photoActuelle", null);
        return "chauffeurs/formulaire";
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public String enregistrer(@Valid @ModelAttribute("chauffeur") Chauffeur chauffeur,
                              BindingResult result,
                              @RequestParam(value = "photo", required = false) MultipartFile photo,
                              Model model) {
        String photoActuelle = chauffeur.getId() == null ? null
                : repository.findById(chauffeur.getId()).orElseThrow().getPhotoFilename();
        if (result.hasErrors()) {
            model.addAttribute("photoActuelle", photoActuelle);
            return "chauffeurs/formulaire";
        }

        String nouvellePhoto;
        try {
            nouvellePhoto = photoStorageService.store(photo);
        } catch (PhotoStorageService.InvalidPhotoException e) {
            model.addAttribute("photoActuelle", photoActuelle);
            model.addAttribute("photoError", e.getMessage());
            return "chauffeurs/formulaire";
        }
        chauffeur.setPhotoFilename(nouvellePhoto == null ? photoActuelle : nouvellePhoto);
        repository.save(chauffeur);
        if (nouvellePhoto != null && photoActuelle != null) {
            photoStorageService.delete(photoActuelle);
        }
        return "redirect:/chauffeurs";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable Long id, Model model) {
        Chauffeur chauffeur = repository.findById(id).orElseThrow();
        model.addAttribute("chauffeur", chauffeur);
        model.addAttribute("photoActuelle", chauffeur.getPhotoFilename());
        return "chauffeurs/formulaire";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable Long id) {
        String photo = repository.findById(id).orElseThrow().getPhotoFilename();
        repository.deleteById(id);
        photoStorageService.delete(photo);
        return "redirect:/chauffeurs";
    }
}
