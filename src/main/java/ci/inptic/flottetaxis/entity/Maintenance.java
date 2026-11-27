package ci.inptic.flottetaxis.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "maintenances")
public class Maintenance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate datePlanifiee;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private String description;
    private String mecanicien;
    private Integer kilometrage;

    @PositiveOrZero
    @Column(precision = 12, scale = 2)
    private BigDecimal cout;

    @ManyToOne(optional = false)
    @JoinColumn(name = "vehicule_id")
    private Vehicule vehicule;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
