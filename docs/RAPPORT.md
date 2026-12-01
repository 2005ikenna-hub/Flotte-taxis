# Rapport du projet - Gestion d'une flotte de taxis

## 1. Introduction

Ce projet réalise une application Spring Boot pour suivre les chauffeurs, les véhicules, les courses,
les versements journaliers, les maintenances et les documents administratifs d'une flotte de taxis.
Il correspond au thème n°15 du module Framework Java.

## 2. Analyse des besoins

### Acteurs
- Gestionnaire : pilotage global de la flotte.
- Chauffeur : déclaration des courses et suivi des journées de conduite.
- Mécanicien : planification et clôture des maintenances.

### Fonctionnalités obligatoires
- Gestion des chauffeurs et des véhicules.
- Affectation des véhicules aux journées de conduite.
- Enregistrement des départs, arrivées, kilomètres et tarifs.
- Versements journaliers et calcul des arriérés.
- Maintenances avec planification et historique.
- Documents d'assurance et de visite technique avec échéances.
- Statistiques par chauffeur, véhicule et journée.

### Règles de gestion
- Un véhicule en maintenance ou hors service ne peut pas effectuer une course.
- Le tarif est égal au prix de base augmenté des kilomètres multipliés par le prix kilométrique.
- Un document est considéré comme bientôt expiré lorsqu'il expire dans moins de 30 jours.
- Une sortie de passager est refusée lorsqu'aucun passager n'est à bord.

## 3. Conception

L'application utilise une architecture en couches : contrôleurs, services, repositories JPA et entités.

```mermaid
erDiagram
    CHAUFFEUR ||--o{ COURSE : realise
    CHAUFFEUR ||--o{ VERSEMENT : effectue
    CHAUFFEUR ||--o{ JOURNAL_CONDUITE : conduit
    VEHICULE ||--o{ COURSE : utilise
    VEHICULE ||--o{ MAINTENANCE : recoit
    VEHICULE ||--o{ DOCUMENT : possede
    VEHICULE ||--o{ JOURNAL_CONDUITE : suit
    JOURNAL_CONDUITE ||--o{ COURSE : contient
    COURSE ||--o{ EVENEMENT_PASSAGER : trace
```

```mermaid
flowchart LR
    Navigateur --> Controleurs
    Controleurs --> Services
    Services --> Repositories
    Repositories --> JPA
    JPA --> BaseDeDonnees
```

## 4. Réalisation

- Spring Boot 3.5.7 et Java 25.
- Spring MVC, Thymeleaf, Spring Security, Spring Data JPA et Bean Validation.
- Maven pour la compilation et les tests.
- H2 pour le développement et MySQL 8 pour la production.
- BCrypt pour le stockage des mots de passe.
- Thymeleaf pour l'interface HTML/CSS/Bootstrap.

Les modules principaux sont séparés en packages `controller`, `service`, `repository`, `entity`,
`dto`, `config` et `exception`.

## 5. Tests

La suite Maven couvre les règles tarifaires, les versements, les documents, les maintenances,
les journées de conduite, le compteur de passagers, le stockage des photos et les notifications.
La validation finale doit être exécutée avec :

```powershell
.\mvnw.cmd test
```

## 6. Difficultés rencontrées

- Synchronisation du véhicule entre la maintenance, les journées de conduite et les courses.
- Contrôle des droits selon le chauffeur connecté.
- Gestion des configurations H2/MySQL et des secrets externes.
- Validation des fichiers photos et des paramètres SMTP.

Les règles sont centralisées dans les services et les configurations sensibles sont externalisées
dans des variables d'environnement.

## 7. Conclusion

L'application couvre le cahier des charges fonctionnel du thème 15 et dispose d'une architecture
en couches, d'une sécurité par rôles, d'une gestion centralisée des erreurs et d'une documentation.

## 8. Annexes

- `database.sql` : création de la base MySQL.
- `README.md` : installation, comptes de test et configuration.
- `docs/postman-collection.json` : scénarios principaux.
- `docs/architecture.md` : diagrammes techniques.
