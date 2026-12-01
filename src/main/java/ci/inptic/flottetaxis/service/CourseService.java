package ci.inptic.flottetaxis.service;

import ci.inptic.flottetaxis.entity.Course;
import ci.inptic.flottetaxis.entity.StatutVehicule;
import ci.inptic.flottetaxis.repository.CourseRepository;
import ci.inptic.flottetaxis.repository.JournalConduiteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class CourseService {
    private final CourseRepository courseRepository;
    private final JournalConduiteRepository journalRepository;

    public CourseService(CourseRepository courseRepository, JournalConduiteRepository journalRepository) {
        this.courseRepository = courseRepository;
        this.journalRepository = journalRepository;
    }

    @Transactional
    public Course enregistrer(Course course) {
        BigDecimal prixBase = course.getPrixBase() == null ? BigDecimal.ZERO : course.getPrixBase();
        BigDecimal prixKm = course.getPrixKilometre() == null ? BigDecimal.ZERO : course.getPrixKilometre();
        int kilometres = course.getKilometres() == null ? 0 : course.getKilometres();
        if (course.getChauffeur() == null || course.getVehicule() == null || course.getDateCourse() == null) {
            throw new IllegalArgumentException("La course doit préciser le chauffeur, le véhicule et la date.");
        }
        if (course.getVehicule().getStatut() == StatutVehicule.EN_MAINTENANCE
                || course.getVehicule().getStatut() == StatutVehicule.HORS_SERVICE) {
            throw new IllegalArgumentException("Ce véhicule n'est pas disponible pour une course.");
        }
        if (course.getVehicule().getChauffeurAffecte() != null
                && !course.getVehicule().getChauffeurAffecte().getId().equals(course.getChauffeur().getId())) {
            throw new IllegalArgumentException("Cette course doit être enregistrée par le chauffeur affecté à ce véhicule.");
        }
        course.setTarif(prixBase.add(prixKm.multiply(BigDecimal.valueOf(kilometres))));
        journalRepository.findFirstByChauffeurIdAndVehiculeIdAndDateFinIsNull(
                        course.getChauffeur().getId(), course.getVehicule().getId())
                .filter(journal -> !course.getDateCourse().isBefore(journal.getDateDebut()))
                .ifPresent(course::setJournalConduite);
        return courseRepository.save(course);
    }
}
