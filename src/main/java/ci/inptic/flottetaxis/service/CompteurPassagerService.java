package ci.inptic.flottetaxis.service;

import ci.inptic.flottetaxis.entity.Course;
import ci.inptic.flottetaxis.entity.DirectionPassager;
import ci.inptic.flottetaxis.entity.EvenementPassager;
import ci.inptic.flottetaxis.entity.PortePassager;
import ci.inptic.flottetaxis.exception.CompteurPassagerException;
import ci.inptic.flottetaxis.exception.ResourceNotFoundException;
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
    public EvenementPassager enregistrer(Long courseId, PortePassager porte,
                                        DirectionPassager direction, String utilisateur) {
        Course course = courseRepository.findByIdForUpdate(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course introuvable."));

        if (direction == DirectionPassager.SORTIE && course.getPassagersALord() == 0) {
            throw new CompteurPassagerException("Aucun passager n'est actuellement à bord.");
        }

        if (direction == DirectionPassager.ENTREE) {
            course.setPassagersTransportes(course.getPassagersTransportes() + 1);
            course.setPassagersALord(course.getPassagersALord() + 1);
        } else {
            course.setPassagersSortis(course.getPassagersSortis() + 1);
            course.setPassagersALord(course.getPassagersALord() - 1);
        }
        courseRepository.save(course);

        EvenementPassager evenement = new EvenementPassager();
        evenement.setCourse(course);
        evenement.setPorte(porte);
        evenement.setDirection(direction);
        evenement.setEnregistrePar(utilisateur);
        return evenementRepository.save(evenement);
    }
}
