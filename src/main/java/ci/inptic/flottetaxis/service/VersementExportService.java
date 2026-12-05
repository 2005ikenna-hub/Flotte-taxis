package ci.inptic.flottetaxis.service;

import ci.inptic.flottetaxis.entity.Versement;
import ci.inptic.flottetaxis.repository.VersementRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;

@Service
public class VersementExportService {
    private final VersementRepository repository;

    public VersementExportService(VersementRepository repository) {
        this.repository = repository;
    }

    public byte[] exporter(int annee, int mois) {
        if (annee < 2000 || annee > 2100 || mois < 1 || mois > 12) {
            throw new IllegalArgumentException("Choisissez un mois et une année valides (2000 à 2100).");
        }

        YearMonth periode = YearMonth.of(annee, mois);
        List<Versement> versements = repository.findAll().stream()
                .filter(versement -> versement.getDateVersement() != null
                        && YearMonth.from(versement.getDateVersement()).equals(periode))
                .sorted(Comparator.comparing(Versement::getDateVersement))
                .toList();

        StringBuilder csv = new StringBuilder("\uFEFFDate;Chauffeur;Montant attendu (FCFA);Montant versé (FCFA);Solde (FCFA)\r\n");
        for (Versement versement : versements) {
            String chauffeur = versement.getChauffeur() == null
                    ? "" : versement.getChauffeur().getPrenom() + " " + versement.getChauffeur().getNom();
            csv.append(versement.getDateVersement()).append(';')
                    .append(celluleTexte(chauffeur)).append(';')
                    .append(montant(versement.getMontantAttendu())).append(';')
                    .append(montant(versement.getMontantVerse())).append(';')
                    .append(montant(versement.getSolde())).append("\r\n");
        }
        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String celluleTexte(String valeur) {
        String securisee = valeur;
        int premierCaractereSignificatif = 0;
        while (premierCaractereSignificatif < securisee.length()
                && Character.isWhitespace(securisee.charAt(premierCaractereSignificatif))) {
            premierCaractereSignificatif++;
        }
        if (premierCaractereSignificatif < securisee.length()
                && "=+-@".indexOf(securisee.charAt(premierCaractereSignificatif)) >= 0) {
            securisee = "'" + securisee;
        }
        return "\"" + securisee.replace("\"", "\"\"") + "\"";
    }

    private String montant(BigDecimal valeur) {
        return (valeur == null ? BigDecimal.ZERO : valeur).toPlainString();
    }
}
