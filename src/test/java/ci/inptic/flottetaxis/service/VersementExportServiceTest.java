package ci.inptic.flottetaxis.service;

import ci.inptic.flottetaxis.entity.Chauffeur;
import ci.inptic.flottetaxis.entity.Versement;
import ci.inptic.flottetaxis.repository.VersementRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class VersementExportServiceTest {
    private final VersementRepository repository = mock(VersementRepository.class);
    private final VersementExportService service = new VersementExportService(repository);

    @Test
    void exporteSeulementLeMoisDemandeEtEchappeLesFormulesCsv() {
        Chauffeur chauffeur = new Chauffeur();
        chauffeur.setPrenom("  =2+2");
        chauffeur.setNom("Test;Utilisateur");
        Versement janvier = versement(LocalDate.of(2026, 1, 15), chauffeur);
        Versement fevrier = versement(LocalDate.of(2026, 2, 1), chauffeur);
        when(repository.findAll()).thenReturn(List.of(fevrier, janvier));

        String csv = new String(service.exporter(2026, 1), StandardCharsets.UTF_8);

        assertTrue(csv.startsWith("\uFEFFDate;Chauffeur;"));
        assertTrue(csv.contains("2026-01-15;\"'  =2+2 Test;Utilisateur\";10000;7500;2500"));
        assertFalse(csv.contains("2026-02-01"));
    }

    @Test
    void refuseLesPeriodesInvalidesAvantLaLectureDuDepot() {
        assertThrows(IllegalArgumentException.class, () -> service.exporter(1999, 1));
        assertThrows(IllegalArgumentException.class, () -> service.exporter(2026, 13));
        verify(repository, org.mockito.Mockito.never()).findAll();
    }

    private Versement versement(LocalDate date, Chauffeur chauffeur) {
        Versement versement = new Versement();
        versement.setDateVersement(date);
        versement.setChauffeur(chauffeur);
        versement.setMontantAttendu(new BigDecimal("10000"));
        versement.setMontantVerse(new BigDecimal("7500"));
        return versement;
    }
}
