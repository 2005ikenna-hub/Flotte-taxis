package ci.inptic.flottetaxis.repository;

import ci.inptic.flottetaxis.entity.EvenementPassager;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface EvenementPassagerRepository extends MongoRepository<EvenementPassager, String> {
    default List<EvenementPassager> findByCourseIdOrderByDateHeureDesc(String courseId) {
        return findAll().stream().filter(evenement -> evenement.getCourse() != null
                        && courseId.equals(evenement.getCourse().getId()))
                .sorted(java.util.Comparator.comparing(EvenementPassager::getDateHeure).reversed())
                .toList();
    }
}
