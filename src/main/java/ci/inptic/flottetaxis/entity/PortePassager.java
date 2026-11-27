package ci.inptic.flottetaxis.entity;

public enum PortePassager {
    AVANT_DROITE("Porte avant droite"),
    ARRIERE_DROITE("Porte arrière droite"),
    ARRIERE_GAUCHE("Porte arrière gauche");

    private final String libelle;

    PortePassager(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
