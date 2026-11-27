package ci.inptic.flottetaxis.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Max;

public class DemarrageForm {
    @NotNull
    private Long chauffeurId;

    @NotNull
    private Long vehiculeId;

    @Min(0)
    private int kilometrageDepart;

    @Min(0)
    @Max(100)
    private int carburantDepart;

    public Long getChauffeurId() { return chauffeurId; }
    public void setChauffeurId(Long chauffeurId) { this.chauffeurId = chauffeurId; }
    public Long getVehiculeId() { return vehiculeId; }
    public void setVehiculeId(Long vehiculeId) { this.vehiculeId = vehiculeId; }
    public int getKilometrageDepart() { return kilometrageDepart; }
    public void setKilometrageDepart(int kilometrageDepart) { this.kilometrageDepart = kilometrageDepart; }
    public int getCarburantDepart() { return carburantDepart; }
    public void setCarburantDepart(int carburantDepart) { this.carburantDepart = carburantDepart; }
}
