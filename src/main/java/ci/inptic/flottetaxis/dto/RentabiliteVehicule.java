package ci.inptic.flottetaxis.dto;

import java.math.BigDecimal;

public record RentabiliteVehicule(
        String immatriculation,
        BigDecimal recettes,
        BigDecimal coutsMaintenance,
        BigDecimal soldeApresMaintenance
) {
}
