package ci.inptic.flottetaxis.service;

import ci.inptic.flottetaxis.entity.JournalAction;
import ci.inptic.flottetaxis.repository.JournalActionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class JournalActionService {
    private final JournalActionRepository repository;

    public JournalActionService(JournalActionRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void enregistrer(String nomUtilisateur, String action, String cible) {
        repository.save(new JournalAction(nomUtilisateur, action, cible));
    }

    @Transactional(readOnly = true)
    public List<JournalAction> historique() {
        return repository.findAllByOrderByDateActionDesc();
    }
}
