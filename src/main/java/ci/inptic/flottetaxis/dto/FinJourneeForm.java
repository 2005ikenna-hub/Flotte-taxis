package ci.inptic.flottetaxis.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class FinJourneeForm {
    @NotNull
    @Min(0)
    private Integer kilometrageFin;

    @NotNull
    @Min(0)
    @Max(100)
    private Integer carburantFin;

    public Integer getKilometrageFin() { return kilometrageFin; }
    public void setKilometrageFin(Integer kilometrageFin) { this.kilometrageFin = kilometrageFin; }
    public Integer getCarburantFin() { return carburantFin; }
    public void setCarburantFin(Integer carburantFin) { this.carburantFin = carburantFin; }
}
