package ci.inptic.flottetaxis.repository;

import ci.inptic.flottetaxis.entity.JournalConduite;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface JournalConduiteRepository extends MongoRepository<JournalConduite, String> {
    default boolean existsByChauffeurIdAndDateFinIsNull(String chauffeurId) {
        return findAll().stream().anyMatch(journal -> journal.getDateFin() == null
                && journal.getChauffeur() != null && chauffeurId.equals(journal.getChauffeur().getId()));
    }

    default boolean existsByVehiculeIdAndDateFinIsNull(String vehiculeId) {
        return findAll().stream().anyMatch(journal -> journal.getDateFin() == null
                && journal.getVehicule() != null && vehiculeId.equals(journal.getVehicule().getId()));
    }

    default Optional<JournalConduite> findWithDetailsById(String id) {
        return findById(id);
    }

    default Optional<JournalConduite> findFirstByChauffeurIdAndVehiculeIdAndDateFinIsNull(
            String chauffeurId, String vehiculeId) {
        return findAll().stream().filter(journal -> journal.getDateFin() == null
                && journal.getChauffeur() != null && chauffeurId.equals(journal.getChauffeur().getId())
                && journal.getVehicule() != null && vehiculeId.equals(journal.getVehicule().getId())).findFirst();
    }

    default List<JournalConduite> findAllByOrderByDateDebutDesc() {
        return findAll().stream().sorted(java.util.Comparator.comparing(JournalConduite::getDateDebut).reversed()).toList();
    }

    default List<JournalConduite> findByDateFinIsNullOrderByDateDebutDesc() {
        return findAllByOrderByDateDebutDesc().stream().filter(journal -> journal.getDateFin() == null).toList();
    }

    default List<JournalConduite> findByChauffeurNomUtilisateurOrderByDateDebutDesc(String nomUtilisateur) {
        return findAllByOrderByDateDebutDesc().stream().filter(journal -> journal.getChauffeur() != null
                && nomUtilisateur.equals(journal.getChauffeur().getNomUtilisateur())).toList();
    }

    default List<JournalConduite> findByChauffeurNomUtilisateurAndDateFinIsNullOrderByDateDebutDesc(
            String nomUtilisateur) {
        return findByChauffeurNomUtilisateurOrderByDateDebutDesc(nomUtilisateur).stream()
                .filter(journal -> journal.getDateFin() == null).toList();
    }
}
