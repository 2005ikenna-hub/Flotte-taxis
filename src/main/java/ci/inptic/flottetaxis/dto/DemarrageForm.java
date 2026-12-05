package ci.inptic.flottetaxis.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Max;

public class DemarrageForm {
    @NotNull
    private String chauffeurId;

    @NotNull
    private String vehiculeId;

    @Min(0)
    private int kilometrageDepart;

    @Min(0)
    @Max(100)
    private int carburantDepart;

    public String getChauffeurId() { return chauffeurId; }
    public void setChauffeurId(String chauffeurId) { this.chauffeurId = chauffeurId; }
    public String getVehiculeId() { return vehiculeId; }
    public void setVehiculeId(String vehiculeId) { this.vehiculeId = vehiculeId; }
    public int getKilometrageDepart() { return kilometrageDepart; }
    public void setKilometrageDepart(int kilometrageDepart) { this.kilometrageDepart = kilometrageDepart; }
    public int getCarburantDepart() { return carburantDepart; }
    public void setCarburantDepart(int carburantDepart) { this.carburantDepart = carburantDepart; }
}
