package ci.inptic.flottetaxis.entity;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDate;

@Document("versements")
public class Versement {
    @Id
    private String id;

    @NotNull
    private LocalDate dateVersement;

    @PositiveOrZero
    private BigDecimal montantAttendu;

    @PositiveOrZero
    private BigDecimal montantVerse;

    @DBRef
    private Chauffeur chauffeur;

    public BigDecimal getSolde() {
        BigDecimal attendu = montantAttendu == null ? BigDecimal.ZERO : montantAttendu;
        BigDecimal verse = montantVerse == null ? BigDecimal.ZERO : montantVerse;
        return attendu.subtract(verse);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public LocalDate getDateVersement() { return dateVersement; }
    public void setDateVersement(LocalDate dateVersement) { this.dateVersement = dateVersement; }
    public BigDecimal getMontantAttendu() { return montantAttendu; }
    public void setMontantAttendu(BigDecimal montantAttendu) { this.montantAttendu = montantAttendu; }
    public BigDecimal getMontantVerse() { return montantVerse; }
    public void setMontantVerse(BigDecimal montantVerse) { this.montantVerse = montantVerse; }
    public Chauffeur getChauffeur() { return chauffeur; }
    public void setChauffeur(Chauffeur chauffeur) { this.chauffeur = chauffeur; }
}
