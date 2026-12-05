package ci.inptic.flottetaxis.service;

import ci.inptic.flottetaxis.entity.Course;
import ci.inptic.flottetaxis.entity.Maintenance;
import ci.inptic.flottetaxis.entity.Vehicule;
import ci.inptic.flottetaxis.repository.CourseRepository;
import ci.inptic.flottetaxis.repository.MaintenanceRepository;
import ci.inptic.flottetaxis.repository.VehiculeRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RentabiliteServiceTest {
    private final CourseRepository courses = mock(CourseRepository.class);
    private final MaintenanceRepository maintenances = mock(MaintenanceRepository.class);
    private final VehiculeRepository vehicules = mock(VehiculeRepository.class);
    private final RentabiliteService service = new RentabiliteService(courses, maintenances, vehicules);

    @Test
    void calculeLesRecettesMoinsLesMaintenancesSaisiesParVehicule() {
        Vehicule vehicule = new Vehicule();
        vehicule.setId("vehicule-1");
        vehicule.setImmatriculation("AB-123-CD");

        Course course = new Course();
        course.setVehicule(vehicule);
        course.setTarif(new BigDecimal("18000"));

        Maintenance maintenance = new Maintenance();
        maintenance.setVehicule(vehicule);
        maintenance.setCout(new BigDecimal("2500"));

        when(courses.findAll()).thenReturn(List.of(course));
        when(maintenances.findAll()).thenReturn(List.of(maintenance));
        when(vehicules.findAll()).thenReturn(List.of(vehicule));

        var resultat = service.calculerParVehicule().getFirst();

        assertEquals(new BigDecimal("18000"), resultat.recettes());
        assertEquals(new BigDecimal("2500"), resultat.coutsMaintenance());
        assertEquals(new BigDecimal("15500"), resultat.soldeApresMaintenance());
    }
}
