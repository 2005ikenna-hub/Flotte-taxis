package ci.inptic.flottetaxis.repository;

import ci.inptic.flottetaxis.entity.JournalConduite;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JournalConduiteRepository extends JpaRepository<JournalConduite, Long> {
    boolean existsByChauffeurIdAndDateFinIsNull(Long chauffeurId);
    boolean existsByVehiculeIdAndDateFinIsNull(Long vehiculeId);
    @EntityGraph(attributePaths = {"chauffeur", "vehicule"})
    Optional<JournalConduite> findWithDetailsById(Long id);
    Optional<JournalConduite> findFirstByChauffeurIdAndVehiculeIdAndDateFinIsNull(
            Long chauffeurId, Long vehiculeId);
    List<JournalConduite> findAllByOrderByDateDebutDesc();
    List<JournalConduite> findByDateFinIsNullOrderByDateDebutDesc();
    List<JournalConduite> findByChauffeurNomUtilisateurOrderByDateDebutDesc(String nomUtilisateur);
    List<JournalConduite> findByChauffeurNomUtilisateurAndDateFinIsNullOrderByDateDebutDesc(String nomUtilisateur);
}
