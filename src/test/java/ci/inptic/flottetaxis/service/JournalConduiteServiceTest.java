package ci.inptic.flottetaxis.service;

import ci.inptic.flottetaxis.entity.Chauffeur;
import ci.inptic.flottetaxis.entity.JournalConduite;
import ci.inptic.flottetaxis.entity.StatutVehicule;
import ci.inptic.flottetaxis.entity.Vehicule;
import ci.inptic.flottetaxis.repository.ChauffeurRepository;
import ci.inptic.flottetaxis.repository.CourseRepository;
import ci.inptic.flottetaxis.repository.JournalConduiteRepository;
import ci.inptic.flottetaxis.repository.VehiculeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JournalConduiteServiceTest {
    @Mock JournalConduiteRepository journalRepository;
    @Mock ChauffeurRepository chauffeurRepository;
    @Mock VehiculeRepository vehiculeRepository;
    @Mock CourseRepository courseRepository;
    @InjectMocks JournalConduiteService service;

    private Chauffeur chauffeur;
    private Vehicule vehicule;

    @BeforeEach
    void preparer() {
        chauffeur = new Chauffeur();
        chauffeur.setId("chauffeur-1");
        chauffeur.setActif(true);
        vehicule = new Vehicule();
        vehicule.setId("vehicule-2");
        vehicule.setKilometrage(1000);
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
    }

    private void preparerDemarrage() {
        when(chauffeurRepository.findById("chauffeur-1")).thenReturn(Optional.of(chauffeur));
        when(vehiculeRepository.findById("vehicule-2")).thenReturn(Optional.of(vehicule));
        when(journalRepository.existsByChauffeurIdAndDateFinIsNull("chauffeur-1")).thenReturn(false);
        when(journalRepository.existsByVehiculeIdAndDateFinIsNull("vehicule-2")).thenReturn(false);
    }

    private void preparerSauvegardeJournal() {
        when(journalRepository.save(any(JournalConduite.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void demarrageEnregistreLeCompteurEtRendLeVehiculeOccupe() {
        preparerDemarrage();
        preparerSauvegardeJournal();

        JournalConduite resultat = service.demarrer("chauffeur-1", "vehicule-2", 1050, 80);

        assertEquals(1050, resultat.getKilometrageDepart());
        assertEquals(80, resultat.getCarburantDepart());
        assertEquals(StatutVehicule.AFFECTE, vehicule.getStatut());
        verify(vehiculeRepository).save(vehicule);
    }

    @Test
    void refuseUnVehiculeEnMaintenance() {
        when(chauffeurRepository.findById("chauffeur-1")).thenReturn(Optional.of(chauffeur));
        when(vehiculeRepository.findById("vehicule-2")).thenReturn(Optional.of(vehicule));
        vehicule.setStatut(StatutVehicule.EN_MAINTENANCE);

        assertThrows(IllegalArgumentException.class,
                () -> service.demarrer("chauffeur-1", "vehicule-2", 1050, 80));

        verify(journalRepository, never()).save(any(JournalConduite.class));
    }

    @Test
    void refuseUnCompteurDeDepartInferieurAuDernierReleve() {
        preparerDemarrage();

        assertThrows(IllegalArgumentException.class,
                () -> service.demarrer("chauffeur-1", "vehicule-2", 999, 80));
    }

    @Test
    void clotureLaJourneeEtMetAJourKilometrageEtTotaux() {
        JournalConduite journal = new JournalConduite();
        journal.setId("journal-3");
        journal.setChauffeur(chauffeur);
        journal.setVehicule(vehicule);
        journal.setKilometrageDepart(1000);
        journal.setCarburantDepart(80);
        when(journalRepository.findWithDetailsById("journal-3")).thenReturn(Optional.of(journal));
        preparerSauvegardeJournal();
        when(courseRepository.totalKilometresDuJournal("journal-3")).thenReturn(125L);
        when(courseRepository.totalPassagersDuJournal("journal-3")).thenReturn(8L);
        when(courseRepository.nombreCoursesDuJournal("journal-3")).thenReturn(4L);

        JournalConduite resultat = service.terminer("journal-3", 1180, 35);

        assertEquals(180L, resultat.getKilometresParcourus());
        assertEquals(125L, resultat.getKilometresCourses());
        assertEquals(8L, resultat.getPassagersTransportes());
        assertEquals(4L, resultat.getNombreCourses());
        assertEquals(1180, vehicule.getKilometrage());
        assertEquals(StatutVehicule.DISPONIBLE, vehicule.getStatut());
    }

    @Test
    void refuseUnKilometrageFinalInferieurAuDepart() {
        JournalConduite journal = new JournalConduite();
        journal.setKilometrageDepart(1000);
        when(journalRepository.findWithDetailsById("journal-3")).thenReturn(Optional.of(journal));

        assertThrows(IllegalArgumentException.class, () -> service.terminer("journal-3", 999, 50));
        verify(courseRepository, never()).totalPassagersDuJournal(any());
    }
}
