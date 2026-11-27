package ci.inptic.flottetaxis.repository;

import ci.inptic.flottetaxis.entity.Versement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VersementRepository extends JpaRepository<Versement, Long> {
}
