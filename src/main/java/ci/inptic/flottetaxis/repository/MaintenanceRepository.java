package ci.inptic.flottetaxis.repository;

import ci.inptic.flottetaxis.entity.Maintenance;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaintenanceRepository extends JpaRepository<Maintenance, Long> {
}
