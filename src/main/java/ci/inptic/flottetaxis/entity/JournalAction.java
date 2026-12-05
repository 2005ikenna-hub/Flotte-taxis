package ci.inptic.flottetaxis.entity;

import java.time.LocalDateTime;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("journaux_actions")
public class JournalAction {
    @Id
    private String id;

    private String nomUtilisateur;

    private String action;

    private String cible;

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

    public String getId() { return id; }
    public String getNomUtilisateur() { return nomUtilisateur; }
    public String getAction() { return action; }
    public String getCible() { return cible; }
    public LocalDateTime getDateAction() { return dateAction; }
}
