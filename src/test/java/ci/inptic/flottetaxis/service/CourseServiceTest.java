package ci.inptic.flottetaxis.service;

import ci.inptic.flottetaxis.entity.Course;
import ci.inptic.flottetaxis.entity.Chauffeur;
import ci.inptic.flottetaxis.entity.Vehicule;
import ci.inptic.flottetaxis.repository.CourseRepository;
import ci.inptic.flottetaxis.repository.JournalConduiteRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CourseServiceTest {
    @Mock
    CourseRepository courseRepository;

    @Mock
    JournalConduiteRepository journalRepository;

    @InjectMocks
    CourseService courseService;

    @Test
    void calculeTarifAvecPrixBaseEtDistance() {
        Course course = new Course();
        course.setPrixBase(new BigDecimal("500"));
        course.setPrixKilometre(new BigDecimal("100"));
        course.setKilometres(12);
        preparerRelations(course);
        when(courseRepository.save(any(Course.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(journalRepository.findFirstByChauffeurIdAndVehiculeIdAndDateFinIsNull("chauffeur-1", "vehicule-2"))
                .thenReturn(Optional.empty());

        Course resultat = courseService.enregistrer(course);

        assertEquals(new BigDecimal("1700"), resultat.getTarif());
    }

    @Test
    void calculeTarifSansPrixBase() {
        Course course = new Course();
        course.setPrixKilometre(new BigDecimal("150"));
        course.setKilometres(10);
        preparerRelations(course);
        when(courseRepository.save(any(Course.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(journalRepository.findFirstByChauffeurIdAndVehiculeIdAndDateFinIsNull("chauffeur-1", "vehicule-2"))
                .thenReturn(Optional.empty());

        Course resultat = courseService.enregistrer(course);

        assertEquals(new BigDecimal("1500"), resultat.getTarif());
    }

    @Test
    void refuseUneCourseDuChauffeurNonAffecteAuVehicule() {
        Course course = new Course();
        course.setPrixBase(BigDecimal.ZERO);
        course.setPrixKilometre(BigDecimal.ONE);
        course.setKilometres(5);
        preparerRelations(course);

        Chauffeur chauffeurAffecte = new Chauffeur();
        chauffeurAffecte.setId("chauffeur-3");
        course.getVehicule().setChauffeurAffecte(chauffeurAffecte);

        assertThrows(IllegalArgumentException.class, () -> courseService.enregistrer(course));
    }

    private void preparerRelations(Course course) {
        Chauffeur chauffeur = new Chauffeur();
        chauffeur.setId("chauffeur-1");
        course.setChauffeur(chauffeur);
        Vehicule vehicule = new Vehicule();
        vehicule.setId("vehicule-2");
        course.setVehicule(vehicule);
        course.setDateCourse(LocalDateTime.now());
    }
}
