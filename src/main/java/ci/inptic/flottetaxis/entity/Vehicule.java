package ci.inptic.flottetaxis.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "vehicules")
public class Vehicule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(unique = true, nullable = false)
    private String immatriculation;

    @NotBlank
    @Column(nullable = false)
    private String marque;

    @NotBlank
    @Column(nullable = false)
    private String modele;

    private Integer annee;

    @PositiveOrZero
    private Integer kilometrage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutVehicule statut = StatutVehicule.DISPONIBLE;

    @Column(precision = 12, scale = 2)
    private BigDecimal valeurAchat;

    private String photoFilename;

    @ManyToOne
    @JoinColumn(name = "chauffeur_affecte_id")
    private Chauffeur chauffeurAffecte;

    @OneToMany(mappedBy = "vehicule")
    private List<Course> courses = new ArrayList<>();

    @OneToMany(mappedBy = "vehicule")
    private List<Maintenance> maintenances = new ArrayList<>();

    @OneToMany(mappedBy = "vehicule")
    private List<Document> documents = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public List<Course> getCourses() { return courses; }
    public List<Maintenance> getMaintenances() { return maintenances; }
    public List<Document> getDocuments() { return documents; }
}
