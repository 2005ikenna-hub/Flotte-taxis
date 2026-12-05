# Rapport de projet

## Gestion d'une flotte de taxis

**Thème n° 15 — Framework Java / Spring Boot**
**Réalisation individuelle**

| Information | Valeur |
|---|---|
| Étudiant(e) | À compléter |
| Établissement | INPTIC |
| Formation | Licence 2 Génie Informatique |
| Enseignant(e) | À compléter |
| Année académique | À compléter |

> Projet réalisé avec Spring Boot et MongoDB. L'utilisation de MongoDB à la place de MySQL a été acceptée par l'enseignant.

## Sommaire

1. Introduction
2. Analyse des besoins
3. Conception
4. Réalisation
5. Tests
6. Difficultés rencontrées et solutions apportées
7. Conclusion et perspectives
8. Annexes

## 1. Introduction

### 1.1 Contexte

Le thème n° 15 porte sur la gestion d'une flotte de taxis. Un propriétaire doit suivre plusieurs véhicules et leurs chauffeurs, contrôler les courses et les versements, organiser l'entretien et surveiller les documents réglementaires. Lorsque ces informations sont conservées dans des registres séparés, il devient difficile de connaître rapidement la disponibilité d'un véhicule, l'activité d'un chauffeur ou les échéances à venir.

Le projet consiste à réaliser une application web de gestion accessible selon le profil de l'utilisateur. Elle est développée avec Spring Boot et stocke ses données dans MongoDB. MongoDB a été retenu après accord de l'enseignant ; les scripts SQL historiques du dépôt ne sont donc pas utilisés par l'application actuelle.

### 1.2 Problématique

Comment centraliser les informations d'une flotte et appliquer des règles cohérentes afin de réduire les erreurs de saisie, d'empêcher l'utilisation de véhicules indisponibles et de faciliter le suivi quotidien du propriétaire ?

### 1.3 Objectifs

- Centraliser les données des chauffeurs, des véhicules, des courses, des journées, des versements, des maintenances et des documents.
- Protéger les écrans et opérations selon le rôle de l'utilisateur.
- Appliquer les règles métier au moment des enregistrements.
- Fournir un tableau de bord et des statistiques par chauffeur et par véhicule.
- Tracer les opérations importantes et fournir une interface en français.
- Proposer une démonstration web connectée à MongoDB Atlas.

## 2. Analyse des besoins

### 2.1 Acteurs et droits

| Acteur | Responsabilités principales |
|---|---|
| Gestionnaire / propriétaire | Gérer les chauffeurs, véhicules, courses, journées, versements, maintenances et documents ; consulter les statistiques et le journal des actions. |
| Chauffeur | Consulter ses journées, déclarer ses courses, enregistrer les mouvements simulés de passagers et clôturer sa journée. |
| Mécanicien | Planifier, modifier et clôturer les opérations de maintenance. |

Les pages nécessitent une authentification. Les contrôles de rôles sont réalisés avec Spring Security et les autorisations sont appliquées aux contrôleurs. Les comptes de démonstration sont décrits dans le `README.md`. Ils sont configurés en mémoire pour le prototype : ils ne constituent pas une gestion persistante des utilisateurs.

### 2.2 Besoins fonctionnels

| Référence | Besoin | Réponse de l'application |
|---|---|---|
| F1 | Gérer les chauffeurs et les véhicules | Créer, consulter, modifier et supprimer les fiches ; rechercher dans les listes ; ajouter une photo à une fiche. |
| F2 | Affecter un véhicule à un chauffeur | Associer un chauffeur au véhicule et enregistrer l'utilisation dans une journée de conduite. |
| F3 | Enregistrer les courses | Saisir chauffeur, véhicule, date, trajet, kilomètres et paramètres tarifaires ; calculer le tarif. |
| F4 | Suivre les versements | Enregistrer les versements et consulter les montants attendus, versés et les arriérés calculés à partir des données. |
| F5 | Gérer les maintenances | Planifier une intervention, suivre son état et conserver l'historique ; rendre le véhicule indisponible pendant l'intervention. |
| F6 | Suivre les documents | Associer un document à un véhicule et distinguer un document expiré d'un document arrivant à échéance. |
| F7 | Présenter les statistiques | Afficher des indicateurs de synthèse et des nombres de courses, kilomètres et recettes par chauffeur et par véhicule. |

Les fonctions complémentaires comprennent le suivi du départ et du retour des journées (kilométrage et carburant), un journal des actions, un compteur logiciel de passagers et une carte de flotte à positions fictives. Les courriels ont été retirés conformément à la demande du propriétaire du projet.

### 2.3 Règles de gestion

1. Un chauffeur inactif ne peut pas commencer une journée de conduite.
2. Un véhicule en maintenance ou hors service ne peut pas être utilisé pour une course ni pour un nouveau départ.
3. Un chauffeur ou un véhicule ne peut pas avoir plusieurs journées de conduite ouvertes simultanément.
4. Si un véhicule est affecté à un chauffeur, un autre chauffeur ne peut pas l'utiliser.
5. Le kilométrage de départ doit être au moins égal au dernier kilométrage connu ; le kilométrage de retour ne peut pas être inférieur à celui du départ.
6. Le niveau de carburant est compris entre 0 et 100 %.
7. Le tarif d'une course est calculé ainsi : **tarif = prix de base + kilomètres × prix au kilomètre**.
8. Un document est signalé comme bientôt expiré s'il expire dans les 30 prochains jours ; un document dont la date est passée est expiré.
9. Le compteur refuse une sortie si aucun passager n'est à bord. Les mises à jour du nombre de passagers utilisent une opération atomique MongoDB.
10. Les rôles limitent l'accès aux fonctions de gestion et aux données propres au chauffeur connecté.

### 2.4 Besoins non fonctionnels

L'interface est en français et utilise Thymeleaf et Bootstrap. Les données de formulaire sont contrôlées avec Bean Validation. Les mots de passe configurés pour les comptes de démonstration sont encodés avec BCrypt par Spring Security. L'URI MongoDB est externalisée avec la variable `MONGODB_URI` et ne doit pas être enregistrée dans Git. Les listes de chauffeurs et de véhicules proposent recherche, tri par défaut et navigation paginée.

## 3. Conception

### 3.1 Modèle conceptuel de données

Les entités principales et leurs liens sont représentés ci-dessous. Le schéma décrit les associations métier ; dans MongoDB, les données sont enregistrées sous forme de documents et certaines relations utilisent des références `DBRef`.

```mermaid
erDiagram
    CHAUFFEUR ||--o{ JOURNAL_CONDUITE : effectue
    VEHICULE ||--o{ JOURNAL_CONDUITE : est_utilise_dans
    CHAUFFEUR ||--o{ COURSE : realise
    VEHICULE ||--o{ COURSE : transporte
    JOURNAL_CONDUITE o|--o{ COURSE : regroupe
    CHAUFFEUR ||--o{ VERSEMENT : effectue
    VEHICULE ||--o{ MAINTENANCE : recoit
    VEHICULE ||--o{ DOCUMENT : possede
    COURSE ||--o{ EVENEMENT_PASSAGER : trace
```

Les entités principales sont `Chauffeur`, `Vehicule`, `Course`, `Versement`, `Maintenance` et `Document`. `JournalConduite` relie un chauffeur et un véhicule pour une période d'utilisation. `EvenementPassager` conserve la porte, le sens du mouvement, l'heure et l'utilisateur ayant enregistré l'événement. `JournalAction` conserve les actions importantes de l'application.

### 3.2 Modèle de stockage MongoDB

Les documents sont répartis dans des collections portant des noms au pluriel (par exemple `chauffeurs`, `vehicules`, `courses` et `documents`). Les identifiants sont des chaînes MongoDB. Les collections sont créées au fil des premiers enregistrements. L'environnement local utilise la base `flotte_taxis_dev` ; la configuration par défaut utilise `flotte_taxis` et peut être remplacée par une URI Atlas.

Le modèle logique est volontairement distinct d'un modèle relationnel SQL : aucun import automatique des anciennes données MySQL n'est réalisé. La base Atlas est vide au départ et doit être renseignée depuis l'application.

### 3.3 Cas d'utilisation

```mermaid
flowchart TD
    G[Gestionnaire]
    C[Chauffeur]
    M[Mecanicien]
    G --> A[Administrer chauffeurs et vehicules]
    G --> B[Suivre courses et versements]
    G --> D[Consulter tableau de bord et journal]
    G --> E[Suivre documents et maintenances]
    C --> F[Demarrer et cloturer une journee]
    C --> H[Declarer une course]
    C --> I[Enregistrer les passages de passagers]
    M --> J[Planifier et terminer une maintenance]
```

### 3.4 Architecture

L'application suit une architecture en couches :

```mermaid
flowchart LR
    U[Navigateur] --> W[Controleurs Spring MVC]
    W --> S[Services metier]
    S --> R[Repositories Spring Data]
    R --> D[(MongoDB Atlas ou local)]
    W --> T[Templates Thymeleaf]
    T --> U
```

- **Contrôleurs** : reçoivent les requêtes web, préparent les données d'écran et délèguent les règles métier.
- **Services** : appliquent les règles pour les courses, les journées, les maintenances et le compteur.
- **Repositories** : lisent et enregistrent les documents MongoDB avec Spring Data.
- **Entités et DTO** : représentent les documents persistés et les données de formulaire.
- **Templates** : affichent les pages HTML Thymeleaf.
- **Configuration et exceptions** : définissent la sécurité, le stockage des photos et les erreurs présentées à l'utilisateur.

## 4. Réalisation

### 4.1 Technologies

| Technologie | Utilisation |
|---|---|
| Java 25 | Langage de programmation |
| Spring Boot 3.5.7 | Démarrage et configuration de l'application |
| Spring MVC et Thymeleaf | Contrôleurs et pages web côté serveur |
| Spring Data MongoDB | Persistance dans MongoDB |
| Spring Security | Connexion par formulaire et autorisations par rôle |
| Bean Validation | Validation des formulaires |
| Maven | Dépendances, compilation et exécution des tests |
| MongoDB Atlas | Base de données distante pour l'exécution en ligne |

### 4.2 Écrans et modules réalisés

- **Tableau de bord** : compteurs de véhicules, chauffeurs, courses, journées, versements, maintenances et documents ; statistiques détaillées. La carte et ses positions sont explicitement présentées comme une simulation.
- **Chauffeurs et véhicules** : formulaires validés, recherche, pages de résultats et photos JPG/PNG limitées à 5 Mo.
- **Journées** : déclaration du départ et du retour, contrôles du kilométrage et du carburant, calcul du bilan de conduite et mise à jour de la disponibilité du véhicule.
- **Courses** : enregistrement des trajets, calcul du tarif et association à une journée ouverte lorsque les conditions correspondent.
- **Versements** : gestion des paiements et affichage des états financiers disponibles dans le module.
- **Rapports complémentaires** : export CSV mensuel des versements et indicateur par véhicule calculant les recettes diminuées des coûts de maintenance saisis. Cet indicateur ne tient pas compte des autres charges et n'est pas un bénéfice net.
- **Maintenances et documents** : suivi des interventions et des dates d'expiration.
- **Compteur de passagers** : simulation d'entrées et de sorties sur trois portes ; chaque événement est conservé. Aucun capteur physique ou matériel GPS n'est connecté.
- **Journal** : conservation du nom d'utilisateur, de l'action, de la cible et de la date pour les opérations journalisées.

### 4.3 Extraits de code

Le service des courses calcule le prix et refuse un véhicule qui ne peut pas rouler :

```java
if (course.getVehicule().getStatut() == StatutVehicule.EN_MAINTENANCE
        || course.getVehicule().getStatut() == StatutVehicule.HORS_SERVICE) {
    throw new IllegalArgumentException("Ce véhicule n'est pas disponible pour une course.");
}
course.setTarif(prixBase.add(prixKm.multiply(BigDecimal.valueOf(kilometres))));
```

Le dépôt personnalisé applique une modification atomique au document de course et n'autorise une sortie que si le nombre de passagers à bord est supérieur à zéro :

```java
Criteria criteria = Criteria.where("id").is(courseId);
if (direction == DirectionPassager.ENTREE) {
    update.inc("passagersTransportes", 1).inc("passagersALord", 1);
} else {
    criteria.and("passagersALord").gt(0);
    update.inc("passagersSortis", 1).inc("passagersALord", -1);
}
```

Ces extraits illustrent des règles métier précises ; les versions complètes se trouvent dans `CourseService` et `CourseRepositoryCustomImpl`.

### 4.4 Configuration et démarrage

La connexion à MongoDB est définie par `MONGODB_URI` et la base par `MONGODB_DATABASE` (valeur par défaut : `flotte_taxis`). En l'absence d'URI, l'application utilise une instance locale sur `localhost:27017`. Les fichiers utilisateurs et chauffeurs sont conservés dans le dossier `uploads` par défaut, configurable avec `APP_UPLOAD_DIR`. Un `Dockerfile` et un blueprint Render sont fournis pour faciliter l'hébergement ; le déploiement effectif exige encore d'envoyer le code sur GitHub puis de fournir les secrets Atlas et les mots de passe dans Render. Le dossier d'images du service gratuit est temporaire.

Les opérations de journée, de maintenance et de comptage qui modifient plusieurs documents sont entourées de transactions MongoDB. Elles nécessitent une base configurée en replica set ; MongoDB Atlas fournit cette topologie. Les comptes de démonstration sont configurables avec des variables d'environnement `DEMO_*` et leurs mots de passe ne sont pas codés dans la classe de sécurité.

La commande de démarrage documentée pour Windows est :

```powershell
.\mvnw.cmd spring-boot:run
```

Les comptes de démonstration sont listés dans `README.md`. Ils sont destinés à la présentation et doivent être remplacés ou sécurisés avant une utilisation réelle sur Internet.

### 4.5 Illustrations à insérer dans la version remise

Pour documenter le résultat visuel, ajouter des captures d'écran prises dans l'application après connexion avec les comptes de démonstration :

1. Tableau de bord et statistiques.
2. Liste des véhicules et formulaire d'affectation.
3. Départ ou clôture d'une journée.
4. Formulaire d'une course et compteur de passagers.
5. Liste des maintenances ou documents avec leur état.

Les captures doivent être prises sur une base de démonstration et ne doivent pas montrer l'URI MongoDB, un mot de passe réel ni d'autres secrets.

## 5. Tests

### 5.1 Stratégie

Les tests automatisés du projet utilisent JUnit, Mockito et Spring Boot Test. Ils ciblent principalement les règles de la couche service et certaines entités : calcul des tarifs, journées de conduite, compteur, stockage des photos, versements, documents et correspondance des entités avec MongoDB.

Commande d'exécution :

```powershell
.\mvnw.cmd test
```

Lors de la validation de cette version, **24 tests ont réussi**, sans échec ni erreur, avec `.\mvnw.cmd test`. Cela inclut les tests de l'export CSV et du calcul des indicateurs par véhicule. Le contexte Spring des tests démarre sans serveur Mongo local ; les tests unitaires des services utilisent des dépôts simulés.

### 5.2 Scénarios fonctionnels de démonstration

| Scénario | Résultat attendu |
|---|---|
| Se connecter comme gestionnaire | Accéder au tableau de bord et aux modules de gestion. |
| Rechercher un chauffeur ou un véhicule | Obtenir une liste filtrée et triée, découpée en pages côté serveur. |
| Créer une course avec des kilomètres | Le tarif est recalculé selon le prix de base et le prix au kilomètre. |
| Utiliser un véhicule hors service ou en maintenance | L'opération de course ou de départ est refusée avec un message explicite. |
| Démarrer une journée avec un kilométrage inférieur au dernier relevé | Le départ est refusé. |
| Clôturer une journée | Les kilomètres et passagers sont calculés et le véhicule redevient disponible. |
| Enregistrer une sortie de passager sans passager à bord | Le compteur refuse l'opération et conserve un état cohérent. |
| Consulter un document proche de son échéance | Son statut d'expiration est évalué par rapport à la date courante. |
| Ouvrir un module avec un rôle non autorisé | L'accès est refusé par Spring Security. |

Une collection Postman et la documentation d'architecture se trouvent dans le dossier `docs`. L'interface principale étant rendue par Thymeleaf, les scénarios fonctionnels doivent également être présentés directement dans le navigateur.

## 6. Difficultés rencontrées et solutions apportées

### 6.1 Passage de MySQL à MongoDB

Le sujet de départ indiquait MySQL. Après accord de l'enseignant, la persistance a été adaptée à MongoDB : remplacement de Spring Data JPA par Spring Data MongoDB, conversion des identifiants en chaînes et adaptation des dépôts et relations. Les fichiers SQL conservés dans le dépôt sont historiques et ne chargent pas la base MongoDB.

### 6.2 Disponibilité des véhicules

L'état d'un véhicule dépend de son affectation, d'une journée ouverte et d'une éventuelle maintenance. Les validations des services de course, journée et maintenance empêchent les usages incompatibles et synchronisent le statut du véhicule lors d'un départ, d'une clôture ou d'une intervention.

### 6.3 Isolation des données par rôle

Les contrôles ne reposent pas uniquement sur l'affichage des menus : Spring Security protège aussi les routes. Les opérations du chauffeur vérifient son association au profil chauffeur afin qu'il ne puisse gérer les journées d'un autre compte.

### 6.4 Compteur de passagers sans matériel

Le matériel de comptage n'étant pas disponible pour le projet, trois portes sont représentées par des actions de l'interface. Une mise à jour atomique évite de faire passer le nombre de passagers embarqués sous zéro, même si plusieurs actions surviennent presque en même temps. Cette fonction est une simulation et ne doit pas être présentée comme une mesure provenant d'un capteur réel.

### 6.5 Connexion Atlas et hébergement

La connexion distante nécessite une URI protégée et une règle d'accès réseau MongoDB Atlas. Les secrets ne doivent pas être intégrés au dépôt. Le fonctionnement local connecté à Atlas a été vérifié ; le déploiement public reste une étape séparée à réaliser et à tester.

## 7. Conclusion et perspectives

L'application fournit une base fonctionnelle de gestion de flotte couvrant les besoins centraux du thème 15 : chauffeurs, véhicules, courses, versements, maintenances, documents et statistiques. Les journées de conduite, le journal d'actions, les photos et le compteur simulé complètent la démonstration. La connexion à MongoDB Atlas est opérationnelle en local et l'emploi de MongoDB a été accepté par l'enseignant.

Les améliorations à envisager avant ou après la soutenance sont :

1. Ajouter des tests d'intégration web et un scénario de vérification de bout en bout avec les rôles.
2. Affiner l'indicateur de rentabilité avec les dépenses de carburant, d'assurance et autres charges si ces données sont recueillies.
3. Remplacer la carte simulée par une intégration GPS uniquement si le matériel et les données réelles deviennent disponibles.
4. Déployer l'application sur un hébergeur, configurer Atlas et un stockage persistant pour les photos, puis vérifier le lien public.
5. Remplacer les comptes de démonstration en mémoire par une gestion sécurisée et persistante si l'application est destinée à un usage réel.

## 8. Annexes

### Annexe A — Mise en route et données de démonstration

La configuration de la base MongoDB, le démarrage et les comptes de démonstration sont décrits dans `README.md`. La base Atlas est initialement vide : les chauffeurs, véhicules et données de démonstration se créent depuis l'application. Le script `database.sql` est un ancien script MySQL et **ne doit pas être exécuté pour initialiser MongoDB**. Aucun jeu de données SQL n'est automatiquement importé.

### Annexe B — Comptes de test

Les noms d'utilisateur et les mots de passe temporaires des rôles gestionnaire, chauffeur et mécanicien sont fournis dans le `README.md` pour la démonstration. Ne pas réutiliser ces identifiants sur un service public ou en production.

### Annexe C — Répartition du travail

Projet individuel : analyse du besoin, conception, développement des modules, tests, documentation et préparation de la démonstration réalisés par l'étudiant(e). Les contributions et commits sont consultables dans l'historique Git du dépôt.

### Annexe D — Documents du dépôt

- `README.md` : installation, démarrage, rôles, configuration MongoDB et limites des fonctions simulées.
- `docs/architecture.md` : diagrammes de classes et cas d'utilisation.
- `docs/postman-collection.json` : requêtes de référence pour les principaux écrans.
- `src/test/java` : tests automatisés.
- `database.sql` : ancien script MySQL, non applicable à la base MongoDB retenue.
