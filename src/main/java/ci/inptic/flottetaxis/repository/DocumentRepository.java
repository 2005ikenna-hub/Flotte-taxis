package ci.inptic.flottetaxis.repository;

import ci.inptic.flottetaxis.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DocumentRepository extends JpaRepository<Document, Long> {
}
