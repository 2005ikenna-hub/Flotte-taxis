package ci.inptic.flottetaxis.repository;

import ci.inptic.flottetaxis.entity.JournalAction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JournalActionRepository extends JpaRepository<JournalAction, Long> {
    List<JournalAction> findAllByOrderByDateActionDesc();
}
