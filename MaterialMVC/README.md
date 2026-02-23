# Gestion Location Matériel Informatique

Application Desktop de gestion d'un centre de location de matériel informatique (MVC, JDBC, sans ORM). **Deux interfaces** : **Swing** (legacy) et **JavaFX** (moderne, par défaut).

## Prérequis

- **Java 17** (ou supérieur)
- **Maven 3.6+**
- **MySQL 8** (ou MariaDB compatible)

## Base de données

1. Démarrer MySQL et créer l'utilisateur si besoin.
2. Configurer la connexion dans `src/main/resources/db.properties` :

```properties
jdbc.url=jdbc:mysql://localhost:3306/gestion_location?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
jdbc.user=root
jdbc.password=VOTRE_MOT_DE_PASSE
```

**Création automatique du schéma** : au démarrage, l'application crée la base `gestion_location` et les tables (`client`, `materiel`, `location`) si elles n'existent pas. Vous n'avez pas besoin d'exécuter le script SQL à la main.

Pour recréer la base manuellement (script complet avec données de test) :
```bash
mysql -u root -p < database/schema.sql
```

## Compilation et exécution

### Avec Maven

Par défaut, `mvn exec:java` lance l’interface **JavaFX**. Pour lancer l’interface **Swing** : `mvn exec:java -Dexec.mainClass="com.gestionlocation.Main"`.

```bash
cd MaterialMVC
mvn clean compile
mvn exec:java
```

Ou pour lancer directement sans `exec:java` (après compilation) :

```bash
mvn clean package
java -cp "target/MaterialMVC-1.0-SNAPSHOT.jar;target/dependency/*" com.gestionlocation.Main
```

Pour exécuter avec le classpath Maven (recommandé en développement) :

```bash
mvn compile
mvn dependency:copy-dependencies -DoutputDirectory=target/lib
java -cp "target/classes;target/lib/*" com.gestionlocation.Main
```

### Avec un IDE

1. Importer le projet en tant que **Maven project**.
2. **JavaFX** : main class = `com.gestionlocation.MainFX` (par défaut).
3. **Swing** : main class = `com.gestionlocation.Main`.
4. Lancer l’application.

## Structure des packages

```
com.gestionlocation
├── config       → DbConfig (chargement db.properties)
├── controller   → ClientController, MaterielController, LocationController
├── dao          → ClientDAO, MaterielDAO, LocationDAO (JDBC uniquement)
├── dto          → ClientDTO, MaterielDTO, LocationDTO
├── bo           → Client, Materiel, Location (objets métier)
├── service      → ClientService, MaterielService, LocationService (logique métier)
├── view         → MainFrame, ClientView, MaterielView, LocationView (Swing)
│   └── fx       → AppFX, ClientViewFX, MaterielViewFX, LocationViewFX (JavaFX)
├── util         → DbConnection (DriverManager)
├── exception    → NotFoundException, BusinessException
├── Main.java    → Point d'entrée Swing
└── MainFX.java  → Point d'entrée JavaFX (recommandé)
```

## Rôles des couches (résumé)

| Couche      | Rôle |
|------------|------|
| **View**   | Interface Swing (`view`) ou JavaFX (`view.fx`). Affiche les données (DTO), envoie les actions au Controller. Aucune logique métier, aucun accès BD. |
| **Controller** | Reçoit les actions de la vue, appelle le Service avec des DTO, transmet les résultats à la vue. Pas de logique métier. |
| **Service** | Toute la logique métier : validation, conversion DTO ↔ BO, règles (retards, quantités). Appelle les DAO. |
| **DAO**    | Accès aux données uniquement (JDBC, PreparedStatement). Lit/écrit les BO. Fermeture des ressources (try-with-resources). |
| **DTO**    | Objets de transfert entre View/Controller et Service. |
| **BO**     | Objets du domaine métier, utilisés par Service et DAO. |
| **Util/Config** | Connexion BD (DriverManager), chargement de la configuration. |

## Fonctionnalités

- **Clients** : CRUD + recherche (nom, prénom, email).
- **Matériel** : CRUD + recherche (nom, catégorie). États : Disponible, Loué, Maintenance.
- **Locations** : Créer une location (emprunt), enregistrer un retour. Gestion des retards (statut EN_RETARD si date de retour prévue dépassée).

## Documentation UML (PlantUML)

Les diagrammes sont dans le dossier `docs/` au format PlantUML (`.puml`) :

1. **architecture.puml** — Rôles des couches et flux de données.
2. **diagramme-classes.puml** — Diagramme de classes simplifié.
3. **sequence-ajout-client.puml** — Séquence : ajouter un client.
4. **sequence-effectuer-location.puml** — Séquence : effectuer une location.
5. **sequence-retour-materiel.puml** — Séquence : retourner un matériel.
6. **workflow-location.puml** — Workflow (flowchart) du processus de location.

Pour générer des images : utiliser [PlantUML](https://plantuml.com/) (jar, plugin IDE ou serveur) avec la commande :

```bash
plantuml docs/*.puml
```

## Conventions respectées

- Pas d’ORM (JDBC via DriverManager uniquement).
- PreparedStatement pour toutes les requêtes paramétrées.
- Fermeture des ressources JDBC (try-with-resources).
- Exceptions métier : `NotFoundException`, `BusinessException`.
- Séparation stricte : pas de logique métier dans la vue, pas d’accès BD dans le Controller.
