package ci.inptic.flottetaxis.repository;

import ci.inptic.flottetaxis.entity.EvenementPassager;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EvenementPassagerRepository extends JpaRepository<EvenementPassager, Long> {
    List<EvenementPassager> findByCourseIdOrderByDateHeureDesc(Long courseId);
}
