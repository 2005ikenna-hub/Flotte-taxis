package ci.inptic.flottetaxis.repository;

import ci.inptic.flottetaxis.entity.Vehicule;
import ci.inptic.flottetaxis.entity.StatutVehicule;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Comparator;
import java.util.Optional;

public interface VehiculeRepository extends MongoRepository<Vehicule, String> {
    default java.util.List<Vehicule> findByStatutOrderByImmatriculationAsc(StatutVehicule statut) {
        return findAll().stream()
                .filter(vehicule -> vehicule.getStatut() == statut)
                .sorted(Comparator.comparing(Vehicule::getImmatriculation,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
    }

    default Optional<Vehicule> findByImmatriculationIgnoreCase(String immatriculation) {
        return findAll().stream().filter(vehicule -> vehicule.getImmatriculation() != null
                && vehicule.getImmatriculation().equalsIgnoreCase(immatriculation)).findFirst();
    }

    default Page<Vehicule> findByImmatriculationContainingIgnoreCaseOrMarqueContainingIgnoreCase(
            String immatriculation, String marque, Pageable pageable) {
        var vehicules = findAll().stream()
                .filter(vehicule -> contient(vehicule.getImmatriculation(), immatriculation)
                        || contient(vehicule.getMarque(), marque))
                .sorted(Comparator.comparing(Vehicule::getImmatriculation,
                        Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER)))
                .toList();
        int debut = (int) Math.min(pageable.getOffset(), vehicules.size());
        int fin = Math.min(debut + pageable.getPageSize(), vehicules.size());
        return new PageImpl<>(vehicules.subList(debut, fin), pageable, vehicules.size());
    }

    private static boolean contient(String texte, String recherche) {
        return texte != null && recherche != null
                && texte.toLowerCase(java.util.Locale.ROOT).contains(recherche.toLowerCase(java.util.Locale.ROOT));
    }
}
