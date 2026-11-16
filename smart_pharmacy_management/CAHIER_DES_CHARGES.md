# CAHIER DES CHARGES — Smart Pharmacy Management

**Projet :** Gestion intelligente de pharmacie  
**Nom d'usage :** Tawfekh Pharmacie / Smart Pharmacy Management  
**Langage :** Java 21, JavaFX 21, FXML  
**Base de données :** MySQL (InnoDB)  
**Architecture :** MVC — couche `controller` (JavaFX), `service` (métier), `dao` (accès données), `model` (entités), `util` (transverse)  
**Sécurité :** `AccessControl` + enum `Permission` (contrôle d'accès rôle/permission), `SessionManager`, hachage de mots de passe, tokens de réinitialisation, journal d'activité  
**Objectif :** Produire le cahier des charges fonctionnel et technique permettant de générer les diagrammes UML (classes, cas d'utilisation, séquences, activités, composants, déploiement).

---

## 1. Présentation du système

Smart Pharmacy Management est une application de bureau JavaFX destinée à une officine. Elle permet aux pharmaciens et administrateurs de gérer le catalogue de médicaments, le stock, les ventes au comptoir et par commande, les factures, les paiements, les réservations de clients, les ordonnances, les fournisseurs, les utilisateurs et les droits d'accès, ainsi que le suivi statistique de l'activité.

Un site/public home permet aux clients de consulter le catalogue public et de passer des réservations rapides.

---

## 2. Acteurs du système

| Acteur | Description | Rôle principal |
|--------|-------------|----------------|
| **Administrateur** | Gère le système, les utilisateurs, les fournisseurs, les statistiques et la supervision | `ADMINISTRATEUR` |
| **Pharmacien** | Gère le catalogue, le stock, les ventes, les factures, les ordonnances, les réservations, les paiements | `PHARMACIEN` |
| **Client** | Consulte son profil, son historique, passe des réservations et achats rapides | `CLIENT` |
| **Visiteur public** | Consulte le catalogue public sans compte | sans authentification |

---

## 3. Périmètre fonctionnel

### 3.1 Authentification et sécurité
- Connexion / déconnexion des utilisateurs (pharmacien, administrateur, client)
- Inscription des clients (création de compte)
- Mot de passe oublié : demande de réinitialisation par email avec token à usage limité et expiration
- Gestion de session (`SessionManager`) : utilisateur connecté courant
- Contrôle d'accès granulaire via `AccessControl` et l'enum `Permission` (22 permissions) : ex. `GERER_UTILISATEURS`, `ENREGISTRER_VENTE`, `GERER_STOCK`, `GERER_ORDONNANCE`, `PAYER_COMMANDE`, `ENCAISSER_PAIEMENT`, etc.
- Hachage des mots de passe (`PasswordUtil`), envoi d'emails (`EmailService` / `SmtpEmailService`)
- Journal d'activité (`JournalActivite`) : traçabilité des actions (qui, quoi, quand)
- Suspension/réactivation des clients et des pharmaciens

### 3.2 Référentiels
- **Utilisateur** : identité, email, téléphone, mot de passe, rôle abstrait
- **Pharmacien** : hérite de Utilisateur, numéro d'ordre, date d'embauche, état suspendu
- **Client** : hérite de Utilisateur, adresse, état suspendu
- **Medicament** : nom, description, prix d'achat, prix de vente, seuil minimal d'alerte, dates fabrication/expiration, type de vente (Libre / Ordonnance), image, catégorie, fournisseur
- **Categorie** : nom de catégorie de médicament
- **Fournisseur** : nom, contact, adresse
- **InfoPharmacie** : identité de l'officine (nom, adresse, téléphone, email)

### 3.3 Catalogue et stock
- Consultation du catalogue de médicaments (recherche, filtres par catégorie, disponibilité)
- Gestion CRUD des médicaments, catégories et fournisseurs
- Gestion du stock : entrées (achats fournisseur), sorties (ventes), mouvements (`Mouvement`, `LigneStock`, `JournalEntree`)
- Alertes de stock bas (seuil minimal) et alertes d'expiration prochaine (`AlerteService`, `ProduitAlerte`, `ResumeStock`)
- Achats fournisseurs (`AchatsController`)

### 3.4 Ventes et facturation
- Vente au comptoir : sélection de médicaments, quantités, calcul du total HT/TTC, remises (`Vente`, `DetailVente`, `PanierClient`)
- Vente issue d'une commande / réservation (`issueCommande`)
- Facturation : création de facture liée à une vente, numéro de facture, édition/modification, téléchargement PDF (`FacturePdfUtil`), QR Code (`QrCodeUtil`)
- Paiement : moyen (espèces, carte, mobile money, virement), statut, référence, date d'expiration, date de confirmation (`Paiement`, lien vers lot de réservation et vente)

### 3.5 Réservations (commandes clients)
- Un client passe une réservation de médicament(s) avec quantité
- Chaque réservation appartient à un lot (`ReservationGroupe`, `idLot`) avec numéro `R-#####`
- Statuts : `En attente` → `Confirmée` / `Refusée` / `Vendue` / `Annulée`
- Expiration automatique des réservations non traitées après un délai (ex. 3 h) (`DelaiReservation`, `ExpirationReservations`)
- Lien optionnel avec une ordonnance (`idOrdonnance`)
- Suivi des demandes client (`ResumeDemandesClient`, `SuiviDemandes`)

### 3.6 Ordonnances
- Un client téléverse une ordonnance (fichier : nom, type MIME, taille, contenu binaire)
- Statut : `En attente` → `Validée` / `Refusée` (contrôle par un pharmacien, `idPharmacien`, `dateControle`)
- Une ordonnance validée peut générer des réservations (`OrdonnanceService`, `SuiviOrdonnances`, `OrdonnancePharmacienController`)

### 3.7 Clients et profils
- Gestion des fiches clients (création, modification, suspension)
- Historique des achats et réservations d'un client (`ClientHistoriqueController`, `ProfilClientController`)
- Consultation rapide (`ClientRapideController`)

### 3.8 Statistiques et reporting
- Tableau de bord (`DashboardController`) : indicateurs de ventes, stock, alertes
- Statistiques par période (`StatistiqueController`, `PeriodeStatistique`, `ResumeVentes`, `IndicateursVentes`, `RepartitionVente`, `VenteJournaliere`)
- Export CSV (`CsvUtil`)

### 3.9 Interface utilisateur
- Coque applicative : `MainLayoutController` avec barre latérale de navigation et topbar
- Écrans publics : `PublicHomeController` (catalogue public), `LoginController`, `RegisterController`, `MotDePasseOublieController`, `NouveauMotDePasseController`
- Écrans métier : vente, facture, stock, médicament, fournisseur, client, pharmacien, utilisateur, réservation, ordonnance, journal d'activité, statistique, profil

---

## 4. Règles de gestion métier

1. **Authentification** : seul un utilisateur actif et non suspendu peut se connecter.
2. **Autorisation** : chaque action métier nécessite la `Permission` correspondante détenue par le rôle de l'utilisateur connecté.
3. **Vente** : une vente comporte une ou plusieurs lignes (`DetailVente`); le total est la somme des montants de lignes; une vente peut être issue d'une commande.
4. **Facture** : une facture est liée à une vente unique; elle peut être éditée une seule fois (`editee`, `dateEdition`).
5. **Paiement** : un paiement est lié à un lot de réservation unique (`UNQ_PAIEMENT_LOT`) et/ou à une vente; référence unique.
6. **Réservation** : statut initial `En attente`; seule une réservation `Confirmée` peut passer en `Vendue`; expiration auto après délai configuré.
7. **Ordonnance** : un médicament de type `Ordonnance` ne peut être délivré que sur ordonnance validée.
8. **Stock** : une vente décrémente le stock; un achat fournisseur l'incrémente; alerte si quantité <= seuil minimal.
9. **Client suspendu** : ne peut pas passer de nouvelle réservation/vente.
10. **Traçabilité** : toute action significative est journalisée (`JournalActivite`).

---

## 5. Modèle de données (entités et relations)

Ce modèle sert directement à construire le **diagramme de classes UML**.

### Entités principales

| Entité | Attributs clés | Relations |
|--------|---------------|-----------|
| **Utilisateur** (abstrait) | idUser, prenom, nom, motDePasse, email, telephone | 1 Utilisateur = 1 Pharmacien OU 1 Client OU 1 Administrateur (héritage) |
| **Pharmacien** | idPharmacien, numeroOrdre, dateDEmbauche, suspendu | hérite Utilisateur; 1 pharmacien contrôle N ordonnances; encaisse N paiements |
| **Client** | idClient, adresse, suspendu | hérite Utilisateur; passe N réservations; réalise N ventes; téléverse N ordonnances |
| **Administrateur** | — | hérite Utilisateur |
| **Medicament** | idMedicament, nom, description, prixAchat, prixVente, seuilMinimal, dateExpiration, dateFabrication, typeVente, image | N:1 Categorie; N:1 Fournisseur; 1:N DetailVente; 1:N Reservation |
| **Categorie** | id, nom | 1:N Medicament |
| **Fournisseur** | id, nom, contact, adresse | 1:N Medicament; 1:N Achats |
| **Vente** | idVente, dateVente, montantTotal, issueCommande | N:1 Client; N:1 Pharmacien; 1:N DetailVente; 1:1 Facture |
| **DetailVente** | id, idVente, idMedicament, quantite, prixUnitaire, montant | N:1 Vente; N:1 Medicament |
| **Facture** | idFacture, idVente, numero, dateFacture, montantTotal, editee, dateEdition | 1:1 Vente |
| **Paiement** | idPaiement, idLot, idClient, numeroFacture, montant, moyen, statut, reference, dates, idPharmacien, idVente | N:1 Client; N:1 Pharmacien; N:1 Vente; N:1 LotReservation |
| **Reservation** | idReservation, idLot, dateReservation, quantite, statut, idOrdonnance, prixUnitaire, dateValidation | N:1 Client; N:1 Medicament; N:1 (optionnel) Ordonnance; N:1 LotReservation |
| **ReservationGroupe (Lot)** | idLot, dateCreation, statutLot | 1:N Reservation; 1:N Paiement |
| **Ordonnance** | idOrdonnance, idClient, nomOriginal, typeMime, taille, contenu, dateUpload, statut, idPharmacien, dateControle | N:1 Client; N:1 Pharmacien; 1:N Reservation |
| **Stock / Mouvement / LigneStock / JournalEntree** | quantite, date, type mouvement | liés à Medicament |
| **Alerte / ProduitAlerte / ResumeStock** | seuil, type alerte | liés à Medicament/Stock |
| **JournalActivite** | id, idUtilisateur, action, date, details | N:1 Utilisateur |
| **TokenReinitialisation** | id, email, token, dateExpiration, utilisé | réinitialisation mot de passe |
| **InfoPharmacie** | nom, adresse, telephone, email | instance unique |

### Multiplicités retenues pour le diagramme de classes
- Utilisateur 1 — * Pharmacien / Client / Administrateur (spécialisation, disjoint)
- Pharmacien 1 — * Ordonnance (contrôle)
- Pharmacien 1 — * Paiement (encaissement)
- Client 1 — * Vente
- Client 1 — * Reservation
- Client 1 — * Ordonnance
- Vente 1 — * DetailVente
- Vente 1 — 1 Facture
- Vente 1 — * Paiement
- Medicament 1 — * DetailVente
- Medicament 1 — * Reservation
- Medicament 1 — * Mouvement / LigneStock
- Categorie 1 — * Medicament
- Fournisseur 1 — * Medicament
- ReservationGroupe 1 — * Reservation
- ReservationGroupe 1 — * Paiement
- Ordonnance 1 — * Reservation

---

## 6. Cas d'utilisation (diagramme UC)

**Acteur Administrateur :**
- Gérer les utilisateurs (créer, modifier, suspendre, réactiver)
- Gérer les fournisseurs
- Consulter le journal d'activité
- Consulter les statistiques et le dashboard
- Superviser le système

**Acteur Pharmacien :**
- Se connecter / se déconnecter
- Gérer le catalogue (médicaments, catégories)
- Gérer le stock (entrées, sorties, alertes)
- Enregistrer une vente au comptoir
- Créer et éditer une facture
- Télécharger une facture (PDF)
- Gérer les réservations (confirmer, refuser, marquer vendue, annuler)
- Contrôler les ordonnances (valider, refuser)
- Encaisser un paiement
- Consulter l'historique client
- Gérer son profil

**Acteur Client :**
- S'inscrire
- Se connecter / se déconnecter / mot de passe oublié
- Consulter le catalogue public
- Passer une réservation rapide
- Consulter son profil et son historique
- Téléverser une ordonnance

**Acteur Visiteur public :**
- Consulter le catalogue public de médicaments

---

## 7. Flux clés (diagrammes de séquences / activités à dériver)

1. **Connexion utilisateur** : saisie identifiants → `AuthService` vérifie → `SessionManager` stocke la session → redirection selon rôle.
2. **Vente au comptoir** : pharmacien ajoute médicaments au panier → calcul total → création `Vente` + `DetailVente` → décrément stock → option création `Facture`.
3. **Réservation client** : client choisit médicament + quantité → création `Reservation` (statut En attente, lot) → pharmacien confirme/refuse → si confirmée et payée → passage en Vendue + création vente.
4. **Ordonnance** : client téléverse fichier → `Ordonnance` statut En attente → pharmacien valide/refuse → réservations liées autorisées si Validée.
5. **Réinitialisation de mot de passe** : demande → génération token (`TokenUtil`, `TokenReinitialisation`) → envoi email → validation token → nouveau mot de passe.
6. **Alerte stock** : `AlerteService` scanne stock <= seuil minimal et expirations proches → notifications.

---

## 8. Contraintes techniques

- **Runtime :** Java 21, JavaFX 21 (modules), MySQL 8 via `mysql-connector-j-9.7.0.jar`
- **Persistence :** JDBC, pattern DAO (interfaces dans `dao/impl`, implémentations `*DAOImp`), `DatabaseConnection` centralisée, properties `dao.properties`
- **UI :** FXML + contrôleurs JavaFX, `SceneUtil` pour navigation, CSS externe
- **Sécurité :** mot de passe haché, `AccessControl`/`Permission`, tokens à expiration, journal d'activité
- **Édition documents :** génération PDF de facture (`FacturePdfUtil`), QR Code (`QrCodeUtil`), export CSV (`CsvUtil`)
- **Email :** SMTP (`SmtpEmailService`, `EmailService`, `email.properties`)
- **Packaging :** module-info.java, ressources FXML sous `src/ressources/com/pharmacy/fxml`, bibliothèques dans `lib/`
- **Base de données :** migrations SQL dans `database/` (`migration_*.sql`), jeu de test `seed_test_data.sql`

---

## 9. Exigences non fonctionnelles

- **Sécurité :** pas de mot de passe en clair, contrôle d'accès par permission, traçabilité journalisée
- **Intégrité :** contraintes de clé étrangère InnoDB, unicité (référence paiement, numéro facture, lot)
- **Performance :** chargement paginé des listes, recherche indexée
- **Maintenabilité :** séparation MVC, services métiers indépendants de l'UI, DAO centralisé
- **Portabilité :** application desktop Java, lancement via `Main`

---

## 10. Livrables attendus pour les diagrammes UML

À partir de ce cahier des charges, produire :

1. **Diagramme de classes** : entités de la section 5 avec attributs, types, visibilités, méthodes clés, relations et multiplicités, héritage Utilisateur.
2. **Diagramme de cas d'utilisation** : acteurs section 2 et cas d'usage section 6.
3. **Diagramme de séquences** : flux section 7 (connexion, vente, réservation, ordonnance, réinitialisation MDM, alerte stock).
4. **Diagramme d'activités** : cycle de vie d'une réservation et d'une ordonnance (statuts).
5. **Diagramme de composants** : couches controller/service/dao/model/util + JavaFX + JDBC/MySQL + librairies tiers.
6. **Diagramme de déploiement** : poste client JavaFX + serveur MySQL + serveur SMTP.

---

*Document généré à partir de l'analyse du code source existant (modèles, DAO, services, contrôleurs, migrations SQL et jeu de test).*