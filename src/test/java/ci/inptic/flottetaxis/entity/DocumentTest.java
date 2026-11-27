package ci.inptic.flottetaxis.entity;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DocumentTest {
    @Test
    void alertePourDocumentExpirantDans30Jours() {
        Document document = new Document();
        document.setDateExpiration(LocalDate.now().plusDays(20));
        assertTrue(document.expireDansMoinsDe30Jours());
    }

    @Test
    void aucuneAlertePourDocumentValidePlusDe30Jours() {
        Document document = new Document();
        document.setDateExpiration(LocalDate.now().plusDays(31));
        assertFalse(document.expireDansMoinsDe30Jours());
    }

    @Test
    void detecteDocumentExpire() {
        Document document = new Document();
        document.setDateExpiration(LocalDate.now().minusDays(1));
        assertTrue(document.estExpire());
    }
}
