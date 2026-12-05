package ci.inptic.flottetaxis.repository;

import ci.inptic.flottetaxis.entity.Maintenance;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MaintenanceRepository extends MongoRepository<Maintenance, String> {
}
