package ci.inptic.flottetaxis.service;

import ci.inptic.flottetaxis.entity.Versement;
import ci.inptic.flottetaxis.repository.VersementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VersementService {
    private final VersementRepository repository;

    public VersementService(VersementRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Versement enregistrer(Versement versement) {
        return repository.save(versement);
    }
}
