package ci.inptic.flottetaxis.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "versements")
public class Versement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    private LocalDate dateVersement;

    @PositiveOrZero
    @Column(precision = 12, scale = 2)
    private BigDecimal montantAttendu;

    @PositiveOrZero
    @Column(precision = 12, scale = 2)
    private BigDecimal montantVerse;

    @ManyToOne(optional = false)
    @JoinColumn(name = "chauffeur_id")
    private Chauffeur chauffeur;

    public BigDecimal getSolde() {
        BigDecimal attendu = montantAttendu == null ? BigDecimal.ZERO : montantAttendu;
        BigDecimal verse = montantVerse == null ? BigDecimal.ZERO : montantVerse;
        return attendu.subtract(verse);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDate getDateVersement() { return dateVersement; }
    public void setDateVersement(LocalDate dateVersement) { this.dateVersement = dateVersement; }
    public BigDecimal getMontantAttendu() { return montantAttendu; }
    public void setMontantAttendu(BigDecimal montantAttendu) { this.montantAttendu = montantAttendu; }
    public BigDecimal getMontantVerse() { return montantVerse; }
    public void setMontantVerse(BigDecimal montantVerse) { this.montantVerse = montantVerse; }
    public Chauffeur getChauffeur() { return chauffeur; }
    public void setChauffeur(Chauffeur chauffeur) { this.chauffeur = chauffeur; }
}
