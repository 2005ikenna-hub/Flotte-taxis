package ci.inptic.flottetaxis.entity;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.LocalDate;

@Document("maintenances")
public class Maintenance {
    @Id
    private String id;

    @NotNull
    private LocalDate datePlanifiee;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    @NotBlank
    private String description;
    private String mecanicien;
    @PositiveOrZero
    private Integer kilometrage;

    @PositiveOrZero
    private BigDecimal cout;

    @NotNull
    @DBRef
    private Vehicule vehicule;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public LocalDate getDatePlanifiee() { return datePlanifiee; }
    public void setDatePlanifiee(LocalDate datePlanifiee) { this.datePlanifiee = datePlanifiee; }
    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }
    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getMecanicien() { return mecanicien; }
    public void setMecanicien(String mecanicien) { this.mecanicien = mecanicien; }
    public Integer getKilometrage() { return kilometrage; }
    public void setKilometrage(Integer kilometrage) { this.kilometrage = kilometrage; }
    public BigDecimal getCout() { return cout; }
    public void setCout(BigDecimal cout) { this.cout = cout; }
    public Vehicule getVehicule() { return vehicule; }
    public void setVehicule(Vehicule vehicule) { this.vehicule = vehicule; }
}
