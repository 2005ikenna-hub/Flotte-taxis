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

import java.util.Optional;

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
        when(courseRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(course));
    }

    @Test
    void entreeAugmenteLeTotalEtLeNombreABord() {
        when(evenementRepository.save(any(EvenementPassager.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        EvenementPassager evenement = service.enregistrer(
                1L, PortePassager.AVANT_DROITE, DirectionPassager.ENTREE, "chauffeur");

        assertEquals(1, course.getPassagersTransportes());
        assertEquals(1, course.getPassagersALord());
        assertEquals(PortePassager.AVANT_DROITE, evenement.getPorte());
        assertEquals("chauffeur", evenement.getEnregistrePar());
        verify(courseRepository).save(course);
    }

    @Test
    void sortieDiminueLeNombreABordSansModifierLeTotalTransportes() {
        course.setPassagersTransportes(2);
        course.setPassagersALord(1);
        when(evenementRepository.save(any(EvenementPassager.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.enregistrer(1L, PortePassager.ARRIERE_DROITE, DirectionPassager.SORTIE, "chauffeur");

        assertEquals(2, course.getPassagersTransportes());
        assertEquals(1, course.getPassagersSortis());
        assertEquals(0, course.getPassagersALord());
    }

    @Test
    void refuseUneSortieQuandAucunPassagerNestABord() {
        assertThrows(CompteurPassagerException.class, () ->
                service.enregistrer(1L, PortePassager.ARRIERE_GAUCHE, DirectionPassager.SORTIE, "chauffeur"));

        verify(courseRepository, never()).save(any(Course.class));
        verify(evenementRepository, never()).save(any(EvenementPassager.class));
    }
}
