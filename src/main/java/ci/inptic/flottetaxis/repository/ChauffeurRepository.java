package ci.inptic.flottetaxis.repository;

import ci.inptic.flottetaxis.entity.Chauffeur;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Comparator;

public interface ChauffeurRepository extends MongoRepository<Chauffeur, String> {
    java.util.Optional<Chauffeur> findByNomUtilisateur(String nomUtilisateur);

    default Page<Chauffeur> findByNomContainingIgnoreCaseOrPrenomContainingIgnoreCase(
            String nom, String prenom, Pageable pageable) {
        var chauffeurs = findAll().stream()
                .filter(chauffeur -> contient(chauffeur.getNom(), nom)
                        || contient(chauffeur.getPrenom(), prenom))
                .sorted(Comparator.comparing(Chauffeur::getNom, String.CASE_INSENSITIVE_ORDER))
                .toList();
        int debut = (int) Math.min(pageable.getOffset(), chauffeurs.size());
        int fin = Math.min(debut + pageable.getPageSize(), chauffeurs.size());
        return new PageImpl<>(chauffeurs.subList(debut, fin), pageable, chauffeurs.size());
    }

    private static boolean contient(String texte, String recherche) {
        return texte != null && recherche != null
                && texte.toLowerCase(java.util.Locale.ROOT).contains(recherche.toLowerCase(java.util.Locale.ROOT));
    }
}
