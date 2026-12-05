package ci.inptic.flottetaxis.service;

import ci.inptic.flottetaxis.dto.RentabiliteVehicule;
import ci.inptic.flottetaxis.repository.CourseRepository;
import ci.inptic.flottetaxis.repository.MaintenanceRepository;
import ci.inptic.flottetaxis.repository.VehiculeRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RentabiliteService {
    private final CourseRepository courseRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final VehiculeRepository vehiculeRepository;

    public RentabiliteService(CourseRepository courseRepository,
                              MaintenanceRepository maintenanceRepository,
                              VehiculeRepository vehiculeRepository) {
        this.courseRepository = courseRepository;
        this.maintenanceRepository = maintenanceRepository;
        this.vehiculeRepository = vehiculeRepository;
    }

    public List<RentabiliteVehicule> calculerParVehicule() {
        Map<String, BigDecimal> recettes = new HashMap<>();
        courseRepository.findAll().forEach(course -> {
            if (course.getVehicule() != null && course.getVehicule().getId() != null
                    && course.getTarif() != null) {
                recettes.merge(course.getVehicule().getId(), course.getTarif(), BigDecimal::add);
            }
        });

        Map<String, BigDecimal> coutsMaintenance = new HashMap<>();
        maintenanceRepository.findAll().forEach(maintenance -> {
            if (maintenance.getVehicule() != null && maintenance.getVehicule().getId() != null
                    && maintenance.getCout() != null) {
                coutsMaintenance.merge(maintenance.getVehicule().getId(),
                        maintenance.getCout(), BigDecimal::add);
            }
        });

        return vehiculeRepository.findAll().stream()
                .sorted(java.util.Comparator.comparing(
                        vehicule -> vehicule.getImmatriculation() == null ? "" : vehicule.getImmatriculation()))
                .map(vehicule -> {
                    BigDecimal recette = recettes.getOrDefault(vehicule.getId(), BigDecimal.ZERO);
                    BigDecimal cout = coutsMaintenance.getOrDefault(vehicule.getId(), BigDecimal.ZERO);
                    return new RentabiliteVehicule(vehicule.getImmatriculation(), recette, cout,
                            recette.subtract(cout));
                })
                .toList();
    }
}
