# Gestion d'une flotte de taxis

Projet individuel Spring Boot pour le thème n°15 du module Framework Java.

## Technologies

- Java 25 (LTS)
- Spring Boot 3.5.7
- Spring Web
- Spring Data JPA
- Spring Security
- Thymeleaf
- Validation
- MySQL 8
- Maven

## Démarrage

1. Installer le JDK 25 (LTS).
2. Pour l'aperçu, H2 en mémoire est utilisé par défaut : aucune installation MySQL n'est nécessaire.
3. Exécuter :

```powershell
$env:JAVA_HOME="C:\Program Files\Microsoft\jdk-25.0.5.102-hotspot"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd spring-boot:run
```

Les photos des chauffeurs et des véhicules peuvent être ajoutées ou remplacées depuis leurs formulaires.
Les fichiers JPG et PNG (5 Mo maximum) sont enregistrés dans le dossier `uploads` du projet.
Pour choisir un autre emplacement, définissez la variable d'environnement `APP_UPLOAD_DIR`.

4. Ouvrir `http://localhost:8080`.

Pour utiliser MySQL 8, lancer `database.sql`, puis définir `SPRING_PROFILES_ACTIVE=mysql`,
`DB_USERNAME` et `DB_PASSWORD` avant de démarrer.

## Départ, clôture et notifications email

Dans **Journées**, le chauffeur lié à son compte ou le gestionnaire enregistre un départ avec le kilométrage
et le niveau de carburant du tableau de bord. À la clôture, il saisit les relevés de retour.
Les courses et le compteur de passagers ouverts pendant cette journée sont associés à son
bilan. Le véhicule est marqué occupé au départ, puis redevient disponible à la clôture.

L'adresse de notification du responsable est définie par `OWNER_EMAIL`. La configuration
utilise Gmail comme serveur SMTP par défaut; l'envoi réel nécessite un mot de passe d'application
Google (et la validation en deux étapes sur le compte). Créez-le dans les paramètres de sécurité
du compte Google, puis définissez le secret localement avant de démarrer :

```powershell
$env:OWNER_EMAIL="adresse-du-responsable"
$env:MAIL_HOST="smtp.gmail.com"
$env:MAIL_PORT="587"
$env:MAIL_USERNAME="adresse-gmail-expediteur"
$env:MAIL_PASSWORD="COLLER-ICI-LE-MOT-DE-PASSE-D-APPLICATION"
$env:MAIL_FROM="adresse-gmail-expediteur"
```

Sans ces paramètres, les journées restent enregistrées et l'application affiche clairement
que l'email n'a pas été envoyé. Ne pas enregistrer de mot de passe SMTP dans Git. Le
démarrage reste une déclaration manuelle tant qu'un boîtier OBD/GPS n'est pas connecté.
Après avoir défini les paramètres et redémarré l'application, connectez-vous comme
gestionnaire, ouvrez **Email** dans la barre de navigation et utilisez **Envoyer le test**
pour vérifier la livraison.

## Comptes de test

| Rôle | Nom d'utilisateur | Mot de passe |
|---|---|---|
| Gestionnaire | `gestionnaire` | `gestionnaire123` |
| Chauffeur | `chauffeur` | `chauffeur123` |
| Mécanicien | `mecanicien` | `mecanicien123` |

## Journalisation

Les opérations importantes sont enregistrées dans le menu **Journal** pour le rôle gestionnaire.
Chaque entrée conserve le nom d'utilisateur, l'action, la cible concernée et la date.

## Droits par rôle

- **Gestionnaire** : chauffeurs, véhicules, courses, journées, versements, documents et tableau de bord.
- **Chauffeur** : ses courses, le compteur de passagers et ses journées de conduite.
- **Mécanicien** : planification et clôture des maintenances.

Le compte chauffeur de démonstration est lié au chauffeur Jean Nze dans les données initiales.
Le profil `dev` charge automatiquement des données fictives dans H2 : chauffeurs, véhicules,
journées terminées et en cours, courses avec événements de compteur, versements, maintenances
et documents (valides, expirés ou bientôt à échéance). La base H2 est recréée au démarrage
du profil `dev`, donc ces données de démonstration sont réinitialisées à chaque lancement.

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
