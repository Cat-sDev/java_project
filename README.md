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
- Consultation du catalogue avec recherche par nom
- Consultation de la disponibilité en stock
- Création de compte client
- Réservation de médicaments (statuts : *En attente*, *Confirmée*, *Refusée*)

### Espace professionnel
- **Tableau de bord** : chiffre d'affaires et nombre de ventes du jour, nombre de clients,
  alertes stock, graphique des ventes
- **Médicaments** : CRUD complet, prix d'achat / prix de vente, seuil minimal,
  dates de fabrication et d'expiration, type de vente (*Libre* / *Ordonnance*)
- **Catégories** : CRUD
- **Fournisseurs** : CRUD, approvisionnement du stock
- **Stock** : entrées, mouvements, historique, détection des ruptures et stocks faibles
- **Ventes** : panier multi-lignes, contrôle de l'ordonnance, décrément du stock
  et mise à jour des réservations dans une transaction unique
- **Factures** : génération, consultation, historique, **export PDF**
- **Clients** : CRUD, historique des achats par client
- **Utilisateurs** : CRUD (réservé à l'administrateur)
- **Statistiques** : chiffre d'affaires et ventes du jour / semaine / mois,
  produits les plus vendus, répartition par catégorie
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

14 tables : `UTILISATEUR`, `ADMINISTRATEUR`, `PHARMACIEN`, `CLIENT`, `CATEGORIE`, `MEDICAMENT`,
`FOURNISSEUR`, `STOCK`, `MOUVEMENT`, `VENTE`, `DETAILVENTE`, `FACTURE`, `RESERVATION`,
`JOURNALACTIVITE`.

L'héritage `UTILISATEUR` / `ADMINISTRATEUR` / `PHARMACIEN` / `CLIENT` est implémenté par
partage de clé primaire (`IDUTIL`). Des contraintes `CHECK` garantissent la cohérence métier :
prix de vente ≥ prix d'achat, date d'expiration > date de fabrication, seuil minimal > 0.

Le script complet de création se trouve dans [`database.sql`](database.sql).

## Rôles et permissions

| Permission | Administrateur | Pharmacien |
|---|:---:|:---:|
| Gérer les utilisateurs | ✅ | ❌ |
| Superviser le système | ✅ | ❌ |
| Gérer le catalogue (médicaments, catégories) | ❌ | ✅ |
| Gérer le stock | ❌ | ✅ |
| Gérer les fournisseurs | ✅ | ❌ |
| Enregistrer une vente / gérer les factures | ❌ | ✅ |
| Gérer les clients | ❌ | ✅ |
| Gérer les réservations | ❌ | ✅ |
| Consulter le tableau de bord | ✅ | ✅ |
| Consulter les statistiques | ✅ | ✅ |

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
et le jar `lib/mysql-connector-j-9.7.0.jar` au classpath, puis lancer `application.Main`.

**En ligne de commande**

```bash
# Compiler
javac -d out \
  --module-path /chemin/vers/javafx-sdk-21/lib:lib \
  --add-modules javafx.controls,javafx.fxml,mysql.connector.j \
  $(find src -name "*.java")

# Lancer
java -Dlog.verbose=true \
  --module-path out:/chemin/vers/javafx-sdk-21/lib:lib \
  --add-modules javafx.controls,javafx.fxml,mysql.connector.j \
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
├── lib/                      # mysql-connector-j-9.7.0.jar
└── src/
    ├── dao.properties        # Configuration de la connexion
    ├── module-info.java      # Module Java 21
    ├── application/
    │   ├── Main.java         # Point d'entrée
    │   ├── controller/       # 19 contrôleurs (un par vue)
    │   ├── dao/              # Interfaces (impl/) + implémentations JDBC
    │   ├── exception/        # DAOException, DAOConfigException
    │   ├── model/            # 19 classes métier
    │   ├── service/          # 14 services métier
    │   └── util/             # Connexion, session, permissions, PDF, logs
    ├── pictures/             # Icônes de l'interface
    └── ressources/
        └── com/pharmacy/
            ├── css/          # 6 feuilles de style
            └── fxml/         # 19 vues
```

## Sécurité

- Mots de passe stockés hachés en **SHA-256 avec sel aléatoire**, jamais en clair
- Comparaison des hachages en **temps constant** (`MessageDigest.isEqual`)
- Contrôle d'accès à deux niveaux : interface + services
- Requêtes **préparées** (PreparedStatement) partout, donc protections contre l'injection SQL
- Journal d'activité : traçabilité des connexions, ventes et opérations sensibles
- Erreurs gérées via un `UncaughtExceptionHandler` global et un journal sur console

> Pour une mise en production, remplacer SHA-256 par **bcrypt**, **PBKDF2** ou **Argon2**,
> et externaliser les identifiants de connexion (variables d'environnement).

## Licence

Ce projet est distribué sous licence **Apache License 2.0** — voir [LICENSE](LICENSE).

© 2026 Smart Pharmacy Management Contributors
