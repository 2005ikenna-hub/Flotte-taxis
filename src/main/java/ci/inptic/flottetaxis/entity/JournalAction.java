package ci.inptic.flottetaxis.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "journaux_actions")
public class JournalAction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nomUtilisateur;

    @Column(nullable = false)
    private String action;

    @Column(nullable = false)
    private String cible;

    @Column(nullable = false)
    private LocalDateTime dateAction;

    public JournalAction() {
        this.dateAction = LocalDateTime.now();
    }

    public JournalAction(String nomUtilisateur, String action, String cible) {
        this.nomUtilisateur = nomUtilisateur;
        this.action = action;
        this.cible = cible;
        this.dateAction = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getNomUtilisateur() { return nomUtilisateur; }
    public String getAction() { return action; }
    public String getCible() { return cible; }
    public LocalDateTime getDateAction() { return dateAction; }
}
