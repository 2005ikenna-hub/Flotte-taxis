package ci.inptic.flottetaxis.service;

import ci.inptic.flottetaxis.entity.Course;
import ci.inptic.flottetaxis.entity.DirectionPassager;
import ci.inptic.flottetaxis.entity.EvenementPassager;
import ci.inptic.flottetaxis.entity.PortePassager;
import ci.inptic.flottetaxis.exception.CompteurPassagerException;
import ci.inptic.flottetaxis.repository.CourseRepository;
import ci.inptic.flottetaxis.repository.EvenementPassagerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompteurPassagerServiceTest {
    @Mock
    CourseRepository courseRepository;

    @Mock
    EvenementPassagerRepository evenementRepository;

    @InjectMocks
    CompteurPassagerService service;

    private Course course;

    @BeforeEach
    void preparerCourse() {
        course = new Course();
    }

    @Test
    void entreeAugmenteLeTotalEtLeNombreABord() {
        when(courseRepository.enregistrerPassageAtomique("course-1", DirectionPassager.ENTREE))
                .thenAnswer(invocation -> {
                    course.setPassagersTransportes(course.getPassagersTransportes() + 1);
                    course.setPassagersALord(course.getPassagersALord() + 1);
                    return course;
                });
        when(evenementRepository.save(any(EvenementPassager.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        EvenementPassager evenement = service.enregistrer(
                "course-1", PortePassager.AVANT_DROITE, DirectionPassager.ENTREE, "chauffeur");

        assertEquals(1, course.getPassagersTransportes());
        assertEquals(1, course.getPassagersALord());
        assertEquals(PortePassager.AVANT_DROITE, evenement.getPorte());
        assertEquals("chauffeur", evenement.getEnregistrePar());
    }

    @Test
    void sortieDiminueLeNombreABordSansModifierLeTotalTransportes() {
        course.setPassagersTransportes(2);
        course.setPassagersALord(1);
        when(courseRepository.enregistrerPassageAtomique("course-1", DirectionPassager.SORTIE))
                .thenAnswer(invocation -> {
                    course.setPassagersSortis(course.getPassagersSortis() + 1);
                    course.setPassagersALord(course.getPassagersALord() - 1);
                    return course;
                });
        when(evenementRepository.save(any(EvenementPassager.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.enregistrer("course-1", PortePassager.ARRIERE_DROITE, DirectionPassager.SORTIE, "chauffeur");

        assertEquals(2, course.getPassagersTransportes());
        assertEquals(1, course.getPassagersSortis());
        assertEquals(0, course.getPassagersALord());
    }

    @Test
    void refuseUneSortieQuandAucunPassagerNestABord() {
        when(courseRepository.enregistrerPassageAtomique("course-1", DirectionPassager.SORTIE))
                .thenThrow(new CompteurPassagerException("Aucun passager n'est actuellement à bord."));
        assertThrows(CompteurPassagerException.class, () ->
                service.enregistrer("course-1", PortePassager.ARRIERE_GAUCHE, DirectionPassager.SORTIE, "chauffeur"));

        verify(evenementRepository, never()).save(any(EvenementPassager.class));
    }
}
