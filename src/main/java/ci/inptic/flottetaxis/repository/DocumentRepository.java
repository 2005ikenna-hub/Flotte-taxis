package ci.inptic.flottetaxis.repository;

import ci.inptic.flottetaxis.entity.Document;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DocumentRepository extends MongoRepository<Document, String> {
}
