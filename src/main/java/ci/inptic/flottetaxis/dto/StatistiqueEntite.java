package ci.inptic.flottetaxis.dto;

import java.math.BigDecimal;

public record StatistiqueEntite(
        String libelle,
        long nombreCourses,
        long kilometres,
        BigDecimal recette
) {
}
