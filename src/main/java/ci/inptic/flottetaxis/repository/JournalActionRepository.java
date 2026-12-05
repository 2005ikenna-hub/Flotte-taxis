package ci.inptic.flottetaxis.repository;

import ci.inptic.flottetaxis.entity.JournalAction;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface JournalActionRepository extends MongoRepository<JournalAction, String> {
    List<JournalAction> findAllByOrderByDateActionDesc();
}
