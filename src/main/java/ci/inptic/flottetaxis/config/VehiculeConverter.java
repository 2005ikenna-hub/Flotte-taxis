package ci.inptic.flottetaxis.config;

import ci.inptic.flottetaxis.entity.Vehicule;
import ci.inptic.flottetaxis.exception.ResourceNotFoundException;
import ci.inptic.flottetaxis.repository.VehiculeRepository;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class VehiculeConverter implements Converter<String, Vehicule> {
    private final VehiculeRepository repository;

    public VehiculeConverter(VehiculeRepository repository) {
        this.repository = repository;
    }

    @Override
    public Vehicule convert(String source) {
        if (source == null || source.isBlank()) {
            return null;
        }
        long id = Long.parseLong(source);
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable."));
    }
}
