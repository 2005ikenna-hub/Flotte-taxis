package ci.inptic.flottetaxis.repository;

import ci.inptic.flottetaxis.entity.Vehicule;
import ci.inptic.flottetaxis.entity.StatutVehicule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {
    java.util.List<Vehicule> findByStatutOrderByImmatriculationAsc(StatutVehicule statut);
    Optional<Vehicule> findByImmatriculationIgnoreCase(String immatriculation);
    Page<Vehicule> findByImmatriculationContainingIgnoreCaseOrMarqueContainingIgnoreCase(
            String immatriculation, String marque, Pageable pageable);
}
