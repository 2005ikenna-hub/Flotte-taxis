package ci.inptic.flottetaxis.service;

import ci.inptic.flottetaxis.entity.Course;
import ci.inptic.flottetaxis.entity.DirectionPassager;
import ci.inptic.flottetaxis.entity.EvenementPassager;
import ci.inptic.flottetaxis.entity.PortePassager;
import ci.inptic.flottetaxis.repository.CourseRepository;
import ci.inptic.flottetaxis.repository.EvenementPassagerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CompteurPassagerService {
    private final CourseRepository courseRepository;
    private final EvenementPassagerRepository evenementRepository;

    public CompteurPassagerService(CourseRepository courseRepository,
                                   EvenementPassagerRepository evenementRepository) {
        this.courseRepository = courseRepository;
        this.evenementRepository = evenementRepository;
    }

    @Transactional
    public EvenementPassager enregistrer(String courseId, PortePassager porte,
                                        DirectionPassager direction, String utilisateur) {
        Course course = courseRepository.enregistrerPassageAtomique(courseId, direction);

        EvenementPassager evenement = new EvenementPassager();
        evenement.setCourse(course);
        evenement.setPorte(porte);
        evenement.setDirection(direction);
        evenement.setEnregistrePar(utilisateur);
        return evenementRepository.save(evenement);
    }
}
