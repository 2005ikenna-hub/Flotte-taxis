package ci.inptic.flottetaxis.entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VersementTest {
    @Test
    void calculeSoldeAvecArriere() {
        Versement versement = new Versement();
        versement.setMontantAttendu(new BigDecimal("50000"));
        versement.setMontantVerse(new BigDecimal("30000"));
        assertEquals(new BigDecimal("20000"), versement.getSolde());
    }

    @Test
    void soldeEstZeroSiToutEstVerse() {
        Versement versement = new Versement();
        versement.setMontantAttendu(new BigDecimal("50000"));
        versement.setMontantVerse(new BigDecimal("50000"));
        assertEquals(BigDecimal.ZERO, versement.getSolde());
    }
}
