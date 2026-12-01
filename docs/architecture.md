# Architecture - Flotte de taxis

## Diagramme de classes simplifié

```mermaid
classDiagram
    class Chauffeur
    class Vehicule
    class Course
    class Versement
    class Maintenance
    class Document
    class JournalConduite
    class EvenementPassager

    Chauffeur "1" --> "*" Course
    Chauffeur "1" --> "*" Versement
    Chauffeur "1" --> "*" JournalConduite
    Vehicule "1" --> "*" Course
    Vehicule "1" --> "*" Maintenance
    Vehicule "1" --> "*" Document
    Vehicule "1" --> "*" JournalConduite
    JournalConduite "1" --> "*" Course
    Course "1" --> "*" EvenementPassager
```

## Cas d'utilisation

```mermaid
flowchart TD
    G[Gestionnaire]
    C[Chauffeur]
    M[Mécanicien]

    G --> GF[Gérer chauffeurs et véhicules]
    G --> GC[Gérer courses et versements]
    G --> GM[Gérer maintenances et documents]
    C --> CC[Déclarer une course]
    C --> CJ[Clôturer sa journée]
    M --> MM[Planifier ou clôturer une maintenance]
```
