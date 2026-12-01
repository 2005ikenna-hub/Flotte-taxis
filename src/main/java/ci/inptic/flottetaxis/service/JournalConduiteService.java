package ci.inptic.flottetaxis.service;

import ci.inptic.flottetaxis.dto.RecetteJournee;
import ci.inptic.flottetaxis.entity.JournalConduite;
import ci.inptic.flottetaxis.entity.StatutVehicule;
import ci.inptic.flottetaxis.exception.ResourceNotFoundException;
import ci.inptic.flottetaxis.repository.ChauffeurRepository;
import ci.inptic.flottetaxis.repository.CourseRepository;
import ci.inptic.flottetaxis.repository.JournalConduiteRepository;
import ci.inptic.flottetaxis.repository.VehiculeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class JournalConduiteService {
    private final JournalConduiteRepository journalRepository;
    private final ChauffeurRepository chauffeurRepository;
    private final VehiculeRepository vehiculeRepository;
    private final CourseRepository courseRepository;

    public JournalConduiteService(JournalConduiteRepository journalRepository,
                                  ChauffeurRepository chauffeurRepository,
                                  VehiculeRepository vehiculeRepository,
                                  CourseRepository courseRepository) {
        this.journalRepository = journalRepository;
        this.chauffeurRepository = chauffeurRepository;
        this.vehiculeRepository = vehiculeRepository;
        this.courseRepository = courseRepository;
    }

    @Transactional(readOnly = true)
    public List<JournalConduite> historique() {
        return journalRepository.findAllByOrderByDateDebutDesc();
    }

    @Transactional(readOnly = true)
    public List<JournalConduite> enCours() {
        return journalRepository.findByDateFinIsNullOrderByDateDebutDesc();
    }

    @Transactional(readOnly = true)
    public Map<Long, BigDecimal> recettes(List<JournalConduite> journees) {
        Set<Long> journalIds = new HashSet<>();
        journees.forEach(journee -> journalIds.add(journee.getId()));

        Map<Long, BigDecimal> recettes = new HashMap<>();
        journalIds.forEach(id -> recettes.put(id, BigDecimal.ZERO));
        if (!journalIds.isEmpty()) {
            for (RecetteJournee recette : courseRepository.recettesDesJournees(journalIds)) {
                recettes.put(recette.journalId(), recette.montant());
            }
        }
        return recettes;
    }

    @Transactional(readOnly = true)
    public BigDecimal recetteDuJournal(Long journalId) {
        BigDecimal recette = courseRepository.recetteDuJournal(journalId);
        return recette == null ? BigDecimal.ZERO : recette;
    }

    @Transactional
    public JournalConduite demarrer(Long chauffeurId, Long vehiculeId,
                                    int kilometrageDepart, int carburantDepart) {
        var chauffeur = chauffeurRepository.findById(chauffeurId)
                .orElseThrow(() -> new ResourceNotFoundException("Chauffeur introuvable."));
        var vehicule = vehiculeRepository.findById(vehiculeId)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable."));

        if (!chauffeur.isActif()) {
            throw new IllegalArgumentException("Ce chauffeur est inactif.");
        }
        if (vehicule.getStatut() == StatutVehicule.EN_MAINTENANCE
                || vehicule.getStatut() == StatutVehicule.HORS_SERVICE) {
            throw new IllegalArgumentException("Ce véhicule n'est pas disponible pour démarrer.");
        }
        if (vehicule.getChauffeurAffecte() != null
                && !vehicule.getChauffeurAffecte().getId().equals(chauffeurId)) {
            throw new IllegalArgumentException("Ce véhicule est affecté à un autre chauffeur.");
        }
        if (journalRepository.existsByChauffeurIdAndDateFinIsNull(chauffeurId)) {
            throw new IllegalArgumentException("Ce chauffeur a déjà une journée de conduite en cours.");
        }
        if (journalRepository.existsByVehiculeIdAndDateFinIsNull(vehiculeId)) {
            throw new IllegalArgumentException("Ce véhicule est déjà utilisé par une journée en cours.");
        }
        if (kilometrageDepart < 0 || (vehicule.getKilometrage() != null
                && kilometrageDepart < vehicule.getKilometrage())) {
            throw new IllegalArgumentException("Le kilométrage de départ doit être supérieur ou égal au dernier kilométrage connu.");
        }
        if (carburantDepart < 0 || carburantDepart > 100) {
            throw new IllegalArgumentException("Le carburant doit être compris entre 0 et 100 %.");
        }

        JournalConduite journal = new JournalConduite();
        journal.setDateDebut(LocalDateTime.now());
        journal.setKilometrageDepart(kilometrageDepart);
        journal.setCarburantDepart(carburantDepart);
        journal.setChauffeur(chauffeur);
        journal.setVehicule(vehicule);
        vehicule.setStatut(StatutVehicule.AFFECTE);
        vehicule.setChauffeurAffecte(chauffeur);
        vehiculeRepository.save(vehicule);
        return journalRepository.save(journal);
    }

    @Transactional
    public JournalConduite terminer(Long journalId, int kilometrageFin, int carburantFin) {
        JournalConduite journal = journalRepository.findWithDetailsById(journalId)
                .orElseThrow(() -> new ResourceNotFoundException("Journée de conduite introuvable."));
        if (!journal.isEnCours()) {
            throw new IllegalArgumentException("Cette journée de conduite est déjà terminée.");
        }
        if (kilometrageFin < journal.getKilometrageDepart()) {
            throw new IllegalArgumentException("Le kilométrage de fin ne peut pas être inférieur au kilométrage de départ.");
        }
        if (carburantFin < 0 || carburantFin > 100) {
            throw new IllegalArgumentException("Le carburant doit être compris entre 0 et 100 %.");
        }

        journal.setDateFin(LocalDateTime.now());
        journal.setKilometrageFin(kilometrageFin);
        journal.setCarburantFin(carburantFin);
        journal.setKilometresParcourus((long) kilometrageFin - journal.getKilometrageDepart());
        journal.setKilometresCourses(courseRepository.totalKilometresDuJournal(journalId));
        journal.setPassagersTransportes(courseRepository.totalPassagersDuJournal(journalId));
        journal.setNombreCourses(courseRepository.nombreCoursesDuJournal(journalId));
        journal.getVehicule().setKilometrage(kilometrageFin);
        journal.getVehicule().setStatut(StatutVehicule.DISPONIBLE);
        vehiculeRepository.save(journal.getVehicule());
        return journalRepository.save(journal);
    }
}
