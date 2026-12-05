# Gestion d'une flotte de taxis

Projet individuel Spring Boot pour le thème n°15 du module Framework Java.

## Technologies

- Java 25 (LTS)
- Spring Boot 3.5.7
- Spring Web
- Spring Data MongoDB
- Spring Security
- Thymeleaf
- Validation
- MongoDB Atlas
- Maven

## Démarrage

1. Installer le JDK 25 (LTS).
2. Dans MongoDB Atlas, créer un utilisateur de base de données avec le rôle `readWrite` sur la base `flotte_taxis` et autoriser l'adresse IP de ton ordinateur dans **Network Access**.
3. Dans PowerShell, à la racine du projet, définir l'URI Atlas puis démarrer l'application :

```powershell
$env:MONGODB_URI='mongodb+srv://UTILISATEUR:MOT_DE_PASSE@CLUSTER.mongodb.net/flotte_taxis?retryWrites=true&w=majority'
.\mvnw.cmd spring-boot:run
```

Remplace les valeurs d'exemple par celles fournies par Atlas. Si le mot de passe contient des caractères spéciaux, encode-les pour une URL. Ne partage pas l'URI et ne l'enregistre pas dans Git. MongoDB crée la base et les collections au fur et à mesure des premiers enregistrements.
La base utilisée par défaut est `flotte_taxis` (variable facultative `MONGODB_DATABASE`). L'URI peut donc se terminer par `.mongodb.net/` sans nom de base, ou inclure `/flotte_taxis`.
Les photos des chauffeurs et des véhicules peuvent être ajoutées ou remplacées depuis leurs formulaires.
Les fichiers JPG et PNG (5 Mo maximum) sont enregistrés dans le dossier `uploads` du projet.
Pour choisir un autre emplacement, définissez la variable d'environnement `APP_UPLOAD_DIR`.

4. Ouvrir `http://localhost:8080`.

Pour développer localement, MongoDB doit être installé et démarré sur le port `27017`. Le profil `dev` utilise la base locale `flotte_taxis_dev`.
Les opérations qui modifient plusieurs documents utilisent des transactions MongoDB : une instance locale doit être configurée en replica set, ou l'application doit se connecter à Atlas. Un serveur MongoDB local autonome ne prend pas en charge ces transactions.

## Départ et clôture des journées

Dans **Journées**, le chauffeur lié à son compte ou le gestionnaire enregistre un départ avec le kilométrage
et le niveau de carburant du tableau de bord. À la clôture, il saisit les relevés de retour.
Les courses et le compteur de passagers ouverts pendant cette journée sont associés à son
bilan. Le véhicule est marqué occupé au départ, puis redevient disponible à la clôture.
Le démarrage reste une déclaration manuelle tant qu'un boîtier OBD/GPS n'est pas connecté.

## Comptes de test

| Rôle | Nom d'utilisateur | Mot de passe |
|---|---|---|
| Gestionnaire | `gestionnaire` | `gestionnaire123` |
| Chauffeur | `chauffeur` | `chauffeur123` |
| Mécanicien | `mecanicien` | `mecanicien123` |

## Journalisation

Les opérations importantes sont enregistrées dans le menu **Journal** pour le rôle gestionnaire.
Chaque entrée conserve le nom d'utilisateur, l'action, la cible concernée et la date.

## Rapports et indicateurs

- Les listes des chauffeurs et véhicules peuvent être recherchées et parcourues avec les boutons de pagination.
- Dans **Versements**, choisir un mois et une année puis cliquer sur **Exporter le mois en CSV** pour télécharger le relevé.
- Le tableau de bord compare, par véhicule, les recettes enregistrées aux coûts de maintenance saisis. Le solde affiché ne tient pas compte du carburant, de l'assurance ou des autres charges et ne représente donc pas un bénéfice net.

## Droits par rôle

- **Gestionnaire** : chauffeurs, véhicules, courses, journées, versements, documents et tableau de bord.
- **Chauffeur** : ses courses, le compteur de passagers et ses journées de conduite.
- **Mécanicien** : planification et clôture des maintenances.

La base Atlas est vide au départ : connecte-toi avec le compte gestionnaire et ajoute les chauffeurs,
véhicules et autres données depuis l'application. Les données MySQL précédentes ne sont pas
supprimées, mais elles ne sont pas transférées automatiquement vers MongoDB.

Les identifiants de démonstration sont des valeurs d'exemple pour le travail en local. L'application accepte des variables d'environnement distinctes afin de les remplacer avant une mise en ligne :

| Variable | Valeur locale par défaut |
|---|---|
| `DEMO_GESTIONNAIRE_USERNAME` / `DEMO_GESTIONNAIRE_PASSWORD` | `gestionnaire` / `gestionnaire123` |
| `DEMO_CHAUFFEUR_USERNAME` / `DEMO_CHAUFFEUR_PASSWORD` | `chauffeur` / `chauffeur123` |
| `DEMO_MECANICIEN_USERNAME` / `DEMO_MECANICIEN_PASSWORD` | `mecanicien` / `mecanicien123` |

Définis des mots de passe propres à la démonstration hébergée dans les variables secrètes de la plateforme. Si le nom d'utilisateur du chauffeur change, adapte également le champ **Compte utilisateur** du profil chauffeur correspondant dans l'application.

Pour le déploiement, configure `MONGODB_URI` dans les variables secrètes de l'hébergeur et autorise
sa connexion dans Atlas **Network Access**. Le dossier `uploads` est local : utilise un stockage
persistant pour conserver les photos après un redéploiement.

### Déploiement Render

Le dépôt contient un `Dockerfile` Java 25 et un `render.yaml` pour créer un service web Render gratuit.

1. Envoie les changements sur GitHub puis, dans Render, crée un **Blueprint** à partir de ce dépôt et confirme la création du service `flotte-taxis`.
2. Dans les variables du service, renseigne `MONGODB_URI` avec l'URI Atlas, puis des mots de passe propres à la démonstration pour `DEMO_GESTIONNAIRE_PASSWORD`, `DEMO_CHAUFFEUR_PASSWORD` et `DEMO_MECANICIEN_PASSWORD`. Ces valeurs sont des secrets : ne les mets pas dans Git ni dans une capture.
3. Dans Atlas **Network Access**, autorise les adresses de sortie indiquées par Render. Si tu dois autoriser toutes les adresses pour une démonstration temporaire, utilise un utilisateur MongoDB dédié avec un mot de passe robuste et un accès limité à `flotte_taxis`, puis retire cette règle après la démonstration.
4. Attends que Render indique que le service est disponible, puis ouvre son URL `https://...onrender.com`. Le contrôle de santé utilise la page publique `/login`.

Le stockage des données MongoDB est persistant. En revanche, les services Render gratuits n'offrent pas de disque persistant : les photos téléversées dans `/tmp/uploads` peuvent disparaître au redémarrage ou au redéploiement. Téléverse des photos de démonstration après le déploiement et conserve-en une copie locale.

## Tests

```powershell
.\mvnw.cmd test
```

## Compteur simulé de passagers

Dans **Courses**, ouvrir **Compteur** pour une course. Les boutons d'entrée et de sortie
simulent les capteurs de chacune des trois portes passagers et conservent l'heure ainsi
que l'utilisateur ayant enregistré le passage. Une sortie est refusée si aucun passager
n'est à bord. Le compteur est une simulation logicielle ; la connexion d'un ESP32 et de
capteurs infrarouges nécessite encore le matériel et son micrologiciel.
