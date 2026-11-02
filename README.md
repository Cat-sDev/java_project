# Smart Pharmacy Management

Application de bureau de gestion de pharmacie **Tawfekh Pharmacie**, écrite en **Java 21** avec
**JavaFX** et **MySQL**. Elle couvre le catalogue des médicaments, le stock, les ventes au comptoir,
les commandes en ligne, les paiements, la facturation, la gestion des clients, des fournisseurs,
des utilisateurs, les statistiques et un espace public avec réservation de médicaments.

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
- [Données de démonstration](#données-de-démonstration)
- [Structure du projet](#structure-du-projet)
- [Sécurité](#sécurité)
- [Limites de la démonstration](#limites-de-la-démonstration)
- [Licence](#licence)

---

## Fonctionnalités

### Espace public (visiteur)
- Catalogue vitrine limité aux médicaments en **vente libre**, non expirés et disponibles en stock
- Recherche par nom et filtre par catégorie
- Prix, catégorie, type de vente, image et disponibilité en stock
- Création de compte client, connexion et **mot de passe oublié**
- Panier et réservation de médicaments après connexion
- Envoi d'une ordonnance pendant la réservation (PDF, JPG ou PNG, 5 Mo maximum),
  stockée en base et consultable par le pharmacien
- Statuts de réservation : *En attente*, *Confirmée*, *Refusée*, *Vendue*, *Annulée*
- Expiration automatique après **3 h** : toute réservation encore active est annulée si elle n'a
  pas été retirée, avec délai restant affiché côté client et pharmacien

### Espace client
- Catalogue client complet : médicaments en vente libre et sur ordonnance, y compris les ruptures
- Recherche par nom, filtre par catégorie, prix, disponibilité et ajout au panier
- Suivi des réservations personnelles regroupées sous un numéro unique, avec le statut de chaque
  médicament et rafraîchissement automatique toutes les 30 secondes
- Liste des ordonnances envoyées et de leur statut (*En attente*, *Validée*, *Refusée*)
- Paiement d'une commande validée : **Wave**, **Orange Money** ou **espèces au comptoir**
  - paiement mobile : QR code de démonstration, expiration après 15 minutes
  - espèces : à confirmer par un professionnel (pharmacien ou administrateur), expiration après 24 heures
- Téléchargement de la **facture PDF** de la commande (lignes validées, statut de paiement)
- Historique des achats et détail des lignes
- Consultation et modification du profil (nom, email, téléphone, adresse)
- Un compte client suspendu par l'administrateur ne peut plus se connecter

### Espace professionnel
- **Tableau de bord** : chiffre d'affaires et nombre de ventes sur 7 / 30 / 90 jours, clients actifs
  (ayant déjà acheté), effectif du catalogue, bandeau d'alertes coloré selon la gravité
  (ruptures, stock faible, péremptions), graphiques des ventes, produits les plus vendus,
  chiffre d'affaires par catégorie et bouton d'actualisation
- **Médicaments** : CRUD complet, image, prix d'achat / prix de vente, seuil minimal,
  dates de fabrication et d'expiration, type de vente (*Libre* / *Ordonnance*), recherche et
  filtres (*Expirés*, *Bientôt expirés*, *En rupture*, *Disponibles*)
- **Catégories** : création, renommage et suppression directement depuis l'écran Médicaments
- **Fournisseurs** : CRUD et recherche
- **Stock** : entrées, sorties, sortie pour péremption, historique des mouvements,
  détection des ruptures et stocks faibles
- **Ventes** : panier multi-lignes, création rapide d'un client au comptoir, prise en charge des
  demandes de réservation, vérification de l'ordonnance, contrôle du paiement, décrément du stock
  et mise à jour des réservations dans une transaction unique
- **Ordonnances** : consultation des ordonnances en attente, ouverture du fichier, refus,
  préparation d'une réservation à partir de l'ordonnance et validation par le pharmacien
- **Factures** : génération, consultation, impression, historique et **export PDF** avec logo,
  en-tête coloré, cachet de la pharmacie et signature du pharmacien
- **Ventes & commandes** : suivi des ventes, des commandes confirmées et non confirmées avec
  compteurs, montants et statuts
- **Clients** : liste, recherche, modification, historique des achats et suspension/réactivation
  d'un compte (suspension réservée à l'administrateur)
- **Utilisateurs** : CRUD des pharmaciens et suspension/réactivation (connexion bloquée),
  réservé à l'administrateur
- **Statistiques** : période au choix (jour, 7 jours, 30 jours, mois, année ou personnalisée),
  chiffre d'affaires, ventes, panier moyen et marge comparés à la période précédente,
  évolution journalière, produits les plus et les moins vendus, répartition par catégorie,
  par heure et par jour de la semaine, valeur du stock et alertes, **export CSV**
- **Journal d'activité** : traçabilité des actions (connexions, ventes, paiements, suspensions, etc.)

## Stack technique

| Composant | Version / détail |
|---|---|
| Langage | Java 21 (`module-info.java` — application modulaire) |
| Interface graphique | JavaFX 21.0.11 (Controls, FXML, Graphics) |
| Base de données | MySQL 8 |
| Connecteur JDBC | `mysql-connector-j-9.7.0.jar` (fourni dans `lib/`) |
| Emails | Jakarta Mail 2.0.1 + Jakarta Activation 2.0.1 (SMTP) |
| QR codes | ZXing Core 3.5.3 |
| Sécurité des mots de passe | SHA-256 + sel aléatoire (16 octets), comparaison en temps constant |
| Build | Aucun — compilation directe avec `javac` / IDE |

Le projet utilise **FXML + CSS** pour l'interface, **JDBC** brut pour la persistance
(aucun ORM) et une architecture en **3 couches**.

## Architecture

```
FXML / CSS  →  Controller  →  Service  →  DAO (interface)  →  DAO (implémentation)  →  MySQL
```

- **Modèle** (`application.model`) : POJOs du domaine (utilisateurs, médicaments, ventes, paiements…).
- **Contrôleurs** (`application.controller`) : un contrôleur par écran ou formulaire.
- **Services** (`application.service`) : logique métier, contrôle des droits, transactions.
- **DAO** (`application.dao`) : interfaces dans `dao/impl/`, implémentations JDBC dans `dao/`.
- **Utilitaires** (`application.util`) : connexion, session, permissions, logs, PDF, emails, QR codes.
- **Exceptions** (`application.exception`) : `DAOException`, `DAOConfigException`.

Le contrôle d'accès est appliqué **en deux couches** : masquage des éléments dans l'interface
(`AccessControl.possede`) et vérification réelle côté service (`AccessControl.exiger`).

## Modèle de données

18 tables : `UTILISATEUR`, `ADMINISTRATEUR`, `PHARMACIEN`, `CLIENT`, `CATEGORIE`, `MEDICAMENT`,
`FOURNISSEUR`, `STOCK`, `MOUVEMENT`, `VENTE`, `DETAILVENTE`, `FACTURE`, `LOTRESERVATION`,
`RESERVATION`, `ORDONNANCE`, `JOURNALACTIVITE`, `PAIEMENT`, `TOKEN_REINITIALISATION`.

Une réservation regroupe plusieurs lignes de médicaments sous un numéro unique (`LOTRESERVATION`).
Chaque ligne conserve son propre statut (`En attente`, `Confirmée`, `Refusée`, `Vendue`, `Annulée`),
ce qui permet au pharmacien de valider ou refuser les médicaments séparément. Une ligne confirmée
conserve le prix unitaire figé et la date de validation (`RESERVATION.PRIXUNITAIRE`,
`RESERVATION.DATEVALIDATION`).

L'ordonnance est stockée centralement dans `ORDONNANCE.CONTENU` (`LONGBLOB`) et reliée à la
réservation par `RESERVATION.IDORD`. Le statut (`En attente`, `Validée`, `Refusée`) et le
pharmacien contrôleur sont conservés en base.

Les paiements sont suivis dans `PAIEMENT` avec un moyen (`WAVE`, `ORANGE_MONEY`, `CASH`), un statut
(`EN_ATTENTE`, `CONFIRME`, `ECHOUE`, `ANNULE`, `EXPIRE`), une référence unique et une facture
`FAC-R-xxxxx`. Les tokens de réinitialisation de mot de passe sont stockés **hachés** dans
`TOKEN_REINITIALISATION` (validité 30 minutes, usage unique).

Les comptes peuvent être suspendus sans être supprimés : `CLIENT.SUSPENDU` et
`PHARMACIEN.SUSPENDU`. L'héritage `UTILISATEUR` / `ADMINISTRATEUR` / `PHARMACIEN` / `CLIENT` est
implémenté par partage de clé primaire (`IDUTIL`). Des contraintes `CHECK` garantissent la cohérence
métier : prix de vente ≥ prix d'achat, date d'expiration > date de fabrication, seuil minimal > 0.

Le script complet de création se trouve dans [`database.sql`](database.sql). Pour une base
existante, appliquer les migrations du dossier [`smart_pharmacy_management/database/`](smart_pharmacy_management/database/) :

- `migration_facture_commande.sql` — prix figé et date de validation des réservations
- `migration_paiement.sql` — table `PAIEMENT`
- `migration_suspension_client.sql` — colonne `CLIENT.SUSPENDU`
- `migration_token_reinitialisation.sql` — table `TOKEN_REINITIALISATION`

Les anciennes migrations à la racine (`database_migration_image.sql`,
`database_migration_ordonnance.sql`, `database_migration_lot_reservation.sql`,
`database_migration_suspension.sql`) sont déjà intégrées dans `database.sql`.

Les images des médicaments sont stockées hors base, dans
`~/.smart_pharmacy/images/medicaments/` ; la colonne `MEDICAMENT.IMAGE` ne contient que le
nom du fichier. Les images sont redimensionnées à 600 px maximum et le catalogue affiche
`pictures/drugs.png` par défaut.

## Rôles et permissions

| Permission | Administrateur | Pharmacien | Client |
|---|:---:|:---:|:---:|
| Gérer les utilisateurs (pharmaciens, suspension) | ✅ | ❌ | ❌ |
| Superviser le système / journal d'activité | ✅ | ❌ | ❌ |
| Consulter le tableau de bord | ✅ | ✅ | ❌ |
| Consulter les statistiques | ✅ | ❌ | ❌ |
| Gérer le catalogue (médicaments, catégories) | ✅ | ✅ | ❌ |
| Gérer le stock | ✅ | ✅ | ❌ |
| Gérer les fournisseurs | ✅ | ✅ | ❌ |
| Enregistrer une vente | ❌ | ✅ | ❌ |
| Gérer les réservations et les ordonnances | ❌ | ✅ | ❌ |
| Gérer les clients (modification, historique) | ✅ | ✅ | ❌ |
| Suspendre un client | ✅ | ❌ | ❌ |
| Consulter les factures / ventes & commandes | ✅ | ✅ | ❌ |
| Encaisser un paiement en espèces | ✅ | ✅ | ❌ |
| Payer une commande (Wave, Orange Money, espèces) | ❌ | ❌ | ✅ |
| Télécharger une facture | ❌ | ❌ | ✅ |
| Gérer son profil | ❌ | ❌ | ✅ |
| Consulter l'historique (clients / ses achats) | ✅ | ✅ | ✅ |

## Prérequis

- **JDK 21** (ou supérieur)
- **MySQL 8** en service local
- Le SDK **JavaFX 21.0.11** est fourni dans `smart_pharmacy_management/lib/javafx-sdk-21.0.11/`
- Un IDE (IntelliJ IDEA, Eclipse, VS Code) ou le terminal
- Facultatif : un compte SMTP pour l'envoi réel des emails de réinitialisation

## Installation

Les commandes ci-dessous se lancent depuis la **racine du dépôt**.

### 1. Base de données

> **Attention :** `database.sql` commence par des `DROP TABLE` : il recrée complètement le schéma
> et efface les données existantes. Ne l'exécutez pas sur une base de production.

```bash
# Créer la base
mysql -u root -p -e "
  CREATE DATABASE IF NOT EXISTS smart_pharmacy_management
    CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;"

# Créer le schéma de base
mysql -u root -p smart_pharmacy_management < database.sql

# Appliquer les migrations récentes
mysql -u root -p smart_pharmacy_management < smart_pharmacy_management/database/migration_facture_commande.sql
mysql -u root -p smart_pharmacy_management < smart_pharmacy_management/database/migration_paiement.sql
mysql -u root -p smart_pharmacy_management < smart_pharmacy_management/database/migration_suspension_client.sql
mysql -u root -p smart_pharmacy_management < smart_pharmacy_management/database/migration_token_reinitialisation.sql

# Créer un utilisateur dédié (adaptez le mot de passe)
mysql -u root -p -e "
  CREATE USER IF NOT EXISTS 'smart_pharmacy_user'@'localhost'
    IDENTIFIED BY 'votre_mot_de_passe';
  GRANT ALL PRIVILEGES ON smart_pharmacy_management.*
    TO 'smart_pharmacy_user'@'localhost';
  FLUSH PRIVILEGES;"
```

### 2. Configuration

Créez `smart_pharmacy_management/src/dao.properties` (fichier ignoré par Git) :

```properties
db.driver = com.mysql.cj.jdbc.Driver
db.url = jdbc:mysql://localhost:3306/smart_pharmacy_management
db.user = smart_pharmacy_user
db.password = votre_mot_de_passe

pharmacie.nom=Tawfekh Pharmacie
pharmacie.adresse=Bambey city street 34
pharmacie.telephone=+221 77 546 60 70
```

Créez ensuite `smart_pharmacy_management/src/email.properties` pour activer l'envoi réel des
emails de réinitialisation :

```properties
smtp.host = smtp.gmail.com
smtp.port = 587
smtp.user = votre.adresse@gmail.com
smtp.password = mot_de_passe_application_gmail
smtp.from = votre.adresse@gmail.com
smtp.from.name = Tawfekh Pharmacie
smtp.enabled = true
```

> Pour Gmail, utilisez un **mot de passe d'application** (16 caractères), pas le mot de passe du
> compte. Les variables d'environnement `SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_PASSWORD`,
> `SMTP_FROM` et `SMTP_FROM_NAME` sont prioritaires sur le fichier.
>
> Si aucun identifiant SMTP n'est configuré, l'application passe en **mode simulation** : le code
> de réinitialisation est affiché dans une alerte JavaFX.
>
> Les fichiers `.properties` sont ignorés par Git. Ne versionnez jamais vos identifiants réels.

### 3. Compilation et exécution

Le projet étant modulaire, JavaFX, MySQL, Jakarta Mail et ZXing doivent être sur le
**module path** et le projet compilé avec `--module-path`.

**Avec IntelliJ IDEA**
Importer le dossier `smart_pharmacy_management`, sélectionner un SDK **JDK 21**, vérifier que les
jars de `lib/` et le SDK JavaFX sont ajoutés au module path, puis lancer `application.Main`.

**En ligne de commande**

```bash
cd smart_pharmacy_management

# Compiler
javac -d out \
  --module-path lib/javafx-sdk-21.0.11/lib:lib/mysql-connector-j-9.7.0.jar:lib/jakarta.mail-2.0.1.jar:lib/jakarta.activation-2.0.1.jar:lib/zxing-core-3.5.3.jar \
  --add-modules javafx.controls,javafx.fxml,javafx.graphics \
  $(find src -name "*.java")

# Copier les ressources dans le module compilé
cp -r src/ressources src/pictures out/
cp src/dao.properties out/
cp src/email.properties out/ 2>/dev/null || true

# Lancer
java -Dlog.verbose=true \
  --module-path out:lib/javafx-sdk-21.0.11/lib:lib/mysql-connector-j-9.7.0.jar:lib/jakarta.mail-2.0.1.jar:lib/jakarta.activation-2.0.1.jar:lib/zxing-core-3.5.3.jar \
  --add-modules javafx.controls,javafx.fxml,javafx.graphics \
  -m smart_pharmacy_management/application.Main
```

> `mysql-connector-j`, `jakarta.mail`, `jakarta.activation` et `zxing-core` doivent être sur le
> **module path** car `module-info.java` déclare `requires mysql.connector.j;`,
> `requires jakarta.mail;` et `requires com.google.zxing;`.
>
> Les ressources sont copiées dans `out/` car l'application est un **module nommé** :
> `Class.getResource()` cherche alors dans le module, pas dans `src/`.

**Créer un compte administrateur**

`database.sql` ne contient que le schéma. Générez un mot de passe haché avec :

```java
System.out.println(application.util.PasswordUtil.hacher("votre_mot_de_passe"));
```

puis insérez l'administrateur :

```sql
INSERT INTO UTILISATEUR (PRENOM, NOM, EMAIL, TELEPHONE, MOTDEPASS)
VALUES ('Admin', 'Système', 'admin@pharmacie.sn', '+221 77 000 00 00', '<hash_généré>');

INSERT INTO ADMINISTRATEUR (IDUTIL) VALUES (LAST_INSERT_ID());
```

Une fois connecté, l'administrateur peut créer les comptes pharmaciens depuis l'écran
**Utilisateurs**.

## Données de démonstration

Deux scripts facultatifs sont fournis dans `smart_pharmacy_management/database/` :

- [`seed_test_data.sql`](smart_pharmacy_management/database/seed_test_data.sql) — 100 clients,
  100 ventes et 100 lots de réservation, avec des cas variés (achats, réservations, factures,
  ordonnances, statuts mixtes, stocks faibles et ruptures)
- [`medicament_status_scenarios.sql`](smart_pharmacy_management/database/medicament_status_scenarios.sql) —
  scénarios de test pour les produits expirés, proches de l'expiration, en stock faible et en rupture

```bash
mysql -u root -p smart_pharmacy_management < smart_pharmacy_management/database/seed_test_data.sql
mysql -u root -p smart_pharmacy_management < smart_pharmacy_management/database/medicament_status_scenarios.sql
```

Compte client de démonstration après exécution de `seed_test_data.sql` :

```
Email       : test.client001@pharmacie.sn
Mot de passe: Client@123
```

> Ces scripts sont prévus pour une **base de test**. Ne les exécutez pas sur une base de production.

## Structure du projet

```
Java_project/
├── README.md
├── LICENSE
├── CAHIER_DE_CHARGE_SMART_PHARMACY.md
├── database.sql                      # Schéma MySQL de base
├── database_migration_*.sql          # Anciennes migrations (intégrées dans database.sql)
└── smart_pharmacy_management/
    ├── lib/                          # JavaFX SDK, MySQL, Jakarta Mail, ZXing
    ├── database/                     # Migrations récentes + données de test
    └── src/
        ├── dao.properties            # Configuration de la connexion (ignoré par Git)
        ├── email.properties          # Configuration SMTP (ignoré par Git)
        ├── module-info.java          # Module Java 21
        ├── application/
        │   ├── Main.java             # Point d'entrée
        │   ├── controller/           # 28 contrôleurs
        │   ├── dao/                  # 17 interfaces (impl/) + 17 implémentations JDBC
        │   ├── exception/            # DAOException, DAOConfigException
        │   ├── model/                # 33 classes métier
        │   ├── service/              # 22 services métier
        │   └── util/                 # 25 utilitaires (session, PDF, emails, QR codes…)
        ├── pictures/                 # Icônes, image par défaut et modèles 3D
        └── ressources/
            └── com/pharmacy/
                ├── css/              # 8 feuilles de style
                └── fxml/             # 28 vues FXML
```

## Sécurité

- Mots de passe stockés hachés en **SHA-256 avec sel aléatoire**, jamais en clair
- Comparaison des hachages en **temps constant** (`MessageDigest.isEqual`)
- Tokens de réinitialisation : 32 octets aléatoires, stockés **hachés**, valables **30 minutes**
  et à **usage unique**
- Contrôle d'accès à deux niveaux : interface + services
- Requêtes **préparées** (`PreparedStatement`) pour les accès aux données, donc protection contre
  l'injection SQL
- Journal d'activité : traçabilité des connexions, ventes, paiements et opérations sensibles
- Un client ou un pharmacien suspendu par l'administrateur ne peut plus se connecter
  (contrôle dans `AuthService`)
- Erreurs gérées via un `UncaughtExceptionHandler` global et un journal sur console

> Pour une mise en production, remplacer SHA-256 par **bcrypt**, **PBKDF2** ou **Argon2**,
> externaliser les identifiants de connexion (variables d'environnement) et supprimer les
> comptes de démonstration.

## Limites de la démonstration

- Les paiements **Wave** et **Orange Money** sont **simulés** : le QR code affiché n'effectue
  aucun paiement réel.
- Le paiement en espèces est confirmé manuellement par un professionnel (pharmacien ou administrateur).
- Le projet ne contient pas de suite de tests automatisés ; la validation est manuelle.
- Il n'y a pas de build Maven/Gradle : la compilation se fait avec `javac` ou l'IDE.
- L'envoi d'emails nécessite un serveur SMTP ; sinon le code de réinitialisation s'affiche
  dans une alerte de simulation.

## Licence

Ce projet est distribué sous licence **Apache License 2.0** — voir [LICENSE](LICENSE).

© 2026 Smart Pharmacy Management Contributors
