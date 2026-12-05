package ci.inptic.flottetaxis.entity;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document("journaux_conduite")
public class JournalConduite {
    @Id
    private String id;

    @NotNull
    private LocalDateTime dateDebut;

    private LocalDateTime dateFin;

    @PositiveOrZero
    private int kilometrageDepart;

    @PositiveOrZero
    private Integer kilometrageFin;

    @Min(0)
    @Max(100)
    private int carburantDepart;

    @Min(0)
    @Max(100)
    private Integer carburantFin;

    @DBRef
    private Chauffeur chauffeur;

    @DBRef
    private Vehicule vehicule;

    private Long kilometresParcourus = 0L;

    private Long kilometresCourses = 0L;

    private Long passagersTransportes = 0L;

    private Long nombreCourses = 0L;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public LocalDateTime getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDateTime dateDebut) { this.dateDebut = dateDebut; }
    public LocalDateTime getDateFin() { return dateFin; }
    public void setDateFin(LocalDateTime dateFin) { this.dateFin = dateFin; }
    public int getKilometrageDepart() { return kilometrageDepart; }
    public void setKilometrageDepart(int kilometrageDepart) { this.kilometrageDepart = kilometrageDepart; }
    public Integer getKilometrageFin() { return kilometrageFin; }
    public void setKilometrageFin(Integer kilometrageFin) { this.kilometrageFin = kilometrageFin; }
    public int getCarburantDepart() { return carburantDepart; }
    public void setCarburantDepart(int carburantDepart) { this.carburantDepart = carburantDepart; }
    public Integer getCarburantFin() { return carburantFin; }
    public void setCarburantFin(Integer carburantFin) { this.carburantFin = carburantFin; }
    public Chauffeur getChauffeur() { return chauffeur; }
    public void setChauffeur(Chauffeur chauffeur) { this.chauffeur = chauffeur; }
    public Vehicule getVehicule() { return vehicule; }
    public void setVehicule(Vehicule vehicule) { this.vehicule = vehicule; }
    public Long getKilometresParcourus() { return kilometresParcourus; }
    public void setKilometresParcourus(Long kilometresParcourus) { this.kilometresParcourus = kilometresParcourus; }
    public Long getKilometresCourses() { return kilometresCourses; }
    public void setKilometresCourses(Long kilometresCourses) { this.kilometresCourses = kilometresCourses; }
    public Long getPassagersTransportes() { return passagersTransportes; }
    public void setPassagersTransportes(Long passagersTransportes) { this.passagersTransportes = passagersTransportes; }
    public Long getNombreCourses() { return nombreCourses; }
    public void setNombreCourses(Long nombreCourses) { this.nombreCourses = nombreCourses; }
    public boolean isEnCours() { return dateFin == null; }
}
