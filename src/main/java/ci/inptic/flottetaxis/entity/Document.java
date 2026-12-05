package ci.inptic.flottetaxis.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;

import java.time.LocalDate;

@org.springframework.data.mongodb.core.mapping.Document("documents")
public class Document {
    @Id
    private String id;

    @NotBlank
    private String typeDocument;

    @NotBlank
    private String reference;

    @NotNull
    private LocalDate dateEmission;

    @NotNull
    private LocalDate dateExpiration;

    @DBRef
    private Vehicule vehicule;

    public boolean expireDansMoinsDe30Jours() {
        return dateExpiration != null
                && !dateExpiration.isBefore(LocalDate.now())
                && dateExpiration.isBefore(LocalDate.now().plusDays(30));
    }

    public boolean estExpire() {
        return dateExpiration != null && dateExpiration.isBefore(LocalDate.now());
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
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
