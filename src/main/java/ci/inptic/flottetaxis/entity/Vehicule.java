package ci.inptic.flottetaxis.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;

@Document("vehicules")
public class Vehicule {
    @Id
    private String id;

    @NotBlank
    @Indexed(unique = true)
    private String immatriculation;

    @NotBlank
    private String marque;

    @NotBlank
    private String modele;

    private Integer annee;

    @PositiveOrZero
    private Integer kilometrage;

    private StatutVehicule statut = StatutVehicule.DISPONIBLE;

    private BigDecimal valeurAchat;

    private String photoFilename;

    @DBRef
    private Chauffeur chauffeurAffecte;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getImmatriculation() { return immatriculation; }
    public void setImmatriculation(String immatriculation) { this.immatriculation = immatriculation; }
    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }
    public String getModele() { return modele; }
    public void setModele(String modele) { this.modele = modele; }
    public Integer getAnnee() { return annee; }
    public void setAnnee(Integer annee) { this.annee = annee; }
    public Integer getKilometrage() { return kilometrage; }
    public void setKilometrage(Integer kilometrage) { this.kilometrage = kilometrage; }
    public StatutVehicule getStatut() { return statut; }
    public void setStatut(StatutVehicule statut) { this.statut = statut; }
    public BigDecimal getValeurAchat() { return valeurAchat; }
    public void setValeurAchat(BigDecimal valeurAchat) { this.valeurAchat = valeurAchat; }
    public String getPhotoFilename() { return photoFilename; }
    public void setPhotoFilename(String photoFilename) { this.photoFilename = photoFilename; }
    public Chauffeur getChauffeurAffecte() { return chauffeurAffecte; }
    public void setChauffeurAffecte(Chauffeur chauffeurAffecte) { this.chauffeurAffecte = chauffeurAffecte; }
}
