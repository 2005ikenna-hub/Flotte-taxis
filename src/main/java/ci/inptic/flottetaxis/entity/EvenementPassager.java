package ci.inptic.flottetaxis.entity;

import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("evenements_passagers")
public class EvenementPassager {
    @Id
    private String id;

    private PortePassager porte;

    private DirectionPassager direction;

    private LocalDateTime dateHeure = LocalDateTime.now();

    private String enregistrePar;

    @DBRef
    private Course course;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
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
