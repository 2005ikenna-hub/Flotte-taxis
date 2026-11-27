package ci.inptic.flottetaxis.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "courses")
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String depart;

    @NotBlank
    private String arrivee;

    @Positive
    private Integer kilometres;

    @Column(precision = 12, scale = 2)
    private BigDecimal prixBase;

    @Column(precision = 12, scale = 2)
    private BigDecimal prixKilometre;

    @Column(precision = 12, scale = 2)
    private BigDecimal tarif;

    @Column(nullable = false, columnDefinition = "integer default 0")
    private int passagersTransportes;

    @Column(nullable = false, columnDefinition = "integer default 0")
    private int passagersSortis;

    @Column(name = "passagers_a_lord", nullable = false, columnDefinition = "integer default 0")
    private int passagersALord;

    @NotNull
    private LocalDateTime dateCourse;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "chauffeur_id")
    private Chauffeur chauffeur;

    @NotNull
    @ManyToOne(optional = false)
    @JoinColumn(name = "vehicule_id")
    private Vehicule vehicule;

    @ManyToOne
    @JoinColumn(name = "journal_conduite_id")
    private JournalConduite journalConduite;

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("dateHeure DESC")
    private List<EvenementPassager> evenementsPassagers = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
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
    public List<EvenementPassager> getEvenementsPassagers() { return evenementsPassagers; }
}
