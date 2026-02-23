# Description de l'architecture

## Vue d'ensemble

L'application suit une architecture **MVC stricte** avec les couches suivantes :

- **View** (Swing)
- **Controller**
- **Service**
- **DAO**
- **BO** (Business Objects)
- **DTO** (Data Transfer Objects)
- **Util** (connexion DB, helpers) et **Config**

Le flux des données est unidirectionnel : **View → Controller → Service → DAO → Base de données**. Aucun accès direct à la base depuis la vue ou le controller.

---

## Rôles des couches

### DTO (Data Transfer Objects)

- **Rôle** : Objets de **transfert** entre la couche présentation (View, Controller) et la couche métier (Service).
- **Contenu** : Données « plates » (attributs simples, pas de logique). Ex. : `ClientDTO` (idClient, nom, prenom, email, telephone).
- **Utilisation** : La vue remplit un DTO à partir des champs saisies ; le controller passe ce DTO au service. Le service renvoie des DTO au controller pour affichage.

### BO (Business Objects)

- **Rôle** : Représentent les **entités du domaine métier** utilisées en interne (Service, DAO).
- **Contenu** : Même structure que les tables (Client, Materiel, Location). Pas d’annotations JPA/ORM.
- **Utilisation** : Le Service convertit DTO → BO avant d’appeler le DAO ; le DAO lit/écrit des BO et les convertit depuis/depuis le `ResultSet` JDBC.

### DAO (Data Access Object)

- **Rôle** : **Accès aux données uniquement**. Pas de logique métier.
- **Responsabilités** : Ouvrir une connexion (via `DbConnection`), exécuter des requêtes SQL avec `PreparedStatement`, mapper les `ResultSet` en BO, fermer les ressources (try-with-resources).
- **Interdictions** : Pas de validation métier, pas d’appel à d’autres services, pas de calcul (ex. retards).

### Service

- **Rôle** : **Toute la logique métier**.
- **Responsabilités** :
  - Validation des données (champs obligatoires, cohérence des dates, quantités).
  - Conversion DTO ↔ BO.
  - Appel des DAO pour lire/écrire.
  - Règles métier : création de location (vérifier quantité disponible), enregistrement du retour (incrémenter quantité), mise à jour des retards (statut EN_RETARD).
- **Interdictions** : Pas d’accès direct JDBC, pas de composants Swing.

### Controller

- **Rôle** : **Lien entre la View et le Service**.
- **Responsabilités** : Recevoir les appels de la vue (ex. « ajouter un client »), appeler le service avec les DTO, renvoyer les résultats (listes de DTO, ou signal d’erreur).
- **Interdictions** : Pas de logique métier, pas d’accès à la base, pas de construction d’interface (juste réception des actions et transmission au service).

### View (Java Swing)

- **Rôle** : **Interface graphique uniquement**.
- **Responsabilités** : Afficher les données (JTable, champs), capturer les actions utilisateur (boutons, sélection), appeler le Controller avec des DTO ou des identifiants, afficher les messages (JOptionPane).
- **Interdictions** : Aucune logique métier, aucun accès à la base, aucun appel direct au Service ou au DAO.

### Util et Config

- **DbConnection** : Fournit une `Connection` JDBC via `DriverManager` (une par appel). Les DAO ferment la connexion.
- **DbConfig** : Charge `db.properties` (URL, user, password) pour la connexion.

---

## Principes respectés

- **Séparation des responsabilités** : Chaque couche a un rôle précis.
- **Pas de mélange BD et interface** : La vue ne connaît pas la base.
- **Préparation des requêtes** : `PreparedStatement` partout pour éviter les injections et clarifier le code.
- **Gestion des erreurs** : Exceptions métier (`NotFoundException`, `BusinessException`) pour les cas métier ; les erreurs SQL sont encapsulées et remontées de manière contrôlée.
