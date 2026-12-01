package ci.inptic.flottetaxis.service;

import ci.inptic.flottetaxis.entity.Maintenance;
import ci.inptic.flottetaxis.entity.StatutVehicule;
import ci.inptic.flottetaxis.repository.MaintenanceRepository;
import ci.inptic.flottetaxis.repository.VehiculeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MaintenanceService {
    private final MaintenanceRepository maintenanceRepository;
    private final VehiculeRepository vehiculeRepository;

    public MaintenanceService(MaintenanceRepository maintenanceRepository,
                              VehiculeRepository vehiculeRepository) {
        this.maintenanceRepository = maintenanceRepository;
        this.vehiculeRepository = vehiculeRepository;
    }

    @Transactional
    public Maintenance planifier(Maintenance maintenance) {
        maintenanceRepository.save(maintenance);
        if (maintenance.getVehicule() != null
                && maintenance.getDateDebut() != null
                && maintenance.getDateFin() == null) {
            maintenance.getVehicule().setStatut(StatutVehicule.EN_MAINTENANCE);
            maintenance.getVehicule().setChauffeurAffecte(null);
            vehiculeRepository.save(maintenance.getVehicule());
        }
        return maintenance;
    }

    @Transactional
    public void terminer(Maintenance maintenance) {
        maintenanceRepository.save(maintenance);
        if (maintenance.getVehicule() != null) {
            maintenance.getVehicule().setStatut(StatutVehicule.DISPONIBLE);
            vehiculeRepository.save(maintenance.getVehicule());
        }
    }
}
