package ci.inptic.flottetaxis.repository;

import ci.inptic.flottetaxis.entity.Chauffeur;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChauffeurRepository extends JpaRepository<Chauffeur, Long> {
    java.util.Optional<Chauffeur> findByNomUtilisateur(String nomUtilisateur);
    Page<Chauffeur> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(
            String nom, String prenom, Pageable pageable);
}
