package ci.inptic.flottetaxis;

import ci.inptic.flottetaxis.entity.Chauffeur;
import ci.inptic.flottetaxis.entity.Course;
import ci.inptic.flottetaxis.entity.Document;
import ci.inptic.flottetaxis.entity.EvenementPassager;
import ci.inptic.flottetaxis.entity.JournalAction;
import ci.inptic.flottetaxis.entity.JournalConduite;
import ci.inptic.flottetaxis.entity.Maintenance;
import ci.inptic.flottetaxis.entity.Vehicule;
import ci.inptic.flottetaxis.entity.Versement;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = "spring.data.mongodb.auto-index-creation=false")
class MongoEntityMappingTest {
    @Test
    void contexteApplicationSeChargeSansConnexionMongoImmediatementRequise() {
    }

    @Test
    void lesEntitesUtilisentLesCollectionsMongoEtDesIdentifiantsString() throws Exception {
        verifierCollection(Chauffeur.class, "chauffeurs");
        verifierCollection(Course.class, "courses");
        verifierCollection(Document.class, "documents");
        verifierCollection(EvenementPassager.class, "evenements_passagers");
        verifierCollection(JournalAction.class, "journaux_actions");
        verifierCollection(JournalConduite.class, "journaux_conduite");
        verifierCollection(Maintenance.class, "maintenances");
        verifierCollection(Vehicule.class, "vehicules");
        verifierCollection(Versement.class, "versements");
    }

    private void verifierCollection(Class<?> type, String nomCollection) throws Exception {
        var document = type.getAnnotation(org.springframework.data.mongodb.core.mapping.Document.class);
        assertNotNull(document);
        assertEquals(nomCollection, document.value());
        assertEquals(String.class, type.getDeclaredField("id").getType());
    }
}
