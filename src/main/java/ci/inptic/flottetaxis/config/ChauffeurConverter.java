package ci.inptic.flottetaxis.config;

import ci.inptic.flottetaxis.entity.Chauffeur;
import ci.inptic.flottetaxis.exception.ResourceNotFoundException;
import ci.inptic.flottetaxis.repository.ChauffeurRepository;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class ChauffeurConverter implements Converter<String, Chauffeur> {
    private final ChauffeurRepository repository;

    public ChauffeurConverter(ChauffeurRepository repository) {
        this.repository = repository;
    }

    @Override
    public Chauffeur convert(String source) {
        if (source == null || source.isBlank()) {
            return null;
        }
        return repository.findById(source)
                .orElseThrow(() -> new ResourceNotFoundException("Chauffeur introuvable."));
    }
}
