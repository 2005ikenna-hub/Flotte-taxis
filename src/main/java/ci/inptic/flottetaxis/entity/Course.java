package ci.inptic.flottetaxis.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Document("courses")
public class Course {
    @Id
    private String id;

    @NotBlank
    private String depart;

    @NotBlank
    private String arrivee;

    @Positive
    private Integer kilometres;

    private BigDecimal prixBase;

    private BigDecimal prixKilometre;

    private BigDecimal tarif;

    private int passagersTransportes;

    private int passagersSortis;

    private int passagersALord;

    @NotNull
    private LocalDateTime dateCourse;

    @NotNull
    @DBRef
    private Chauffeur chauffeur;

    @NotNull
    @DBRef
    private Vehicule vehicule;

    @DBRef
    private JournalConduite journalConduite;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getDepart() { return depart; }
    public void setDepart(String depart) { this.depart = depart; }
    public String getArrivee() { return arrivee; }
    public void setArrivee(String arrivee) { this.arrivee = arrivee; }
    public Integer getKilometres() { return kilometres; }
    public void setKilometres(Integer kilometres) { this.kilometres = kilometres; }
    public BigDecimal getPrixBase() { return prixBase; }
    public void setPrixBase(BigDecimal prixBase) { this.prixBase = prixBase; }
    public BigDecimal getPrixKilometre() { return prixKilometre; }
    public void setPrixKilometre(BigDecimal prixKilometre) { this.prixKilometre = prixKilometre; }
    public BigDecimal getTarif() { return tarif; }
    public void setTarif(BigDecimal tarif) { this.tarif = tarif; }
    public int getPassagersTransportes() { return passagersTransportes; }
    public void setPassagersTransportes(int passagersTransportes) { this.passagersTransportes = passagersTransportes; }
    public int getPassagersSortis() { return passagersSortis; }
    public void setPassagersSortis(int passagersSortis) { this.passagersSortis = passagersSortis; }
    public int getPassagersALord() { return passagersALord; }
    public void setPassagersALord(int passagersALord) { this.passagersALord = passagersALord; }
    public LocalDateTime getDateCourse() { return dateCourse; }
    public void setDateCourse(LocalDateTime dateCourse) { this.dateCourse = dateCourse; }
    public Chauffeur getChauffeur() { return chauffeur; }
    public void setChauffeur(Chauffeur chauffeur) { this.chauffeur = chauffeur; }
    public Vehicule getVehicule() { return vehicule; }
    public void setVehicule(Vehicule vehicule) { this.vehicule = vehicule; }
    public JournalConduite getJournalConduite() { return journalConduite; }
    public void setJournalConduite(JournalConduite journalConduite) { this.journalConduite = journalConduite; }
}
