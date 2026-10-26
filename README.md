# Smart Pharmacy Management

Application de bureau de gestion de pharmacie écrite en **Java 21** avec **JavaFX** et **MySQL**.
Elle couvre le catalogue des médicaments, le stock, les ventes au comptoir, la facturation, la gestion
des clients, des fournisseurs, des utilisateurs, les statistiques et un espace public avec réservation
de médicaments.

Projet réalisé en équipe dans le cadre d'un cahier des charges pédagogique.

---

## Table des matières

- [Fonctionnalités](#fonctionnalités)
- [Stack technique](#stack-technique)
- [Architecture](#architecture)
- [Modèle de données](#modèle-de-données)
- [Rôles et permissions](#rôles-et-permissions)
- [Prérequis](#prérequis)
- [Installation](#installation)
  - [1. Base de données](#1-base-de-données)
  - [2. Configuration](#2-configuration)
  - [3. Compilation et exécution](#3-compilation-et-exécution)
- [Structure du projet](#structure-du-projet)
- [Sécurité](#sécurité)
- [Licence](#licence)

---

## Fonctionnalités

### Espace public (visiteur / client)
- Catalogue vitrine limité aux médicaments en **vente libre**, non expirés et disponibles en stock
- Recherche par nom et filtre par catégorie
- Prix, catégorie, type de vente et disponibilité en stock
- Création de compte client et connexion
- Panier, réservation de médicaments (statuts : *En attente*, *Confirmée*, *Vendue*, *Refusée*, *Annulée*)
- Expiration automatique après 3 h : toute réservation encore active (*En attente* ou *Confirmée*) est annulée si elle n'a pas été retirée, avec délai restant affiché côté client et pharmacien
- Envoi d'une ordonnance pendant la réservation (PDF, JPG ou PNG, 5 Mo maximum), stockée en base et consultable par le pharmacien

### Espace client
- Catalogue client complet : médicaments en vente libre et sur ordonnance, y compris les ruptures
- Recherche par nom, filtre par catégorie, prix, disponibilité et ajout au panier
- Suivi des réservations personnelles regroupées sous un numéro unique, avec le statut de chaque médicament (validé, non validé, en attente) et rafraîchissement automatique
- Historique des achats et détail des lignes
- Consultation et modification du profil (nom, email, téléphone, adresse)

### Espace professionnel
- **Tableau de bord** : chiffre d'affaires et nombre de ventes du jour, clients actifs
  (clients ayant déjà acheté), effectif du catalogue, bandeau d'alertes coloré selon
  la gravité (ruptures, stock faible, péremptions), graphiques des ventes et
  bouton d'actualisation
- **Médicaments** : CRUD complet, prix d'achat / prix de vente, seuil minimal,
  dates de fabrication et d'expiration, type de vente (*Libre* / *Ordonnance*)
- **Catégories** : CRUD
- **Fournisseurs** : CRUD, approvisionnement du stock
- **Stock** : entrées, mouvements, historique, détection des ruptures et stocks faibles
- **Ventes** : panier multi-lignes, consultation et validation de l'ordonnance jointe,
  décrément du stock et mise à jour des réservations dans une transaction unique
- **Factures** : génération, consultation, historique, **export PDF** avec logo de l'application, en-tête coloré, cachet de la pharmacie et signature du pharmacien
- **Clients** : consultation de la liste, recherche et historique des achats par client
- **Utilisateurs** : CRUD et suspension/réactivation d'un pharmacien (connexion bloquée), réservé à l'administrateur
- **Statistiques** : chiffre d'affaires et ventes du jour / semaine / mois,
  produits les plus vendus (période au choix), répartition par catégorie,
  produits les moins vendus
- **Journal d'activité** : traçabilité des actions (connexions, ventes,etc.)

## Stack technique

| Composant | Version / détail |
|---|---|
| Langage | Java 21 (`module-info.java` — application modulaire) |
| Interface graphique | JavaFX 21 (Controls, FXML, Graphics) |
| Base de données | MySQL 8 |
| Connecteur JDBC | `mysql-connector-j-9.7.0.jar` (bundlé dans `lib/`) |
| Sécurité des mots de passe | SHA-256 + sel aléatoire (16 octets), comparaison en temps constant |
| Build | Aucun — compilation directe avec `javac` / IDE |

Le projet utilise **FXML + CSS** pour l'interface, **JDBC** brut pour la persistance
(aucun ORM) et une architecture en **3 couches**.

## Architecture

```
FXML / CSS  →  Controller  →  Service  →  DAO (interface)  →  DAO (implémentation)  →  MySQL
```

- **Modèle** (`application.model`) : POJOs du domaine (utilisateurs, médicaments, ventes…).
- **Contrôleurs** (`application.controller`) : un contrôleur par vue FXML.
- **Services** (`application.service`) : logique métier, contrôle des droits, transactions.
- **DAO** (`application.dao`) : interfaces dans `dao/impl/`, implémentations JDBC dans `dao/`.
- **Utilitaires** (`application.util`) : connexion, session, permissions, logs, PDF.
- **Exceptions** (`application.exception`) : `DAOException`, `DAOConfigException`.

Le contrôle d'accès est appliqué **en deux couches** : masquage des éléments dans l'interface
(`AccessControl.possede`) et vérification réelle côté service (`AccessControl.exiger`).

## Modèle de données

16 tables : `UTILISATEUR`, `ADMINISTRATEUR`, `PHARMACIEN`, `CLIENT`, `CATEGORIE`, `MEDICAMENT`,
`FOURNISSEUR`, `STOCK`, `MOUVEMENT`, `VENTE`, `DETAILVENTE`, `FACTURE`, `LOTRESERVATION`,
`RESERVATION`, `ORDONNANCE`, `JOURNALACTIVITE`.

Une réservation regroupe plusieurs lignes de médicaments sous un numéro unique (`LOTRESERVATION`).
Chaque ligne conserve son propre statut (`En attente`, `Confirmée`, `Refusée`, `Vendue`, `Annulée`),
ce qui permet au pharmacien de valider ou refuser les médicaments séparément.

L'ordonnance est stockée centralement dans `ORDONNANCE.CONTENU` (`LONGBLOB`) et reliée à la
réservation par `RESERVATION.IDORD`. Le statut (`En attente`, `Validée`, `Refusée`) et le
pharmacien contrôleur sont conservés en base.

L'héritage `UTILISATEUR` / `ADMINISTRATEUR` / `PHARMACIEN` / `CLIENT` est implémenté par
partage de clé primaire (`IDUTIL`). Des contraintes `CHECK` garantissent la cohérence métier :
prix de vente ≥ prix d'achat, date d'expiration > date de fabrication, seuil minimal > 0.

Le script complet de création se trouve dans [`database.sql`](database.sql). Pour une base
existante, appliquer [`database_migration_ordonnance.sql`](database_migration_ordonnance.sql),
[`database_migration_image.sql`](database_migration_image.sql),
[`database_migration_suspension.sql`](database_migration_suspension.sql) puis
[`database_migration_lot_reservation.sql`](database_migration_lot_reservation.sql).

Les images des médicaments sont stockées hors base, dans
`~/.smart_pharmacy/images/medicaments/` ; la colonne `MEDICAMENT.IMAGE` ne contient que le
nom du fichier. Les images sont redimensionnées à 600 px maximum et le catalogue affiche
`pictures/drugs.png` par défaut.

## Rôles et permissions

| Permission | Administrateur | Pharmacien | Client |
|---|:---:|:---:|:---:|
| Gérer les utilisateurs | ✅ | ❌ | ❌ |
| Superviser le système | ✅ | ❌ | ❌ |
| Gérer le catalogue (médicaments, catégories) | ❌ | ✅ | ❌ |
| Gérer le stock | ❌ | ✅ | ❌ |
| Gérer les fournisseurs | ✅ | ❌ | ❌ |
| Enregistrer une vente / gérer les factures | ❌ | ✅ | ❌ |
| Gérer les clients | ❌ | ✅ | ❌ |
| Gérer les réservations | ❌ | ✅ | ❌ |
| Consulter le tableau de bord | ✅ | ✅ | ❌ |
| Consulter les statistiques | ✅ | ✅ | ❌ |
| Consulter son historique (réservations, achats) | ❌ | ❌ | ✅ |

## Prérequis

- **JDK 21** (ou supérieur)
- **JavaFX 21** (SDK)
- **MySQL 8** en service local
- Un IDE (IntelliJ IDEA ou Eclipse) ou le terminal

## Installation

### 1. Base de données

```bash
mysql -u root -p < database.sql

# Créer un utilisateur dédié (adaptez le mot de passe)
mysql -u root -p -e "
  CREATE DATABASE IF NOT EXISTS smart_pharmacy_management;
  CREATE USER IF NOT EXISTS 'smart_pharmacy_user'@'localhost'
    IDENTIFIED BY 'votre_mot_de_passe';
  GRANT ALL PRIVILEGES ON smart_pharmacy_management.*
    TO 'smart_pharmacy_user'@'localhost';
  FLUSH PRIVILEGES;"
```

### 2. Configuration

Modifiez [`src/dao.properties`](src/dao.properties) avec vos identifiants :

```properties
db.driver = com.mysql.cj.jdbc.Driver
db.url = jdbc:mysql://localhost:3306/smart_pharmacy_management
db.user = smart_pharmacy_user
db.password = votre_mot_de_passe

pharmacie.nom=Ma Pharmacie
pharmacie.adresse=12 rue de la Paix
pharmacie.telephone=+221 77 000 00 00
```

> Le fichier versionné contient des identifiants de développement : changez-les avant tout déploiement.

### 3. Compilation et exécution

Le projet étant modulaire, JavaFX doit être sur le **module path** et le projet compilé
avec `--module-path`.

**Avec IntelliJ IDEA**
Importer le dossier (`smart_pharmacy_management.iml` est fourni), ajouter le SDK JavaFX
et le jar `lib/mysql-connector-j-9.7.0.jar` au **module path**, puis lancer `application.Main`.

**En ligne de commande**

```bash
# Depuis smart_pharmacy_management/
javac -d out \
  --module-path lib/javafx-sdk-21.0.11/lib:lib/mysql-connector-j-9.7.0.jar \
  --add-modules javafx.controls,javafx.fxml,javafx.graphics \
  $(find src -name "*.java")

java -Dlog.verbose=true \
  --module-path out:lib/javafx-sdk-21.0.11/lib:lib/mysql-connector-j-9.7.0.jar \
  --add-modules javafx.controls,javafx.fxml,javafx.graphics \
  -cp src \
  smart_pharmacy_management/application.Main
```

> `mysql-connector-j` doit être sur le **module path** (et non le classpath) car
> `module-info.java` déclare `requires mysql.connector.j;`.

`-cp src` est nécessaire pour que `dao.properties`, les fichiers FXML, le CSS et les images
soient trouvés dans le classpath.

**Créer un compte administrateur**

`database.sql` ne contient que le schéma. Insérez un utilisateur administrator
avec un mot de passe haché — vous pouvez en générer un avec :

```java
System.out.println(application.util.PasswordUtil.hacher("votre_mot_de_passe"));
```

puis l'enregistrer dans `UTILISATEUR` et `ADMINISTRATEUR`.

## Structure du projet

```
smart_pharmacy_management/
├── database.sql              # Script de création du schéma MySQL
├── lib/                      # JavaFX SDK + mysql-connector-j-9.7.0.jar
└── src/
    ├── dao.properties        # Configuration de la connexion
    ├── module-info.java      # Module Java 21
    ├── application/
    │   ├── Main.java         # Point d'entrée
    │   ├── controller/       # 22 contrôleurs (un par vue)
    │   ├── dao/              # Interfaces (impl/) + implémentations JDBC
    │   ├── exception/        # DAOException, DAOConfigException
    │   ├── model/            # 22 classes métier
    │   ├── service/          # 17 services métier
    │   └── util/             # Connexion, session, permissions, PDF, logs
    ├── pictures/             # Icônes de l'interface
    └── ressources/
        └── com/pharmacy/
            ├── css/          # 7 feuilles de style
            └── fxml/         # 22 vues
```

## Sécurité

- Mots de passe stockés hachés en **SHA-256 avec sel aléatoire**, jamais en clair
- Comparaison des hachages en **temps constant** (`MessageDigest.isEqual`)
- Contrôle d'accès à deux niveaux : interface + services
- Requêtes **préparées** (PreparedStatement) partout, donc protections contre l'injection SQL
- Journal d'activité : traçabilité des connexions, ventes et opérations sensibles
- Un pharmacien suspendu par l'administrateur ne peut plus se connecter (contrôle dans `AuthService`)
- Erreurs gérées via un `UncaughtExceptionHandler` global et un journal sur console

> Pour une mise en production, remplacer SHA-256 par **bcrypt**, **PBKDF2** ou **Argon2**,
> et externaliser les identifiants de connexion (variables d'environnement).

## Licence

Ce projet est distribué sous licence **Apache License 2.0** — voir [LICENSE](LICENSE).

© 2026 Smart Pharmacy Management Contributors
