package ci.inptic.flottetaxis.repository;

import ci.inptic.flottetaxis.entity.Versement;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface VersementRepository extends MongoRepository<Versement, String> {
}
