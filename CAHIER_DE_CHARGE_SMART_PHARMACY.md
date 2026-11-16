# CAHIER DE CHARGE
## Système de Gestion de Pharmacie "Smart Pharmacy Management"

**Version:** 1.0  
**Date:** Octobre 2026  
**Projet:** Application JavaFX de gestion de pharmacie  
**Réalisé par:** Équipe de développement Smart Pharmacy

---

## Table des matières

1. [Objectifs du projet](#1-objectifs-du-projet)
2. [Contexte et justification](#2-contexte-et-justification)
3. [Périmètre du projet](#3-périmètre-du-projet)
4. [Acteurs du système](#4-acteurs-du-système)
5. [Analyse fonctionnelle](#5-analyse-fonctionnelle)
6. [Analyse de la base de données](#6-analyse-de-la-base-de-données)
7. [Architecture technique](#7-architecture-technique)
8. [Spécifications non-fonctionnelles](#8-spécifications-non-fonctionnelles)
9. [Interface utilisateur](#9-interface-utilisateur)
10. [Sécurité](#10-sécurité)
11. [Règles de gestion](#11-règles-de-gestion)
12. [Données initiales](#12-données-initiales)
13. [Évolutions possibles](#13-évolutions-possibles)
14. [Conclusion](#14-conclusion)

---

## 1. Objectifs du projet

L'objectif du système **Smart Pharmacy Management** est de digitaliser et automatiser la gestion d'une pharmacie. Il vise à :

- **Gérer l'inventaire** : Suivi des médicaments, des stocks, des seuils d'alerte et des dates de péremption
- **Gérer les ventes** : Enregistrement des ventes, génération de factures, suivi des transactions
- **Gérer les utilisateurs** : Différenciation des rôles (Administrateur, Pharmacien, Client)
- **Gérer les fournisseurs** : Suivi des approvisionnements et relations fournisseurs
- **Assurer le suivi** : Journal d'activité, statistiques et tableaux de bord
- **Faciliter l'accès client** : Espace public, réservation de médicaments

---

## 2. Contexte et justification

Actuellement, la gestion manuelle d'une pharmacie présente plusieurs difficultés : erreurs dans le suivi des stocks, risques de rupture de stock, difficultés dans le suivi des ventes et de la facturation. Ce projet permet de remédier à ces problèmes en proposant une solution informatique centralisée, sécurisée et ergonomique.

---

## 3. Périmètre du projet

### Dans le périmètre
- Gestion des utilisateurs et authentification
- Gestion du catalogue de médicaments (catégories, fournisseurs)
- Gestion des stocks et mouvements
- Gestion des ventes et facturation
- Gestion des clients
- Gestion des réservations
- Tableau de bord et statistiques
- Journal d'activité
- Espace public pour consultation

### Hors du périmètre
- Gestion de la comptabilité complète
- Intégration avec la sécurité sociale
- Commande en ligne avec paiement électronique
- Gestion des ordonnances scannées

---

## 4. Acteurs du système

| Acteur | Description | Droits |
|---|---|---|
| **Visiteur** | Utilisateur non authentifié | Consultation de l'accueil public, accès aux informations générales |
| **Client** | Utilisateur enregistré avec profil client | Consultation, réservation de médicaments, consultation de son historique |
| **Pharmacien** | Personnel de la pharmacie | Gestion des ventes, gestion des stocks, consultation des médicaments, enregistrement des ventes |
| **Administrateur** | Responsable de la pharmacie | Tous les droits : gestion utilisateurs, stocks, ventes, fournisseurs, statistiques, journal d'activité |

---

## 5. Analyse fonctionnelle

### 5.1 Authentification et inscription

| Fonctionnalité | Description | Acteur |
|---|---|---|
| **Connexion** | Authentification par email/mot de passe | Tous les utilisateurs enregistrés |
| **Inscription** | Création d'un compte client | Visiteur |
| **Déconnexion** | Fermeture de session sécurisée | Tous les utilisateurs connectés |
| **Gestion de session** | Maintien de la session utilisateur active | Système |

### 5.2 Gestion des médicaments

| Fonctionnalité | Description | Acteur |
|---|---|---|
| **Catalogue** | Affichage de la liste des médicaments avec filtres | Tous |
| **Ajout de médicament** | Enregistrement d'un nouveau médicament avec ses caractéristiques | Administrateur, Pharmacien |
| **Modification** | Mise à jour des informations d'un médicament | Administrateur, Pharmacien |
| **Suppression** | Retrait d'un médicament du catalogue | Administrateur |
| **Détails** | Consultation détaillée (prix, fournisseur, catégorie, dates) | Tous |
| **Gestion par catégorie** | Classification des médicaments par catégorie | Administrateur |

### 5.3 Gestion des stocks

| Fonctionnalité | Description | Acteur |
|---|---|---|
| **Suivi du stock** | Visualisation des quantités disponibles par médicament | Administrateur, Pharmacien |
| **Mouvements de stock** | Traçabilité des entrées/sorties de stock | Administrateur, Pharmacien |
| **Alertes de stock** | Alerte automatique en cas de stock inférieur au seuil minimal | Administrateur, Pharmacien |
| **Gestion des seuils** | Configuration du seuil minimal par médicament | Administrateur |

### 5.4 Gestion des ventes

| Fonctionnalité | Description | Acteur |
|---|---|---|
| **Nouvelle vente** | Enregistrement d'une vente avec sélection client et médicaments | Pharmacien, Administrateur |
| **Panier de vente** | Ajout/suppression de lignes de vente | Pharmacien, Administrateur |
| **Calcul automatique** | Calcul du montant total par ligne et global | Système |
| **Vérification stock** | Contrôle de disponibilité avant validation | Système |
| **Historique des ventes** | Consultation des ventes par période/utilisateur | Administrateur, Pharmacien |
| **Détails d'une vente** | Visualisation des lignes de vente | Administrateur, Pharmacien |

### 5.5 Facturation

| Fonctionnalité | Description | Acteur |
|---|---|---|
| **Génération de facture** | Création automatique après validation de vente | Système |
| **Numérotation** | Attribution automatique d'un numéro de facture unique | Système |
| **Export PDF** | Génération d'un document PDF de la facture | Pharmacien, Administrateur |
| **Consultation** | Accès à la liste des factures | Administrateur, Pharmacien |

### 5.6 Gestion des clients

| Fonctionnalité | Description | Acteur |
|---|---|---|
| **Inscription client** | Création de compte client via formulaire public | Visiteur |
| **Liste clients** | Affichage de tous les clients enregistrés | Administrateur, Pharmacien |
| **Historique client** | Consultation de l'historique d'achats d'un client | Administrateur, Pharmacien |
| **Profil client** | Gestion des informations personnelles | Client |

### 5.7 Gestion des fournisseurs

| Fonctionnalité | Description | Acteur |
|---|---|---|
| **Ajout fournisseur** | Enregistrement d'un nouveau fournisseur | Administrateur |
| **Liste fournisseurs** | Affichage des fournisseurs avec leurs coordonnées | Administrateur |
| **Modification/Suppression** | Mise à jour ou retrait d'un fournisseur | Administrateur |
| **Association médicaments** | Lien entre médicaments et leurs fournisseurs | Administrateur |

### 5.8 Réservations

| Fonctionnalité | Description | Acteur |
|---|---|---|
| **Demande de réservation** | Réservation d'un médicament par un client | Client |
| **Gestion des réservations** | Traitement des demandes (en attente/validée/refusée) | Administrateur, Pharmacien |
| **Suivi** | Consultation du statut des réservations | Client |
| **Historique** | Liste complète des réservations | Administrateur, Pharmacien |

### 5.9 Administration et supervision

| Fonctionnalité | Description | Acteur |
|---|---|---|
| **Tableau de bord** | Vue synthétique (ventes, stocks, alertes) | Administrateur, Pharmacien |
| **Statistiques** | Graphiques et rapports sur les ventes, produits populaires | Administrateur |
| **Journal d'activité** | Traçabilité de toutes les actions utilisateurs | Administrateur |
| **Gestion des utilisateurs** | Création/modification/suppression d'utilisateurs | Administrateur |
| **Gestion des pharmaciens** | Ajout de nouveaux pharmaciens avec numéro d'ordre | Administrateur |
| **Gestion des administrateurs** | Supervision administrative | Administrateur |

---

## 6. Analyse de la base de données

### 6.1 Schéma conceptuel

La base de données `smart_pharmacy_management` est structurée autour des entités principales suivantes :

#### Entités d'authentification (héritage)
- **UTILISATEUR** (table mère) : Données communes à tous les utilisateurs
- **PHARMACIEN** : Spécialisation avec `NUMEROORDRE`, `DATEEMBAUCHE` (hérite de UTILISATEUR)
- **CLIENT** : Spécialisation avec `ADRESSE`, possède un `IDCL` unique (hérite de UTILISATEUR)
- **ADMINISTRATEUR** : Spécialisation avec `DATEDERNIERSUPERVISION` (hérite de UTILISATEUR)

#### Entités commerciales
- **CATEGORIE** : Classification des médicaments
- **FOURNISSEUR** : Informations sur les fournisseurs
- **MEDICAMENT** : Fiche produit avec prix achat/vente, dates, seuil, type de vente
- **STOCK** : Quantités disponibles par médicament
- **MOUVEMENT** : Historique des mouvements de stock (lié à STOCK)
- **VENTE** : En-tête de vente (lié à CLIENT et PHARMACIEN)
- **DETAILVENTE** : Lignes de vente avec quantité, prix unitaire, montant
- **FACTURE** : Facture générée à partir d'une vente

#### Entités annexes
- **RESERVATION** : Demandes de réservation client
- **JOURNALACTIVITE** : Traçabilité des actions

### 6.2 Dictionnaire de données

#### UTILISATEUR
| Champ | Type | Contraintes | Description |
|---|---|---|---|
| IDUTIL | INT AUTO_INCREMENT | PK, NOT NULL | Identifiant unique |
| PRENOM | LONGTEXT | - | Prénom de l'utilisateur |
| NOM | LONGTEXT | - | Nom de l'utilisateur |
| EMAIL | VARCHAR(100) | UNIQUE | Adresse email (identifiant de connexion) |
| TELEPHONE | LONGTEXT | - | Numéro de téléphone |
| MOTDEPASS | LONGTEXT | - | Mot de passe (haché) |

#### PHARMACIEN
| Champ | Type | Contraintes | Description |
|---|---|---|---|
| IDUTIL | INT | PK, FK vers UTILISATEUR(IDUTIL) | Identifiant hérité |
| NUMEROORDRE | VARCHAR(15) | - | Numéro d'ordre professionnel |
| DATEEMBAUCHE | DATE | - | Date d'embauche |

#### CLIENT
| Champ | Type | Contraintes | Description |
|---|---|---|---|
| IDUTIL | INT | FK vers UTILISATEUR(IDUTIL), UNIQUE | Identifiant hérité |
| IDCL | INT AUTO_INCREMENT | PK | Identifiant technique client |
| ADRESSE | LONGTEXT | - | Adresse du client |

#### ADMINISTRATEUR
| Champ | Type | Contraintes | Description |
|---|---|---|---|
| IDUTIL | INT | PK, FK vers UTILISATEUR(IDUTIL) | Identifiant hérité |
| DATEDERNIERSUPERVISION | TIMESTAMP | - | Date de dernière supervision |

#### CATEGORIE
| Champ | Type | Contraintes | Description |
|---|---|---|---|
| IDCAT | INT AUTO_INCREMENT | PK | Identifiant catégorie |
| NOM | LONGTEXT | - | Nom de la catégorie |

#### FOURNISSEUR
| Champ | Type | Contraintes | Description |
|---|---|---|---|
| INFOUR | INT AUTO_INCREMENT | PK | Identifiant fournisseur |
| NOMENTREPRISE | LONGTEXT | - | Nom de l'entreprise |
| NOMRESPONSABLE | LONGTEXT | - | Nom du responsable |
| TELEPHONE | LONGTEXT | - | Téléphone |
| ADRESSE | LONGTEXT | - | Adresse |
| EMAIL | VARCHAR(100) | UNIQUE | Email de contact |

#### MEDICAMENT
| Champ | Type | Contraintes | Description |
|---|---|---|---|
| IDMED | INT AUTO_INCREMENT | PK | Identifiant médicament |
| INFOUR | INT | FK vers FOURNISSEUR, NOT NULL | Fournisseur |
| IDCAT | INT | FK vers CATEGORIE, NOT NULL | Catégorie |
| NOM | LONGTEXT | - | Nom commercial du médicament |
| DESCRIPTION | LONGTEXT | - | Description/détails |
| PRIXACHAT | FLOAT | - | Prix d'achat unitaire |
| PRIXVENTE | FLOAT | CHECK(PRIXVENTE >= PRIXACHAT) | Prix de vente unitaire |
| SEUILMINIMAL | INT | CHECK(SEUILMINIMAL > 0) | Seuil d'alerte stock |
| DATEEXPIRATION | DATE | CHECK(DATEEXPIRATION > DATEFABRICATION) | Date d'expiration |
| DATEFABRICATION | DATE | - | Date de fabrication |
| TYPEVENTE | LONGTEXT | - | Type de vente (libre/ordonnance) |

#### STOCK
| Champ | Type | Contraintes | Description |
|---|---|---|---|
| IDSTOC | INT AUTO_INCREMENT | PK | Identifiant stock |
| IDMED | INT | FK vers MEDICAMENT, NOT NULL | Médicament concerné |
| QUANTIEDISPONIBLE | INT | - | Quantité en stock |

#### MOUVEMENT
| Champ | Type | Contraintes | Description |
|---|---|---|---|
| IDMOUV | INT AUTO_INCREMENT | PK | Identifiant mouvement |
| IDSTOC | INT | FK vers STOCK, NOT NULL | Stock concerné |
| TYPE | LONGTEXT | - | Type de mouvement (ENTREE/SORTIE) |
| QUANTITE | INT | - | Quantité mouvementée |
| DATEMOUV | DATE | - | Date du mouvement |

#### VENTE
| Champ | Type | Contraintes | Description |
|---|---|---|---|
| IDVENT | INT AUTO_INCREMENT | PK | Identifiant vente |
| IDCL | INT | FK vers CLIENT, NOT NULL | Client ayant acheté |
| IDUTIL | INT | FK vers PHARMACIEN, NOT NULL | Pharmacien ayant enregistré |
| DATEVENTE | TIMESTAMP | - | Date et heure de vente |
| MONTANTTOTAL | FLOAT | - | Montant total de la vente |

#### DETAILVENTE
| Champ | Type | Contraintes | Description |
|---|---|---|---|
| IDDET | INT AUTO_INCREMENT | PK | Identifiant détail |
| IDMED | INT | FK vers MEDICAMENT, NOT NULL | Médicament vendu |
| IDVENT | INT | FK vers VENTE, NOT NULL | Vente concernée |
| QUANTITE | INT | - | Quantité vendue |
| PRIXUNITAIRE | FLOAT | - | Prix unitaire au moment de vente |
| MONTANT | FLOAT | CHECK(MONTANT <= QUANTITE * PRIXUNITAIRE) | Montant ligne |

#### FACTURE
| Champ | Type | Contraintes | Description |
|---|---|---|---|
| IDFAC | INT AUTO_INCREMENT | PK | Identifiant facture |
| IDVENT | INT | FK vers VENTE | Vente associée |
| NUMERO | VARCHAR(15) | - | Numéro de facture unique |
| DATEFACTURE | TIMESTAMP | - | Date d'émission |
| MONNTANTTOTAL | FLOAT | - | Montant total facturé |

#### RESERVATION
| Champ | Type | Contraintes | Description |
|---|---|---|---|
| IDRES | INT AUTO_INCREMENT | PK | Identifiant réservation |
| IDMED | INT | FK vers MEDICAMENT, NOT NULL | Médicament réservé |
| IDCL | INT | FK vers CLIENT, NOT NULL | Client ayant réservé |
| DATERES | TIMESTAMP | - | Date de réservation |
| QUANTITE | INT | - | Quantité demandée |
| STATUT | LONGTEXT | - | Statut (EN_ATTENTE/VALIDEE/REFUSEE/TRAITEE) |

#### JOURNALACTIVITE
| Champ | Type | Contraintes | Description |
|---|---|---|---|
| IDJOURNAL | INT AUTO_INCREMENT | PK | Identifiant log |
| IDUTIL | INT | FK vers UTILISATEUR, NOT NULL | Utilisateur ayant agi |
| ACTION | LONGTEXT | - | Description de l'action |
| DATEHEURE | TIMESTAMP | - | Date et heure de l'action |

### 6.3 Relations principales

- **UTILISATEUR ← PHARMACIEN/CLIENT/ADMINISTRATEUR** : Héritage par spécialisation (1:1)
- **FOURNISSEUR 1:N MEDICAMENT** : Un fournisseur fournit plusieurs médicaments
- **CATEGORIE 1:N MEDICAMENT** : Une catégorie contient plusieurs médicaments
- **MEDICAMENT 1:1 STOCK** : Chaque médicament possède un stock
- **STOCK 1:N MOUVEMENT** : Traçabilité des mouvements
- **CLIENT 1:N VENTE** : Un client peut effectuer plusieurs ventes
- **PHARMACIEN 1:N VENTE** : Un pharmacien enregistre plusieurs ventes
- **VENTE 1:N DETAILVENTE** : Une vente contient plusieurs lignes
- **VENTE 1:1 FACTURE** : Une vente génère une facture
- **CLIENT 1:N RESERVATION** : Un client peut faire plusieurs réservations
- **MEDICAMENT 1:N RESERVATION** : Un médicament peut être réservé plusieurs fois
- **UTILISATEUR 1:N JOURNALACTIVITE** : Traçabilité des actions

---

## 7. Architecture technique

### 7.1 Technologies utilisées

| Composant | Technologie | Version/Utilisation |
|---|---|---|
| **Langage** | Java | Programmation orientée objet |
| **Interface graphique** | JavaFX | Framework GUI moderne |
| **Base de données** | MySQL | Système de gestion de base de données relationnelle |
| **Connecteur** | MySQL Connector/J | Connexion JDBC |
| **Build** | Eclipse/IntelliJ | Environnement de développement |
| **Module système** | Java Platform Module System (JPMS) | Gestion des modules (`module-info.java`) |

### 7.2 Structure du projet

```
smart_pharmacy_management/
├── src/
│   ├── application/
│   │   ├── Main.java                    # Point d'entrée
│   │   ├── controller/                 # Contrôleurs MVC (JavaFX FXML)
│   │   ├── dao/                        # Couche d'accès aux données
│   │   ├── model/                      # Entités métier
│   │   ├── service/                    # Logique métier
│   │   └── util/                       # Classes utilitaires
│   ├── dao.properties                  # Configuration BDD
│   └── module-info.java               # Configuration modules
├── lib/                               # Bibliothèques (JavaFX, MySQL Connector)
└── bin/                               # Fichiers compilés
```

### 7.3 Architecture MVC + DAO

Le projet suit une architecture en couches claire :

#### Couche Modèle (`application.model`)
Contient les classes entités représentant les tables de la base de données :
- Classes avec héritage pour les utilisateurs (`Utilisateur` abstrait, `Pharmacien`, `Client`, `Administrateur`)
- Entités métier (`Medicament`, `Vente`, `Facture`, etc.)
- Classes DTO pour l'affichage (`VenteJournaliere`, `ProduitVendu`, `ResumeDemandesClient`)

#### Couche DAO (`application.dao`)
Assure l'accès aux données avec pattern DAO :
- Interfaces et implémentations pour chaque entité
- Requêtes SQL paramétrées
- Gestion des relations entre entités
- Exemples : `MedicamentDAOImp`, `VenteDAOImp`, `UtilisateurDAOImp`, etc.

#### Couche Service (`application.service`)
Contient la logique métier :
- Validation des données
- Règles de gestion
- Coordination entre DAO
- Exemples : `AuthService`, `VenteService`, `StockService`, `AlerteService`

#### Couche Contrôleur (`application.controller`)
Gère l'interaction avec l'interface utilisateur (JavaFX) :
- Liaison entre vues FXML et modèles
- Traitement des événements
- Navigation entre écrans
- Contrôleurs pour chaque fonctionnalité

#### Couche Utilitaire (`application.util`)
Outils transversaux :
- `DatabaseConnection` : Gestion de la connexion JDBC
- `PasswordUtil` : Hachage des mots de passe
- `SessionManager` : Gestion de session utilisateur
- `AccessControl`/`Permission` : Contrôle d'accès basé sur les rôles
- `SceneUtil` : Navigation entre scènes JavaFX
- `AlertUtil` : Affichage d'alertes
- `FacturePdfUtil` : Génération de PDF
- `Log` : Journalisation
- `PharmacyConfig` : Configuration pharmacie

### 7.4 Configuration

**Fichier `dao.properties` :**
```properties
db.driver = com.mysql.cj.jdbc.Driver
db.url = jdbc:mysql://localhost:3306/smart_pharmacy_management
db.user = smart_pharmacy_user
db.password = password@3
pharmacie.nom=Bambey Pharmacy Student
pharmacie.adresse=Bambey city street 34
pharmacie.telephone=+221 77 546 60 70
```

---

## 8. Spécifications non-fonctionnelles

### 8.1 Ergonomie et utilisabilité
- **Interface intuitive** : Navigation claire avec menu latéral/layout principal
- **Responsive** : Adaptation aux différentes tailles d'écran
- **Messages explicites** : Alertes et confirmations pour les actions importantes
- **Cohérence** : Design uniforme dans toute l'application

### 8.2 Performance
- **Requêtes optimisées** : Utilisation de requêtes SQL efficaces
- **Chargement** : Affichage rapide des listes et tableaux
- **Gestion mémoire** : Fermeture appropriée des connexions

### 8.3 Fiabilité
- **Intégrité référentielle** : Clés étrangères avec contraintes
- **Vérification stock** : Empêche la vente de produits en rupture
- **Cohérence des données** : Contraintes CHECK dans la base de données
- **Traçabilité** : Journal d'activité complet

### 8.4 Sécurité
- **Authentification obligatoire** : Accès contrôlé par rôle
- **Hachage des mots de passe** : Utilisation de `PasswordUtil`
- **Contrôle d'accès** : Vérification des permissions par fonctionnalité
- **Gestion de session** : Protection contre accès non autorisé
- **Requêtes paramétrées** : Prévention des injections SQL

### 8.5 Maintenabilité
- **Architecture modulaire** : Séparation claire des responsabilités
- **Code structuré** : Respect du pattern MVC/DAO
- **Extensibilité** : Facile d'ajouter de nouvelles fonctionnalités
- **Documentation** : Code commenté selon les besoins

### 8.6 Portabilité
- **Multi-plateforme** : Java permet l'exécution sur Windows, Linux, macOS
- **Base de données** : MySQL compatible multiplateforme

---

## 9. Interface utilisateur

### 9.1 Écrans publics
- **Accueil public** (`public_home.fxml`) : Page d'accueil avec présentation
- **Connexion** (`login.fxml`) : Formulaire d'authentification
- **Inscription** (`register.fxml`) : Formulaire d'inscription client

### 9.2 Espace Administrateur/Pharmacien (Layout principal)
Le `MainLayoutController` gère un layout commun avec menu de navigation :
- **Tableau de bord** (`dashboard.fxml`) : Vue d'ensemble
- **Médicaments** (`medicament.fxml`) : Gestion du catalogue
- **Catégories** (`categorie.fxml`) : Gestion des catégories
- **Fournisseurs** (`fournisseur.fxml`) : Gestion des fournisseurs
- **Stocks** (`stock.fxml`) : Gestion des stocks et alertes
- **Ventes** (`vente.fxml`) : Point de vente
- **Factures** (`facture.fxml`) : Liste des factures
- **Clients** (`client.fxml`) : Gestion des clients
- **Réservations** (`historique.fxml` / réservations) : Gestion des réservations
- **Utilisateurs** (`utilisateur.fxml`) : Gestion des utilisateurs (Admin uniquement)
- **Statistiques** (`statistique.fxml`) : Rapports et graphiques (Admin principalement)
- **Journal d'activité** : Traçabilité (Admin uniquement)

### 9.3 Formulaires
- **Formulaire médicament** (`medicament_form.fxml`) : Ajout/modification médicament
- **Formulaire fournisseur** (`fournisseur_form.fxml`) : Ajout/modification fournisseur
- **Formulaire pharmacien** (`pharmacien_form.fxml`) : Ajout pharmacien
- **Formulaire client historique** (`client_historique.fxml`) : Détails client

### 9.4 Éléments visuels
- **Icônes** : Logo de l'application (`/pictures/logo.png`)
- **Thématisation** : Interface cohérente
- **Tableaux dynamiques** : Affichage des données avec tris/filtres
- **Formulaires validés** : Contrôle des saisies

---

## 10. Sécurité

### 10.1 Authentification
- Connexion par email et mot de passe
- Mot de passe stocké sous forme hachée (via `PasswordUtil`)
- Session unique par utilisateur (`SessionManager`)
- Redirection vers l'accueil en cas de non-authentification

### 10.2 Autorisation
- **Contrôle par rôle** : Vérification du type d'utilisateur
- **Permissions granulaires** : `Permission` et `AccessControl` pour restreindre l'accès
- **Menus adaptés** : Affichage conditionnel selon le rôle
- **Actions restreintes** : Interdiction selon les droits

### 10.3 Protection des données
- **Requêtes préparées** : Utilisation de `PreparedStatement` dans les DAO
- **Validation** : Contrôles côté application
- **Journalisation** : Enregistrement de toutes les actions sensibles dans `JOURNALACTIVITE`
- **Contraintes BD** : Intégrité garantie par le schéma

### 10.4 Gestion des sessions
- `SessionManager` conserve l'utilisateur connecté
- Déconnexion explicite
- Vérification à chaque accès aux pages protégées

---

## 11. Règles de gestion

### RG01 - Utilisateurs
- Un utilisateur est identifié de manière unique par son email
- Un utilisateur ne peut avoir qu'un seul rôle (Pharmacien, Client ou Administrateur)
- L'héritage est strict : chaque spécialisation référence obligatoirement un `UTILISATEUR`

### RG02 - Médicaments
- Un médicament doit obligatoirement appartenir à une catégorie et avoir un fournisseur
- Le prix de vente doit être supérieur ou égal au prix d'achat
- La date d'expiration doit être postérieure à la date de fabrication
- Le seuil minimal doit être strictement positif
- Un médicament ne peut pas être vendu s'il n'existe pas en stock

### RG03 - Stocks
- Chaque médicament possède un enregistrement de stock unique
- Un mouvement de stock est obligatoirement lié à un stock existant
- Les alertes sont déclenchées lorsque `QUANTIEDISPONIBLE <= SEUILMINIMAL`
- Toute sortie de stock doit être justifiée par une vente ou un mouvement

### RG04 - Ventes
- Une vente doit obligatoirement être effectuée par un pharmacien et concerner un client
- Une vente doit contenir au moins une ligne de détail
- La vérification de disponibilité est obligatoire avant validation
- Le montant total est calculé automatiquement
- Une facture est générée systématiquement après une vente réussie
- Dans `DETAILVENTE`, le montant doit respecter `MONTANT <= QUANTITE * PRIXUNITAIRE`

### RG05 - Factures
- Chaque facture possède un numéro unique
- Une facture est obligatoirement rattachée à une vente
- La date de facture est enregistrée automatiquement

### RG06 - Réservations
- Une réservation est faite par un client pour un médicament donné
- Le statut par défaut est généralement "EN_ATTENTE"
- Seul le personnel autorisé peut modifier le statut d'une réservation
- La quantité réservée doit être disponible ou gérée selon le traitement

### RG07 - Journal d'activité
- Toute action importante doit être tracée
- Chaque entrée référence obligatoirement un utilisateur
- La date et l'heure sont enregistrées automatiquement avec horodatage

---

## 12. Données initiales

D'après le fichier `dao.properties`, la configuration indique :
- **Base de données** : `smart_pharmacy_management`
- **Utilisateur BDD** : `smart_pharmacy_user`
- **Pharmacie** : `Bambey Pharmacy Student`
- **Adresse** : `Bambey city street 34`
- **Téléphone** : `+221 77 546 60 70`

Le script SQL (`database.sql`) crée l'intégralité du schéma avec toutes les tables, contraintes et relations.

---

## 13. Évolutions possibles

| Évolution | Priorité | Description |
|---|---|---|
| **Gestion des ordonnances** | Moyenne | Ajout de la gestion et numérisation des ordonnances médicales |
| **Notifications SMS/Email** | Moyenne | Alertes automatiques pour ruptures de stock, péremptions proches |
| **Rapports avancés** | Moyenne | Export Excel/PDF des statistiques, bilan mensuel/annuel |
| **Gestion des promotions** | Basse | Système de remises et promotions sur certains produits |
| **Multi-magasins** | Basse | Extension pour gérer plusieurs points de vente |
| **Application mobile** | Basse | Version mobile pour clients et pharmacien |
| **Intégration caisse** | Basse | Connexion avec lecteur de code-barres et tiroir-caisse |

---

## 14. Conclusion

Le système **Smart Pharmacy Management** est une solution complète et bien structurée pour la gestion d'une pharmacie. L'architecture MVC/DAO adoptée garantit une bonne séparation des responsabilités, facilitant ainsi la maintenance et l'évolution future.

Les points forts du projet sont :
- **Modélisation robuste** : Schéma relationnel bien pensé avec héritage et contraintes d'intégrité
- **Sécurité intégrée** : Authentification, autorisation par rôle, journalisation
- **Automatisation** : Génération automatique de factures, calculs, alertes
- **Traçabilité complète** : Journal d'activité, historique des ventes et mouvements
- **Interface ergonomique** : Application JavaFX claire et intuitive

Ce cahier de charge reflète fidèlement l'état actuel du projet tel qu'implémenté dans le code source et la base de données.
