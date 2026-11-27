package ci.inptic.flottetaxis.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "evenements_passagers")
public class EvenementPassager {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PortePassager porte;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DirectionPassager direction;

    @Column(nullable = false)
    private LocalDateTime dateHeure = LocalDateTime.now();

    @Column(nullable = false)
    private String enregistrePar;

    @ManyToOne(optional = false)
    @JoinColumn(name = "course_id")
    private Course course;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public PortePassager getPorte() { return porte; }
    public void setPorte(PortePassager porte) { this.porte = porte; }
    public DirectionPassager getDirection() { return direction; }
    public void setDirection(DirectionPassager direction) { this.direction = direction; }
    public LocalDateTime getDateHeure() { return dateHeure; }
    public void setDateHeure(LocalDateTime dateHeure) { this.dateHeure = dateHeure; }
    public String getEnregistrePar() { return enregistrePar; }
    public void setEnregistrePar(String enregistrePar) { this.enregistrePar = enregistrePar; }
    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
}
