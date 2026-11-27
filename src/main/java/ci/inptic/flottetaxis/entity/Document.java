package ci.inptic.flottetaxis.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

@Entity
@Table(name = "documents")
public class Document {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String typeDocument;

    @NotBlank
    private String reference;

    @NotNull
    private LocalDate dateEmission;

    @NotNull
    private LocalDate dateExpiration;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vehicule_id")
    private Vehicule vehicule;

    public boolean expireDansMoinsDe30Jours() {
        return dateExpiration != null
                && !dateExpiration.isBefore(LocalDate.now())
                && dateExpiration.isBefore(LocalDate.now().plusDays(30));
    }

    public boolean estExpire() {
        return dateExpiration != null && dateExpiration.isBefore(LocalDate.now());
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTypeDocument() { return typeDocument; }
    public void setTypeDocument(String typeDocument) { this.typeDocument = typeDocument; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public LocalDate getDateEmission() { return dateEmission; }
    public void setDateEmission(LocalDate dateEmission) { this.dateEmission = dateEmission; }
    public LocalDate getDateExpiration() { return dateExpiration; }
    public void setDateExpiration(LocalDate dateExpiration) { this.dateExpiration = dateExpiration; }
    public Vehicule getVehicule() { return vehicule; }
    public void setVehicule(Vehicule vehicule) { this.vehicule = vehicule; }
}
