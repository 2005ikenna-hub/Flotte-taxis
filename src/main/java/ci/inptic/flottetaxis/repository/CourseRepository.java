package ci.inptic.flottetaxis.repository;

import ci.inptic.flottetaxis.dto.RecetteJournee;
import ci.inptic.flottetaxis.entity.Course;
import ci.inptic.flottetaxis.entity.DirectionPassager;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface CourseRepository extends MongoRepository<Course, String>, CourseRepositoryCustom {
    default List<Course> findAllByChauffeurNomUtilisateurOrderByDateCourseDesc(String nomUtilisateur) {
        return findAll().stream()
                .filter(course -> course.getChauffeur() != null
                        && nomUtilisateur.equals(course.getChauffeur().getNomUtilisateur()))
                .sorted(java.util.Comparator.comparing(Course::getDateCourse,
                        java.util.Comparator.nullsLast(java.util.Comparator.reverseOrder())))
                .toList();
    }

    default Long totalKilometresDuJournal(String journalId) {
        return coursesDuJournal(journalId).stream().mapToLong(course ->
                course.getKilometres() == null ? 0 : course.getKilometres()).sum();
    }

    default Long totalPassagersDuJournal(String journalId) {
        return coursesDuJournal(journalId).stream().mapToLong(Course::getPassagersTransportes).sum();
    }

    default Long nombreCoursesDuJournal(String journalId) {
        return (long) coursesDuJournal(journalId).size();
    }

    default List<RecetteJournee> recettesDesJournees(Collection<String> journalIds) {
        return journalIds.stream()
                .map(id -> new RecetteJournee(id, recetteDuJournal(id)))
                .filter(recette -> recette.montant().signum() > 0)
                .toList();
    }

    default BigDecimal recetteDuJournal(String journalId) {
        return coursesDuJournal(journalId).stream()
                .filter(course -> course.getDateCourse() == null
                        || !course.getDateCourse().isAfter(java.time.LocalDateTime.now()))
                .map(Course::getTarif).filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    default BigDecimal recetteJourneeEnCoursDuChauffeur(String nomUtilisateur) {
        return findAll().stream()
                .filter(course -> course.getChauffeur() != null
                        && nomUtilisateur.equals(course.getChauffeur().getNomUtilisateur()))
                .filter(course -> course.getJournalConduite() != null
                        && course.getJournalConduite().isEnCours())
                .filter(course -> course.getDateCourse() == null
                        || !course.getDateCourse().isAfter(java.time.LocalDateTime.now()))
                .map(Course::getTarif).filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    default Long countByChauffeurId(String chauffeurId) {
        return findAll().stream().filter(course -> course.getChauffeur() != null
                && chauffeurId.equals(course.getChauffeur().getId())).count();
    }

    default Long totalKilometresDuChauffeur(String chauffeurId) {
        return findAll().stream().filter(course -> course.getChauffeur() != null
                        && chauffeurId.equals(course.getChauffeur().getId()))
                .mapToLong(course -> course.getKilometres() == null ? 0 : course.getKilometres()).sum();
    }

    default BigDecimal recetteDuChauffeur(String chauffeurId) {
        return findAll().stream().filter(course -> course.getChauffeur() != null
                        && chauffeurId.equals(course.getChauffeur().getId()))
                .map(Course::getTarif).filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    default Long countByVehiculeId(String vehiculeId) {
        return findAll().stream().filter(course -> course.getVehicule() != null
                && vehiculeId.equals(course.getVehicule().getId())).count();
    }

    default Long totalKilometresDuVehicule(String vehiculeId) {
        return findAll().stream().filter(course -> course.getVehicule() != null
                        && vehiculeId.equals(course.getVehicule().getId()))
                .mapToLong(course -> course.getKilometres() == null ? 0 : course.getKilometres()).sum();
    }

    default BigDecimal recetteDuVehicule(String vehiculeId) {
        return findAll().stream().filter(course -> course.getVehicule() != null
                        && vehiculeId.equals(course.getVehicule().getId()))
                .map(Course::getTarif).filter(java.util.Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private List<Course> coursesDuJournal(String journalId) {
        return findAll().stream().filter(course -> course.getJournalConduite() != null
                && journalId.equals(course.getJournalConduite().getId())).toList();
    }
}
