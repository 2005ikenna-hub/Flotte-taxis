package ci.inptic.flottetaxis.entity;

public enum DirectionPassager {
    ENTREE("Entrée"),
    SORTIE("Sortie");

    private final String libelle;

    DirectionPassager(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
