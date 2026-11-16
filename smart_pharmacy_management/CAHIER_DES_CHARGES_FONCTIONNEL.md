[[COVER]]

[[PAGEBREAK]]

::: {custom-style="Front Title"}
Historique des révisions
:::

**Objet du document.** Ce cahier des charges fonctionnel décrit le système **Smart Pharmacy Management**, application de bureau de gestion d'officine pharmaceutique. Il constitue le document de référence pour la validation du périmètre, la conception UML, le développement et la recette.

| Version | Date | Auteur | Nature de la modification |
|---|---|---|---|
| 0.1 | 10 novembre 2026 | Équipe projet | Analyse du code source et inventaire des fonctionnalités |
| 0.9 | 13 novembre 2026 | Équipe projet | Rédaction des chapitres, production des 28 diagrammes, relecture |
| 1.0 | 14 novembre 2026 | Équipe projet | Version de livraison, annexes PlantUML et index |

**Périmètre de la version.** La version 1.0 couvre l'espace public, l'espace client, l'espace pharmacien et l'espace administrateur, ainsi que le socle d'authentification, de stock, de ventes, de commandes, d'ordonnances, de paiements, de facturation, de statistiques et de journalisation.

**Conventions de lecture.** Les besoins fonctionnels sont numérotés `BF-01` à `BF-53`, les règles de gestion `RG-01` à `RG-75`, les exigences non fonctionnelles `ENF-01` à `ENF-22`, les contraintes `CON-01` à `CON-12` et les limites `LIM-01` à `LIM-12`. Les figures sont numérotées de 1 à 28 et les tableaux de 1 à 22. Les sources PlantUML complètes figurent en annexe B.

**Confidentialité.** Le document ne reproduit aucun identifiant de connexion, aucune adresse de serveur de messagerie et aucun mot de passe. Les fichiers `dao.properties` et `email.properties` doivent être protégés et ne pas être diffusés avec le code source.

[[SECTION_BODY]]

::: {custom-style="TOC Title"}
Sommaire
:::

[[TOC]]


# 1. Contexte et présentation du projet

## 1.1 Contexte

La gestion quotidienne d'une officine pharmaceutique repose sur de nombreuses opérations interdépendantes : tenue du catalogue, suivi des quantités disponibles, contrôle des dates de péremption, enregistrement des ventes, délivrance de médicaments soumis à ordonnance, gestion des commandes passées à l'avance par les clients, encaissement et facturation. Lorsque ces opérations sont réparties entre des registres papier, des tableurs et des logiciels non communicants, les risques d'erreur, de perte d'information et de rupture de stock augmentent sensiblement.

**Smart Pharmacy Management** est une application de bureau développée en Java 21 et JavaFX 21.0.11. Elle centralise l'ensemble de ces opérations dans une base de données MySQL 8 (moteur InnoDB) et propose une interface graphique organisée par rôle. L'application s'adresse à une officine unique et à son personnel : administrateur, pharmaciens et clients.

Le projet comporte également un espace public accessible sans authentification, qui permet à un visiteur de consulter le catalogue, de rechercher un médicament et de créer un compte. Un client authentifié peut ensuite composer un panier, passer une commande, téléverser une ordonnance, payer en ligne (simulation) ou au comptoir, suivre ses réservations et télécharger ses factures.

## 1.2 Problématique

Le système répond aux problèmes suivants :

- **Dispersion de l'information** : les données de stock, de vente, de client et d'ordonnance ne sont pas centralisées, ce qui rend les rapprochements difficiles.
- **Absence de traçabilité** : il est difficile de savoir qui a enregistré une vente, validé une ordonnance ou modifié un stock.
- **Risque de délivrance inappropriée** : un médicament sur ordonnance peut être vendu sans contrôle réel de la prescription ; un produit périmé peut rester disponible à la vente.
- **Ruptures et surstocks** : l'absence d'alerte sur le seuil minimal et sur les dates de péremption entraîne des pertes financières et des ruptures de service.
- **Commandes clients non structurées** : les réservations prises par téléphone ou au comptoir ne sont pas toujours suivies, ce qui provoque des conflits de disponibilité.
- **Pilotage insuffisant** : le responsable ne dispose pas d'indicateurs fiables sur le chiffre d'affaires, les produits les plus vendus, la valeur du stock ou les alertes du jour.

## 1.3 Objectifs

Les objectifs retenus pour le système sont les suivants :

1. **Centraliser** dans une base unique les utilisateurs, le catalogue, le stock, les ventes, les commandes, les ordonnances, les paiements et les factures.
2. **Sécuriser** l'accès par une authentification, une gestion de session et un contrôle d'accès fondé sur des permissions explicites.
3. **Fiabiliser** les opérations métier par des contrôles systématiques : quantité positive, prix non négatif, produit non expiré, ordonnance vérifiée, paiement confirmé, cohérence des réservations.
4. **Tracer** les actions significatives dans un journal d'activité et conserver l'historique des mouvements de stock.
5. **Fluidifier** le parcours client, depuis la consultation du catalogue jusqu'au retrait de la commande et au téléchargement de la facture.
6. **Piloter** l'officine à l'aide d'un tableau de bord, d'indicateurs de ventes, de statistiques par période et d'alertes de stock et de péremption.
7. **Préparer la conception UML** : le présent document fournit les acteurs, les exigences, les règles, les scénarios et les diagrammes nécessaires à la conception détaillée et à la réalisation.

## 1.4 Portée du système

### 1.4.1 Fonctionnalités incluses

- Authentification, inscription des clients, réinitialisation du mot de passe, gestion de session.
- Gestion des utilisateurs, des pharmaciens, des clients et de leur suspension.
- Gestion du catalogue : médicaments, catégories, fournisseurs.
- Gestion du stock : stock initial, entrées, sorties, sorties pour péremption, historique des mouvements.
- Vente au comptoir et vente consécutive à une commande client.
- Facturation liée à une vente et facture de commande.
- Commandes clients (réservations), de la création du lot à la vente de retrait.
- Téléversement, validation et refus des ordonnances.
- Paiements Wave, Orange Money et espèces, avec simulation de confirmation mobile.
- Tableau de bord, alertes, statistiques et export CSV.
- Journal d'activité et paramètres de l'officine.

### 1.4.2 Fonctionnalités exclues

Les éléments suivants ne font pas partie du périmètre de la version étudiée :

- Comptabilité générale, déclarations fiscales et gestion de la paie.
- Commandes d'achat fournisseurs et réception automatique de marchandises : le fournisseur est un référentiel, les entrées de stock sont saisies manuellement.
- Connexion réelle aux passerelles de paiement Wave ou Orange Money : la confirmation est simulée dans l'application.
- Gestion multi-officines, transferts de stock entre établissements et centralisation siège.
- Application mobile native et site web marchand complet.
- Remboursement par assurance maladie ou mutuelle.
- Gestion des lots physiques et des numéros de lot pharmaceutique au-delà de la date de péremption.

## 1.5 Public destinataire

Ce document s'adresse :

- au **commanditaire** et aux responsables de l'officine, pour valider le périmètre et les règles de gestion ;
- aux **concepteurs et développeurs**, pour dériver les diagrammes UML et implémenter les fonctionnalités ;
- aux **testeurs et recetteurs**, pour construire les cas de test et vérifier la conformité ;
- aux **étudiants et encadrants** du projet, comme document de référence de la conception.

## 1.6 Démarche et sources

Le document a été établi à partir de l'analyse du code source existant :

- modèles du dossier `src/application/model` (33 classes et records) ;
- services métier du dossier `src/application/service` (22 classes) ;
- interfaces et implémentations DAO des dossiers `src/application/dao` et `src/application/dao/impl` (17 interfaces, 17 implémentations) ;
- contrôleurs JavaFX du dossier `src/application/controller` (28 classes) et vues FXML du dossier `src/ressources/com/pharmacy/fxml` (28 fichiers) ;
- utilitaires transverses (26 classes : sécurité, session, PDF, CSV, e-mail, QR code, images) ;
- scripts SQL du dossier `database` (migrations et jeu de données de test) ;
- fichier `module-info.java` et bibliothèques du dossier `lib`.

Les diagrammes UML ont été produits avec PlantUML 1.2024.7 et intégrés en annexe avec leurs sources. Les choix de modélisation sont explicités dans les chapitres correspondants.

## 1.7 Structure du document

| Chapitre | Contenu |
|---|---|
| 1 | Contexte, problématique, objectifs et portée |
| 2 | Acteurs, rôles et matrice des permissions |
| 3 | Besoins fonctionnels consolidés |
| 4 | Règles de gestion métier |
| 5 | Modèle du domaine et diagrammes de classes |
| 6 | Cas d'utilisation et fiches détaillées |
| 7 | Diagrammes de séquence |
| 8 | Diagrammes d'états |
| 9 | Diagrammes d'activités |
| 10 | Architecture logicielle et composants |
| 11 | Modèle de données et persistance |
| 12 | Déploiement et exploitation |
| 13 | Exigences non fonctionnelles |
| 14 | Contraintes, hypothèses et limites |
| 15 | Traçabilité, recette et livrables |
| Annexes | Glossaire, sources PlantUML, tables des figures et des tableaux |

# 2. Acteurs, rôles et permissions

## 2.1 Vue d'ensemble

Le système distingue quatre profils d'utilisation : un visiteur non authentifié, un client, un pharmacien et un administrateur. Les trois derniers correspondent à des comptes persistés dans la table `UTILISATEUR` et à une spécialisation : `CLIENT`, `PHARMACIEN` ou `ADMINISTRATEUR`. Le rôle effectif est porté par la méthode `getRole()` de la classe `Utilisateur` et utilisé par le contrôle d'accès.

**Tableau 1 — Acteurs du système**

| Acteur | Authentification | Description | Responsabilités principales |
|---|---|---|---|
| Visiteur | Non | Personne consultant l'espace public sans compte | Consulter le catalogue public, rechercher un médicament, créer un compte, se connecter, demander une réinitialisation de mot de passe |
| Client | Oui | Client de l'officine disposant d'un compte | Gérer son panier, passer une commande, téléverser une ordonnance, payer, suivre ses réservations, consulter ses achats, télécharger ses factures, gérer son profil |
| Pharmacien | Oui | Professionnel habilité de l'officine | Gérer le catalogue, le stock et les fournisseurs, enregistrer les ventes, gérer les clients, traiter les commandes, contrôler les ordonnances, encaisser, éditer les factures, consulter le tableau de bord |
| Administrateur | Oui | Responsable du système et de l'officine | Gérer les utilisateurs, superviser le système, consulter les statistiques, le tableau de bord et le journal d'activité, gérer le catalogue, le stock, les fournisseurs et les clients, encaisser un paiement |

Un compte peut être **suspendu** sans être supprimé. La suspension concerne les clients et les pharmaciens ; elle est contrôlée au moment de la connexion et bloque l'accès à l'application.

## 2.2 Rôles et responsabilités détaillées

### 2.2.1 Visiteur

Le visiteur accède à l'espace public sans session. Il peut consulter la liste des médicaments disponibles, effectuer une recherche par nom ou par catégorie, créer un compte client, se connecter ou engager la procédure de réinitialisation d'un mot de passe. Il ne peut ni passer commande, ni payer, ni consulter un historique.

### 2.2.2 Client

Le client authentifié dispose d'un espace personnel. Il peut :

- consulter le catalogue et composer un panier ;
- passer une commande (un lot de réservations) et joindre une ordonnance si un médicament l'exige ;
- payer la commande par Wave, Orange Money ou espèces ;
- suivre l'état de ses réservations et de ses commandes ;
- consulter ses achats et télécharger les factures correspondantes ;
- consulter et modifier son profil ;
- demander la réinitialisation de son mot de passe.

Le client ne voit que ses propres données. Les services vérifient systématiquement l'appartenance d'une commande, d'une vente ou d'une ordonnance avant de retourner son contenu.

### 2.2.3 Pharmacien

Le pharmacien est le seul acteur autorisé à enregistrer une vente (`ENREGISTRER_VENTE`). Il gère le catalogue, les catégories, les fournisseurs et le stock. Il traite les commandes clients : il consulte les demandes, vérifie la disponibilité et l'ordonnance, confirme ou refuse chaque ligne. Il contrôle les ordonnances, encaisse les paiements en espèces, édite et télécharge les factures et consulte le tableau de bord.

### 2.2.4 Administrateur

L'administrateur dispose des droits de gestion des utilisateurs et de supervision. Il peut gérer le catalogue, le stock, les fournisseurs et les clients, consulter les statistiques, le tableau de bord et le journal d'activité, et encaisser un paiement en espèces. En revanche, il **ne possède pas** la permission `ENREGISTRER_VENTE` : l'enregistrement d'une vente au comptoir reste réservé au pharmacien.

## 2.3 Matrice des permissions

Les permissions sont déclarées dans l'énumération `Permission` (19 valeurs) et attribuées aux rôles dans `AccessControl`. La matrice ci-dessous reprend exactement ces attributions.

**Tableau 2 — Matrice des permissions par rôle**

| Permission | Administrateur | Pharmacien | Client |
|---|:---:|:---:|:---:|
| `GERER_UTILISATEURS` | Oui | — | — |
| `SUPERVISER_SYSTEME` | Oui | — | — |
| `GERER_CATALOGUE` | Oui | Oui | — |
| `GERER_STOCK` | Oui | Oui | — |
| `ENREGISTRER_VENTE` | — | Oui | — |
| `GERER_CLIENTS` | Oui | Oui | — |
| `MODIFIER_CLIENT` | Oui | — | — |
| `CONSULTER_STATISTIQUES` | Oui | — | — |
| `CONSULTER_DASHBOARD` | Oui | Oui | — |
| `GERER_RESERVATION` | — | Oui | — |
| `GERER_FOURNISSEUR` | Oui | Oui | — |
| `CONSULTER_HISTORIQUE` | Oui | Oui | Oui |
| `GERER_ORDONNANCE` | — | Oui | — |
| `CONSULTER_FACTURE` | Oui | Oui | — |
| `CONSULTER_MEDICAMENT` | Oui | Oui | Oui |
| `GERER_PROFIL` | — | — | Oui |
| `TELECHARGER_FACTURE` | — | — | Oui |
| `PAYER_COMMANDE` | — | — | Oui |
| `ENCAISSER_PAIEMENT` | Oui | Oui | — |

Deux constats importants se dégagent de cette matrice :

- `MODIFIER_CLIENT` est réservé à l'administrateur, alors que `GERER_CLIENTS` est partagé avec le pharmacien ; les écrans doivent donc distinguer la création et la consultation d'une fiche de sa modification administrative.
- `CONSULTER_HISTORIQUE` est partagé par les trois rôles, mais le périmètre diffère : un client ne consulte que son historique, tandis que les professionnels peuvent consulter celui d'un client de l'officine.

## 2.4 Session et contrôle d'accès

La session est portée par `SessionManager`, qui conserve l'utilisateur connecté pour le poste courant. Le contrôle d'accès est appliqué en deux couches complémentaires :

1. **Couche interface** : `AccessControl.possede(utilisateur, permission)` permet de masquer ou de désactiver les actions non autorisées. Cette couche améliore l'ergonomie mais ne constitue pas une sécurité.
2. **Couche métier** : `AccessControl.exiger(utilisateur, permission)` lève une `DAOException` si le droit manque. Cette vérification est présente dans les services et ne dépend pas de ce que l'interface a filtré. Elle met en œuvre le principe de défense en profondeur.

La déconnexion vide la session et ramène l'utilisateur à l'écran de connexion. Aucun mot de passe en clair n'est conservé en base : `PasswordUtil` applique un hachage SHA-256 avec un sel aléatoire de 16 octets, stocké sous la forme `sel_base64:hash_base64`. La comparaison utilise `MessageDigest.isEqual`, qui évite les attaques par mesure de temps.

## 2.5 Comptes, suspension et cycle de vie

- Un **client** peut être créé par inscription publique, par le pharmacien au comptoir ou par l'administrateur. Il peut être suspendu ou réactivé par l'administrateur (`GERER_UTILISATEURS`).
- Un **pharmacien** est créé et géré par l'administrateur. Il possède un numéro d'ordre, une date d'embauche et un indicateur de suspension.
- Un **administrateur** est un compte Utilisateur spécialisé, sans attributs métier supplémentaires dans le modèle actuel.
- La **suspension** est vérifiée à la connexion : un pharmacien ou un client suspendu reçoit un message explicite et ne peut pas ouvrir de session.
- La **suppression** d'un utilisateur n'est pas prévue par les services exposés ; la suspension est la modalité de désactivation retenue.

# 3. Besoins fonctionnels

## 3.1 Mode de priorisation

Chaque besoin est identifié par un code `BF-xx` et porte une priorité :

- **Indispensable** : le besoin conditionne le fonctionnement nominal du système ; son absence bloque la recette.
- **Important** : le besoin améliore significativement l'usage ou la sécurité ; il doit être livré dans la version cible.
- **Souhaitable** : le besoin constitue une amélioration pouvant être reportée sans remettre en cause le socle.

Les besoins sont regroupés par domaine. Le tableau consolidé de la section 3.12 reprend l'ensemble des exigences avec leur acteur principal et leur priorité.

## 3.2 Authentification, comptes et sécurité

Le système doit permettre à un utilisateur de se connecter avec son adresse e-mail et son mot de passe. En cas d'échec, le message affiché reste générique afin de ne pas révéler l'existence d'un compte. Un compte suspendu est refusé avec un message spécifique. La session ouverte est conservée par `SessionManager` et utilisée par les services pour identifier l'auteur des actions.

L'inscription publique crée un compte client. Les champs nom, prénom, téléphone et e-mail sont obligatoires, ainsi qu'un mot de passe. Le service `ClientService.inscrire` valide la fiche avant l'insertion. La réinitialisation du mot de passe repose sur un token aléatoire de 32 octets, haché en SHA-256, valable 30 minutes et à usage unique. Le token en clair n'est jamais stocké : seul son hachage est conservé dans `TOKEN_REINITIALISATION`. L'envoi se fait par SMTP lorsque la configuration est complète ; sinon, le code est affiché dans une alerte JavaFX (mode simulation).

## 3.3 Catalogue et référentiels

Le catalogue regroupe les médicaments, les catégories et les fournisseurs. Un médicament possède un nom, une description, un prix d'achat, un prix de vente, un seuil minimal, des dates de fabrication et d'expiration, un type de vente (`Libre` ou `Ordonnance`), une image et des références vers une catégorie et un fournisseur. Le catalogue public n'expose que les informations utiles au client ; les prix d'achat et les données fournisseur ne sont pas destinés à l'espace public.

La recherche s'effectue par nom, par catégorie et par disponibilité. Les écrans de gestion permettent l'ajout, la modification et la suppression d'un médicament, d'une catégorie ou d'un fournisseur. La suppression d'un fournisseur est refusée s'il fournit encore des médicaments ; la suppression d'une catégorie est refusée si elle contient des médicaments.

## 3.4 Stock et approvisionnement

Le stock est suivi par médicament. Il est créé lors de la fiche médicament avec une quantité initiale, puis modifié par des entrées et des sorties. Chaque mouvement est historisé avec son type, sa quantité et sa date. Une vente décrémente le stock dans la même transaction que la création de la vente ; une sortie manuelle ou une sortie pour péremption est également tracée.

Le système calcule un niveau de stock : `Rupture` si la quantité est nulle, `Stock faible` si elle est inférieure ou égale au seuil minimal, `Disponible` sinon. Il produit également un statut d'expiration : `Expiré`, `Expiration proche` (30 jours ou moins) ou `Valide`. Les alertes sont agrégées par `AlerteService` et exposées sur le tableau de bord et l'écran Stock.

## 3.5 Ventes au comptoir et facturation

Une vente au comptoir est enregistrée par un pharmacien pour un client identifié. Elle comporte une ou plusieurs lignes, chacune associée à un médicament, une quantité et un prix unitaire. Le montant de la ligne est le produit de la quantité par le prix unitaire ; le montant total est la somme des lignes. Aucune remise, TVA ou arrondi fiscal n'est appliqué dans la version actuelle.

Avant l'enregistrement, le service vérifie la permission, la présence d'au moins une ligne, la quantité strictement positive, le prix non négatif, l'absence d'expiration, la vérification de l'ordonnance pour un médicament de type `Ordonnance`, et, pour une ligne issue d'une réservation, l'identité du client, l'égalité de la quantité et du prix, ainsi que la confirmation du paiement du lot. L'enregistrement est transactionnel : vente, lignes, mouvements de stock, clôture des réservations et liaison du paiement sont validés ensemble ou annulés ensemble.

Une facture est créée à la demande pour une vente. Elle porte un numéro `FAC-<année>-<identifiant sur 6 chiffres>` et reste marquée « non éditée » tant qu'elle n'a pas été imprimée ou exportée en PDF. Après une édition réussie, `editee` passe à vrai et `dateEdition` est renseignée. Une commande client peut également faire l'objet d'une facture de commande `FAC-R-xxxxx`, préparée à partir des lignes confirmées du lot.

## 3.6 Commandes clients et réservations

Une commande client est un lot de lignes de réservation, identifié par un numéro `R-xxxxx`. Chaque ligne porte sur un médicament et une quantité. Le client peut joindre une ordonnance si au moins un médicament est de type `Ordonnance`. Les lignes sont créées au statut `En attente`.

Le pharmacien consulte les demandes, vérifie la disponibilité et l'ordonnance, puis confirme ou refuse chaque ligne. Une ligne confirmée voit son prix unitaire figé. Le stock n'est pas réservé à la confirmation : il n'est décrémenté qu'au moment de la vente de retrait. Une demande non traitée depuis plus de 3 heures est annulée automatiquement, sauf si un paiement est en attente ou confirmé pour le lot. Le contrôle est exécuté par un planificateur toutes les 30 secondes et à chaque opération de lecture ou de traitement des réservations.

Les statuts d'une réservation sont `En attente`, `Confirmée`, `Refusée`, `Vendue` et `Annulée`. Une ligne confirmée ne peut plus être vendue partiellement, à un autre client ou à un autre prix. Si le pharmacien retire une ligne confirmée de la vente, elle passe à `Refusée`, sauf si un paiement en attente ou confirmé interdit ce retrait.

## 3.7 Ordonnances

Un client téléverse un fichier PDF, JPG ou PNG. Le service vérifie que le fichier existe, n'est pas vide, ne dépasse pas 5 Mo, possède une extension autorisée et une signature binaire cohérente. Le nom d'origine est sécurisé avant stockage. L'ordonnance est enregistrée avec son contenu binaire, son type MIME, sa taille, sa date de téléversement et le statut `En attente`.

Le pharmacien peut valider ou refuser l'ordonnance. La validation renseigne le pharmacien contrôleur et la date de contrôle. Une ordonnance validée peut être rattachée à des réservations confirmées ; une ordonnance refusée ne peut plus servir à confirmer une demande. La préparation de réservations depuis une ordonnance vérifie que celle-ci est encore `En attente`, qu'elle n'est pas déjà associée à une réservation, et que le client est identifiable.

## 3.8 Paiements

Trois moyens sont supportés : `WAVE`, `ORANGE_MONEY` et `CASH`. Le client initie un paiement pour un lot entièrement traité (aucune ligne en attente), non déjà vendu, comportant au moins une ligne confirmée et lui appartenant. Les prix manquants sont figés au moment du paiement. Un seul paiement est autorisé par lot (`UNQ_PAIEMENT_LOT`) et la référence est unique (`UNQ_PAIEMENT_REFERENCE`).

Un paiement mobile est créé au statut `EN_ATTENTE` avec une expiration de 15 minutes. Le client le confirme par simulation ; un paiement expiré ne peut plus être confirmé et la commande doit être relancée. Un paiement en espèces est confirmé par le pharmacien ou l'administrateur (`ENCAISSER_PAIEMENT`), avec une expiration de 24 heures s'il est créé en attente. La vente d'une commande exige un paiement `CONFIRME`. La référence suit le format `PAY-xxxxx-XXXXXXXX` et le numéro de facture de commande le format `FAC-R-xxxxx`.

## 3.9 Clients, profils et historique

Le pharmacien peut créer un client au comptoir, rechercher un client par téléphone ou par nom, et consulter son historique. L'administrateur peut modifier une fiche client et suspendre ou réactiver un compte. Le client peut consulter et modifier son propre profil, à condition que l'e-mail reste renseigné. Les services vérifient l'appartenance des données : un client ne peut consulter que ses ventes, ses réservations, ses ordonnances et ses factures.

## 3.10 Tableau de bord, alertes et statistiques

Le tableau de bord présente les indicateurs du jour et de la période, les alertes de stock et de péremption, ainsi que les produits les plus vendus. `AlerteService` agrège quatre familles : ruptures, stocks faibles, produits périmés et expirations proches. Les produits périmés et les expirations proches sont deux listes disjointes, ce qui évite tout double comptage. La gravité globale est `CRITIQUE` si une rupture ou un produit périmé existe, `ATTENTION` si une autre alerte existe, `AUCUNE` sinon.

Le module statistique calcule le chiffre d'affaires, le nombre de ventes, le panier moyen, la marge et le taux de marge sur une période, l'évolution journalière, la répartition par heure et par jour de la semaine, les ventes par catégorie, les produits les plus et les moins vendus, ainsi que la valeur du stock. Les résultats peuvent être exportés en CSV.

## 3.11 Administration et traçabilité

L'administrateur gère les comptes utilisateurs, les pharmaciens et les clients. Il supervise le système, consulte le journal d'activité et les statistiques. Le journal enregistre l'auteur, l'action et la date. Les actions significatives sont journalisées : connexion, vente, réservation, validation d'ordonnance, mouvement de stock, paiement, édition de facture, modification de profil.

## 3.12 Tableau consolidé des exigences

**Tableau 3 — Exigences fonctionnelles**

| ID | Exigence | Acteur principal | Priorité |
|---|---|---|---|
| BF-01 | Se connecter avec e-mail et mot de passe, avec message d'erreur générique en cas d'échec | Tous | Indispensable |
| BF-02 | Refuser la connexion d'un compte client ou pharmacien suspendu | Système | Indispensable |
| BF-03 | Se déconnecter et vider la session courante | Tous | Indispensable |
| BF-04 | Créer un compte client depuis l'espace public | Visiteur | Indispensable |
| BF-05 | Réinitialiser un mot de passe par token à usage unique valable 30 minutes | Tous | Indispensable |
| BF-06 | Stocker les mots de passe sous forme hachée avec sel, jamais en clair | Système | Indispensable |
| BF-07 | Contrôler chaque action métier par une permission vérifiée côté service | Tous | Indispensable |
| BF-08 | Créer, modifier et supprimer un médicament | Pharmacien, Administrateur | Indispensable |
| BF-09 | Créer, modifier et supprimer une catégorie | Pharmacien, Administrateur | Indispensable |
| BF-10 | Créer, modifier et supprimer un fournisseur | Pharmacien, Administrateur | Important |
| BF-11 | Rechercher des médicaments par nom, catégorie et disponibilité | Tous | Indispensable |
| BF-12 | Consulter le catalogue public sans authentification | Visiteur | Indispensable |
| BF-13 | Créer le stock initial d'un médicament | Pharmacien, Administrateur | Indispensable |
| BF-14 | Enregistrer une entrée ou une sortie de stock avec journalisation | Pharmacien, Administrateur | Indispensable |
| BF-15 | Enregistrer une sortie pour péremption du stock restant | Pharmacien, Administrateur | Important |
| BF-16 | Calculer le niveau de stock : rupture, faible ou disponible | Système | Indispensable |
| BF-17 | Alerter sur les ruptures, stocks faibles et expirations à 30 jours | Système | Indispensable |
| BF-18 | Historiser chaque mouvement de stock avec type, quantité et date | Système | Indispensable |
| BF-19 | Enregistrer une vente au comptoir comportant plusieurs lignes | Pharmacien | Indispensable |
| BF-20 | Calculer le montant total comme la somme des quantités multipliées par les prix unitaires | Système | Indispensable |
| BF-21 | Refuser une ligne dont la quantité est nulle ou négative, le prix négatif ou le produit expiré | Système | Indispensable |
| BF-22 | Exiger la vérification de l'ordonnance pour un médicament de type Ordonnance | Pharmacien | Indispensable |
| BF-23 | Contrôler l'appartenance, la quantité, le prix et le paiement d'une ligne issue d'une réservation | Système | Indispensable |
| BF-24 | Enregistrer la vente, les lignes, le stock, les réservations et le paiement dans une transaction unique | Système | Indispensable |
| BF-25 | Créer une facture unique par vente avec un numéro FAC-année-identifiant | Système | Indispensable |
| BF-26 | Générer la facture au format PDF et marquer la facture éditée | Pharmacien, Administrateur | Important |
| BF-27 | Préparer une facture de commande FAC-R-xxxxx à partir des lignes confirmées | Client | Important |
| BF-28 | Créer une commande client sous forme de lot de réservations R-xxxxx | Client | Indispensable |
| BF-29 | Joindre une ordonnance à une commande comportant un médicament sur ordonnance | Client | Indispensable |
| BF-30 | Confirmer ou refuser une ligne de réservation en attente | Pharmacien | Indispensable |
| BF-31 | Figer le prix unitaire d'une ligne confirmée | Système | Indispensable |
| BF-32 | Annuler automatiquement après 3 heures les lignes non traitées, sauf paiement en attente ou confirmé | Système | Indispensable |
| BF-33 | Permettre au client de suivre ses réservations et ses commandes | Client | Indispensable |
| BF-34 | Téléverser une ordonnance PDF, JPG ou PNG de 5 Mo maximum | Client | Indispensable |
| BF-35 | Valider ou refuser une ordonnance avec traçabilité du pharmacien et de la date | Pharmacien | Indispensable |
| BF-36 | Préparer des réservations confirmées à partir d'une ordonnance en attente | Pharmacien | Important |
| BF-37 | Initier un paiement Wave, Orange Money ou espèces pour un lot traité | Client | Indispensable |
| BF-38 | Confirmer un paiement mobile par simulation dans un délai de 15 minutes | Client | Indispensable |
| BF-39 | Confirmer un paiement en espèces par un pharmacien ou un administrateur | Pharmacien, Administrateur | Indispensable |
| BF-40 | Garantir un seul paiement par lot et une référence unique | Système | Indispensable |
| BF-41 | Exiger un paiement confirmé avant la vente d'une commande | Système | Indispensable |
| BF-42 | Gérer les fiches clients et la recherche par téléphone ou par nom | Pharmacien, Administrateur | Indispensable |
| BF-43 | Suspendre ou réactiver un compte client | Administrateur | Important |
| BF-44 | Consulter et modifier son profil client | Client | Indispensable |
| BF-45 | Consulter son historique d'achats, de réservations et d'ordonnances | Client | Indispensable |
| BF-46 | Télécharger les factures de ses achats et de ses commandes | Client | Indispensable |
| BF-47 | Afficher un tableau de bord avec les indicateurs du jour et les alertes | Pharmacien, Administrateur | Indispensable |
| BF-48 | Calculer les statistiques de ventes par période, heure, jour et catégorie | Administrateur | Important |
| BF-49 | Identifier les produits les plus et les moins vendus | Administrateur | Important |
| BF-50 | Exporter les statistiques au format CSV | Administrateur | Souhaitable |
| BF-51 | Gérer les utilisateurs, les pharmaciens et les clients | Administrateur | Indispensable |
| BF-52 | Consulter le journal d'activité | Administrateur | Important |
| BF-53 | Superviser le système et paramétrer l'identité de l'officine | Administrateur | Important |

# 4. Règles de gestion métier

Les règles ci-dessous constituent la référence normative du comportement du système. Elles sont numérotées `RG-xx` et regroupées par domaine. Les services métier les appliquent ; les diagrammes de séquence et d'activités en sont la traduction.

## 4.1 Authentification et sécurité

- **RG-01** — L'authentification se fait par e-mail et mot de passe. Un échec renvoie un message générique, sans préciser si l'e-mail existe.
- **RG-02** — Un compte `Pharmacien` ou `Client` suspendu ne peut pas se connecter. Le message indique la suspension et invite à contacter l'administrateur.
- **RG-03** — Le mot de passe est stocké sous la forme `sel_base64:hash_base64`, avec un sel aléatoire de 16 octets et un hachage SHA-256. Le mot de passe en clair n'est jamais persisté ni journalisé.
- **RG-04** — La comparaison du mot de passe utilise une comparaison en temps constant (`MessageDigest.isEqual`).
- **RG-05** — Toute action métier vérifie la permission de l'utilisateur connecté. L'interface peut masquer une action, mais le service doit la refuser si le droit manque.
- **RG-06** — Le token de réinitialisation est aléatoire (32 octets), haché en SHA-256, valable 30 minutes, à usage unique et stocké uniquement sous forme hachée.
- **RG-07** — Un token expiré, inconnu ou déjà utilisé est refusé.
- **RG-08** — La réinitialisation exige un nouveau mot de passe non vide. La règle actuellement implémentée impose une longueur minimale de 2 caractères ; la règle cible recommandée est de 8 caractères (voir chapitre 14).

## 4.2 Catalogue et référentiels

- **RG-09** — Un médicament doit posséder un nom, un prix d'achat, un prix de vente, un seuil minimal, une date de fabrication, une date d'expiration, un type de vente, une catégorie et un fournisseur.
- **RG-10** — La date d'expiration doit être postérieure à la date de fabrication.
- **RG-11** — Le type de vente est `Libre` ou `Ordonnance`.
- **RG-12** — Un fournisseur qui fournit encore au moins un médicament ne peut pas être supprimé.
- **RG-13** — Une catégorie qui contient encore au moins un médicament ne peut pas être supprimée.
- **RG-14** — Le catalogue public n'expose que les médicaments et les informations commerciales utiles ; les données internes (prix d'achat, fournisseur) restent réservées aux professionnels.

## 4.3 Stock, seuils et péremption

- **RG-15** — La quantité initiale de stock ne peut pas être négative.
- **RG-16** — Une entrée ou une sortie de stock doit porter sur une quantité strictement positive.
- **RG-17** — Le niveau de stock est `Rupture` si la quantité est égale à 0, `Stock faible` si elle est inférieure ou égale au seuil minimal, `Disponible` sinon.
- **RG-18** — Un médicament est `Expiré` si sa date d'expiration est antérieure à la date du jour. Il est en `Expiration proche` si sa date d'expiration est comprise entre aujourd'hui et aujourd'hui plus 30 jours inclus. Sinon il est `Valide`.
- **RG-19** — Les listes « produits périmés » et « expirations proches » sont disjointes : un produit périmé n'apparaît jamais dans les expirations proches.
- **RG-20** — La gravité globale des alertes est `CRITIQUE` en présence d'une rupture ou d'un produit périmé, `ATTENTION` en présence d'une autre alerte, `AUCUNE` sinon.
- **RG-21** — Une vente décrémente le stock au moment de l'enregistrement, jamais à la création d'une réservation.
- **RG-22** — Une sortie pour péremption solde le stock restant d'un produit périmé ; elle est tracée comme un mouvement et ne passe pas par le circuit de vente.
- **RG-23** — Chaque mouvement de stock est historisé avec son type, sa quantité et sa date.

## 4.4 Vente au comptoir

- **RG-24** — Seul un pharmacien peut enregistrer une vente (`ENREGISTRER_VENTE`). L'administrateur en est exclu.
- **RG-25** — Une vente comporte un client et au moins une ligne.
- **RG-26** — La quantité d'une ligne doit être strictement positive.
- **RG-27** — Le prix unitaire d'une ligne ne peut pas être négatif.
- **RG-28** — Un médicament expiré ne peut pas être vendu, même si son stock est disponible.
- **RG-29** — Pour un médicament de type `Ordonnance`, la ligne doit porter l'indicateur `ordonnanceVerifiee = true`. À défaut, la vente est refusée.
- **RG-30** — Le montant d'une ligne est égal à la quantité multipliée par le prix unitaire. Le montant total est la somme des montants des lignes.
- **RG-31** — Pour une ligne issue d'une réservation confirmée, le client de la vente doit être le client de la réservation, la quantité vendue doit être exactement la quantité réservée et le prix unitaire doit être égal au prix figé (tolérance de 0,001).
- **RG-32** — Une même réservation ne peut pas apparaître deux fois dans une vente.
- **RG-33** — Le paiement du lot de réservation doit être `CONFIRME` et ne pas déjà être lié à une vente.
- **RG-34** — Si une ligne confirmée est retirée de la vente, elle passe à `Refusée`, sauf si un paiement en attente ou confirmé interdit son retrait.
- **RG-35** — L'enregistrement d'une vente est atomique : vente, lignes, mouvements de stock, clôture des réservations et liaison du paiement réussissent ou échouent ensemble.
- **RG-36** — Une vente clôturée ne peut plus être modifiée par les services exposés.

## 4.5 Réservations et commandes

- **RG-37** — Une commande est un lot de lignes `RESERVATION` partageant le même `IDLOT`, identifié par `R-xxxxx`.
- **RG-38** — Une ligne est créée au statut `En attente` avec la quantité demandée, le client et le médicament.
- **RG-39** — Une commande doit contenir au moins une ligne ; la quantité de chaque ligne doit être strictement positive.
- **RG-40** — Un médicament expiré ou dont le stock disponible est inférieur à la quantité demandée ne peut pas être réservé.
- **RG-41** — Si au moins un médicament est de type `Ordonnance`, une ordonnance est obligatoire.
- **RG-42** — Seules les lignes `En attente` peuvent être confirmées ou refusées.
- **RG-43** — La confirmation exige un stock disponible suffisant, un médicament non expiré et, pour un médicament sur ordonnance, une ordonnance validée ou explicitement vérifiée.
- **RG-44** — La confirmation fige le prix unitaire au prix de vente courant et renseigne la date de validation.
- **RG-45** — Une ligne non traitée depuis plus de 3 heures passe à `Annulée`, sauf si le lot possède un paiement `EN_ATTENTE` ou `CONFIRME`.
- **RG-46** — Le contrôle d'expiration est exécuté toutes les 30 secondes par un planificateur et avant chaque opération de consultation ou de traitement des demandes.
- **RG-47** — Une ligne confirmée ne peut être vendue que si le paiement du lot est confirmé ; elle ne peut être ni vendue partiellement, ni à un autre client, ni à un autre prix.

## 4.6 Paiements

- **RG-48** — Les moyens autorisés sont `WAVE`, `ORANGE_MONEY` et `CASH`. Tout autre moyen est refusé.
- **RG-49** — Un paiement ne peut être initié que par le client propriétaire du lot, sur un lot entièrement traité, non vendu et comportant au moins une ligne confirmée.
- **RG-50** — Un seul paiement est autorisé par lot ; la référence et le numéro de facture de commande sont uniques.
- **RG-51** — La référence respecte le format `PAY-xxxxx-XXXXXXXX` et le numéro de facture `FAC-R-xxxxx`.
- **RG-52** — Un paiement mobile est créé `EN_ATTENTE` avec une expiration de 15 minutes ; un paiement espèces en attente expire après 24 heures.
- **RG-53** — Un paiement mobile ne peut être confirmé que par le client propriétaire, avant expiration, et uniquement par simulation.
- **RG-54** — Un paiement en espèces ne peut pas être confirmé par le client ; il exige la permission `ENCAISSER_PAIEMENT`.
- **RG-55** — Un paiement `EXPIRE` ne peut plus être confirmé ; la commande doit être relancée.
- **RG-56** — Les statuts `ANNULE` et `ECHOUE` sont définis dans le modèle mais ne sont pas déclenchés par les services actuels.
- **RG-57** — Un paiement confirmé est obligatoire avant l'enregistrement de la vente d'une commande.

## 4.7 Ordonnances

- **RG-58** — Le fichier doit être un PDF, JPG ou PNG, non vide, de 5 Mo maximum, avec une signature binaire cohérente avec l'extension.
- **RG-59** — Le nom d'origine est sécurisé avant stockage ; le contenu est conservé en base.
- **RG-60** — Une ordonnance est créée au statut `En attente`.
- **RG-61** — Seul un pharmacien peut valider ou refuser une ordonnance (`GERER_ORDONNANCE`).
- **RG-62** — La validation renseigne le pharmacien et la date de contrôle ; le refus est définitif pour l'usage de l'ordonnance.
- **RG-63** — Une ordonnance validée peut être rattachée à des réservations confirmées ; une ordonnance refusée ne le peut pas.
- **RG-64** — La préparation de réservations depuis une ordonnance exige que l'ordonnance soit `En attente` et ne soit pas déjà associée à une réservation.
- **RG-65** — Un client ne peut consulter que ses propres ordonnances.

## 4.8 Facturation

- **RG-66** — Une vente possède au plus une facture ; une facture est liée à une seule vente.
- **RG-67** — Le numéro de facture d'une vente suit le format `FAC-<année>-<idFacture sur 6 chiffres>`.
- **RG-68** — Une facture est créée à la première demande de consultation ou d'édition ; elle est réutilisée ensuite.
- **RG-69** — Une facture est marquée `editee = true` uniquement après une impression ou un export PDF réussi, et `dateEdition` est renseignée.
- **RG-70** — La facture d'une commande suit le format `FAC-R-xxxxx` et ne peut être préparée que si toutes les lignes du lot sont traitées et qu'au moins une ligne est facturable.
- **RG-71** — Une facture de commande payée porte la mention « Facture acquittée » ; une facture partielle ne facture que les lignes validées.

## 4.9 Traçabilité et intégrité

- **RG-72** — Les actions significatives sont enregistrées dans `JOURNALACTIVITE` avec l'utilisateur, l'action et la date.
- **RG-73** — Les contraintes d'intégrité référentielle sont assurées par InnoDB et par des clés étrangères.
- **RG-74** — Les suppressions physiques d'utilisateurs ne sont pas exposées : la suspension est privilégiée.
- **RG-75** — Les données affichées à un client sont limitées à son propre périmètre ; toute tentative d'accès à une donnée d'un autre client est refusée.


# 5. Modèle du domaine et diagrammes de classes

## 5.1 Démarche de modélisation

Le modèle du domaine a été reconstitué à partir des 33 classes et records du dossier `src/application/model`. Pour rester lisible, il est présenté en sept vues complémentaires, chacune centrée sur un sous-domaine. Les classes persistantes portent leurs attributs principaux et leurs associations ; les objets de projection utilisés par les écrans de synthèse sont signalés par le stéréotype `<<record>>` lorsqu'il s'agit d'un record Java.

Cette séparation ne signifie pas que le système est composé de sept sous-domaines indépendants : les mêmes objets circulent entre les vues. Un `Medicament` appartient au catalogue, possède un `Stock` et apparaît dans les `DetailVente` ; une `Reservation` relie un `Client`, un `Medicament`, éventuellement une `Ordonnance` et un `Paiement`. Les figures mettent en évidence les relations structurantes sans reproduire toutes les dépendances croisées, qui sont décrites dans le tableau 5.

**Tableau 4 — Entités et objets principaux du domaine**

| Famille | Objets | Rôle dans le domaine |
|---|---|---|
| Utilisateurs | `Utilisateur`, `Client`, `Pharmacien`, `Administrateur`, `TokenReinitialisation` | Identifier les personnes, porter le rôle, la suspension et la réinitialisation du mot de passe |
| Catalogue | `Medicament`, `Categorie`, `Fournisseur` | Décrire les produits, leur classement et leur provenance |
| Stock | `Stock`, `Mouvement`, `LigneStock`, `ProduitAlerte`, `ResumeStock` | Suivre les quantités, historiser les mouvements et produire les alertes |
| Ventes | `Vente`, `DetailVente`, `Facture`, `IndicateursVentes` | Enregistrer les ventes, leurs lignes, la facture et les indicateurs associés |
| Commandes | `Reservation`, `ReservationGroupe`, `ResumeCommande`, `ResumeDemandesClient` | Regrouper les demandes d'un client par lot et suivre leur traitement |
| Paiements | `Paiement`, `FactureCommande` | Encaisser un lot, suivre le statut du paiement et préparer la facture de commande |
| Transverse | `Ordonnance`, `JournalActivite`, `JournalEntree`, `InfoPharmacie`, `PeriodeStatistique` | Gérer les prescriptions, la traçabilité, l'identité de l'officine et les périodes statistiques |
| Projections | `CategorieVente`, `ProduitVendu`, `RepartitionVente`, `ResumeVentes`, `VenteJournaliere` | Alimenter les tableaux de bord et les exports sans modifier les entités persistantes |

## 5.2 Utilisateurs et sécurité

La classe abstraite `Utilisateur` porte l'identité commune : identifiant, prénom, nom, mot de passe haché, adresse e-mail et téléphone. Les spécialisations `Client`, `Pharmacien` et `Administrateur` ajoutent les attributs propres à chaque rôle. Le rôle effectif n'est pas stocké comme un simple champ : il est déduit du type concret par `getRole()`, ce qui garantit la cohérence entre la spécialisation et les permissions.

`Client` porte l'adresse postale et l'indicateur `suspendu`. `Pharmacien` porte le numéro d'ordre, la date d'embauche et le même indicateur de suspension. `Administrateur` ne possède qu'une date de dernière supervision. `TokenReinitialisation` est rattaché à un utilisateur et ne conserve que le hachage du token, sa date d'expiration et un indicateur d'utilisation.

![Figure 1 — Diagramme de classes du domaine « Utilisateurs et sécurité »](uml/png/01_classes_utilisateurs.png){width=16.4cm}

Le choix d'une hiérarchie d'héritage plutôt qu'un champ `role` unique facilite l'ajout de comportements spécifiques. En contrepartie, la table `UTILISATEUR` et les tables spécialisées doivent rester synchronisées : la couche DAO crée l'utilisateur puis sa spécialisation dans la même transaction. La session conserve l'instance concrète, ce qui permet à `AccessControl` d'appliquer la matrice de permissions sans requête supplémentaire.

## 5.3 Catalogue

Le catalogue s'organise autour de `Medicament`, de `Categorie` et de `Fournisseur`. Un médicament possède un nom, une description, un prix d'achat, un prix de vente, un seuil minimal, les dates de fabrication et d'expiration, un type de vente (`Libre` ou `Ordonnance`), le nom du fichier image et deux associations obligatoires : une catégorie et un fournisseur.

![Figure 2 — Diagramme de classes du domaine « Catalogue »](uml/png/02_classes_catalogue.png){width=14.5cm}

La relation entre `Categorie` et `Medicament` est de type un-à-plusieurs. La suppression d'une catégorie est refusée tant qu'un médicament y fait référence (RG-13). Il en va de même pour un fournisseur (RG-12). Ces règles sont appliquées dans les services avant l'appel au DAO, puis relayées par les contraintes de clé étrangère de MySQL.

Le prix d'achat et le fournisseur ne sont pas exposés dans le catalogue public. La projection utilisée par l'espace client ne sélectionne que le nom, la description, le prix de vente, l'image, la catégorie, le type de vente et la disponibilité. Cette séparation évite de diffuser des données commerciales internes.

## 5.4 Stock et alertes

Le stock est modélisé par une entité `Stock` liée à un médicament et par une entité `Mouvement` liée au stock. La quantité disponible est portée par `Stock` ; chaque entrée, sortie, vente ou sortie pour péremption produit un `Mouvement` horodaté avec son type et sa quantité. L'historique est donc reconstituable à partir des mouvements.

![Figure 3 — Diagramme de classes du domaine « Stock et alertes »](uml/png/03_classes_stock.png){width=15.5cm}

Les objets `LigneStock`, `ProduitAlerte` et `ResumeStock` sont des projections de lecture. `LigneStock` alimente la liste détaillée du stock ; `ProduitAlerte` décrit un produit en rupture, en stock faible, périmé ou proche de l'expiration ; `ResumeStock` agrège les valeurs d'achat et de vente, les compteurs d'alertes et la liste des produits concernés. Ces objets ne sont pas persistés.

Le niveau de stock et le statut d'expiration sont calculés, jamais stockés comme vérité métier. Cette décision évite les incohérences lorsqu'une date change ou qu'un mouvement est enregistré. Le calcul est centralisé dans `StockService` et `AlerteService`, ce qui garantit que l'écran Stock, le tableau de bord et les exports utilisent les mêmes règles.

## 5.5 Ventes et facturation

Une `Vente` est rattachée à un client et à un pharmacien. Elle porte la date, le montant total et un indicateur `issueCommande` qui distingue une vente au comptoir d'une vente de retrait consécutive à une commande. Elle est composée d'au moins un `DetailVente`. Chaque ligne référence un médicament, une quantité, un prix unitaire, un montant, un indicateur `ordonnanceVerifiee` et, le cas échéant, la réservation d'origine.

![Figure 4 — Diagramme de classes du domaine « Ventes et facturation »](uml/png/04_classes_ventes.png){width=13.5cm}

La `Facture` est liée à une vente par `idVente`. Elle porte un numéro unique, une date, le montant total, un indicateur `editee` et une date d'édition. Le couple vente-facture est de cardinalité un-à-zéro ou un : une vente peut ne pas encore avoir de facture, mais ne peut en avoir qu'une. La facture est créée à la demande, puis réutilisée.

`IndicateursVentes` est un record de synthèse utilisé par le tableau de bord et les statistiques. Il contient le chiffre d'affaires, le nombre de ventes, le panier moyen, la marge et le taux de marge. Les autres projections statistiques — `ResumeVentes`, `VenteJournaliere`, `ProduitVendu`, `RepartitionVente` et `CategorieVente` — sont décrites au chapitre 3 et ne modifient pas le modèle persistant.

## 5.6 Commandes et réservations

Une commande client est un lot de lignes `Reservation` partageant le même `idLot`. La classe `ReservationGroupe` regroupe ces lignes en mémoire et fournit le numéro `R-xxxxx`, la date de réservation, les lignes facturables, le montant facturable et les indicateurs de complétude. Chaque ligne porte le médicament, le client, la quantité, le statut, l'ordonnance éventuelle, le prix unitaire figé et la date de validation.

![Figure 5 — Diagramme de classes du domaine « Commandes et réservations »](uml/png/05_classes_commandes.png){height=20cm}

`ResumeCommande` et `ResumeDemandesClient` sont des projections destinées aux écrans de suivi. Le premier agrège les compteurs et les montants par statut pour un lot ; le second compte les demandes en attente et confirmées d'un client et indique la plus ancienne. Ces objets permettent d'afficher des listes synthétiques sans charger toutes les lignes.

Le lot n'est pas une entité persistée : il est identifié par la valeur commune `idLot` des réservations. Ce choix simplifie le schéma et garantit qu'une ligne ne peut pas appartenir à deux lots. En revanche, il impose aux services de vérifier systématiquement qu'un lot possède au moins une ligne et que toutes ses lignes sont traitées avant de proposer le paiement.

## 5.7 Paiements et facture de commande

Le `Paiement` est rattaché à un lot, à un client et, après la vente, à une vente. Il porte le moyen (`WAVE`, `ORANGE_MONEY`, `CASH`), le statut, une référence unique, les dates de création, d'expiration et de confirmation, ainsi que le pharmacien encaisseur pour les espèces. `FactureCommande` est un record de préparation de facture : il reprend le numéro `FAC-R-xxxxx`, le client, le pharmacien, le montant, les lignes, l'indicateur de facture partielle, l'indicateur de paiement et le moyen utilisé.

![Figure 6 — Diagramme de classes du domaine « Paiements et facture de commande »](uml/png/06_classes_paiements.png){width=16.4cm}

La classe interne `Ligne` de `FactureCommande` porte le nom du médicament, la quantité, le prix unitaire et le montant. Elle est immuable, comme le record qui la contient. Cette immutabilité garantit qu'une facture préparée ne peut pas être modifiée accidentellement par l'écran qui l'affiche.

Un paiement ne peut concerner qu'un seul lot (contrainte `UNQ_PAIEMENT_LOT`) et sa référence est unique (`UNQ_PAIEMENT_REFERENCE`). Le lien vers la vente n'est renseigné qu'au moment de la vente de retrait, ce qui permet de distinguer un paiement confirmé mais non encore consommé d'un paiement réellement soldé.

## 5.8 Objets transverses

`Ordonnance` conserve le fichier binaire, son type MIME, sa taille, son nom d'origine sécurisé, la date de téléversement, le statut, le pharmacien contrôleur et la date de contrôle. `JournalActivite` trace l'utilisateur, l'action et la date. `JournalEntree` est la projection lue par l'écran du journal. `InfoPharmacie` regroupe le nom, l'adresse et le téléphone de l'officine. `PeriodeStatistique` est un record immuable qui valide ses bornes et calcule le nombre de jours, la période précédente et son libellé.

![Figure 7 — Diagramme de classes du domaine « Transverse »](uml/png/07_classes_transverses.png){width=15.5cm}

Le journal d'activité est volontairement séparé des mouvements de stock. Un mouvement décrit une variation quantifiée du stock ; une entrée de journal décrit une action métier, par exemple une connexion, une validation d'ordonnance ou une édition de facture. Les deux sources sont complémentaires et ne doivent pas être confondues dans les requêtes.

## 5.9 Relations structurantes

**Tableau 5 — Relations principales du modèle**

| Relation | Cardinalité | Nature et conséquence |
|---|---|---|
| `Utilisateur` — `TokenReinitialisation` | 1 — 0..1 | Token à usage unique, haché, valable 30 minutes |
| `Client` — `Ordonnance` | 1 — 0..* | Un client dépose plusieurs ordonnances ; il ne voit que les siennes |
| `Pharmacien` — `Ordonnance` | 0..1 — 0..* | Contrôle d'une ordonnance par un pharmacien identifié |
| `Categorie` — `Medicament` | 1 — 0..* | Suppression de catégorie refusée si des médicaments existent |
| `Fournisseur` — `Medicament` | 1 — 0..* | Suppression de fournisseur refusée si des médicaments existent |
| `Medicament` — `Stock` | 1 — 1 | Un stock unique par médicament |
| `Stock` — `Mouvement` | 1 — 0..* | Chaque mouvement est historisé avec type, quantité et date |
| `Client` — `Vente` | 1 — 0..* | Une vente appartient à un client identifié |
| `Pharmacien` — `Vente` | 1 — 0..* | Une vente est enregistrée par un pharmacien |
| `Vente` — `DetailVente` | 1 — 1..* | Composition forte ; une vente sans ligne est invalide |
| `Vente` — `Facture` | 1 — 0..1 | Au plus une facture par vente |
| `ReservationGroupe` — `Reservation` | 1 — 1..* | Lot identifié par `idLot`, au moins une ligne |
| `Reservation` — `Ordonnance` | 0..* — 0..1 | Ordonnance facultative, obligatoire si un produit le requiert |
| `Paiement` — lot de réservations | 0..1 — 1 | Un seul paiement par lot |
| `Paiement` — `Vente` | 0..1 — 0..1 | Lien renseigné à la vente de retrait |
| `FactureCommande` — `Ligne` | 1 — 1..* | Composition immuable des lignes facturables |
| `Utilisateur` — `JournalActivite` | 1 — 0..* | Traçabilité des actions significatives |

## 5.10 Choix de conception

Trois choix méritent d'être explicités. Premièrement, les statuts de réservation, d'ordonnance et de paiement sont stockés sous forme de chaînes contrôlées par des constantes, et non par des énumérations Java. Ce choix est cohérent avec le schéma MySQL existant et facilite les libellés accentués, mais il reporte la validation dans les services. Deuxièmement, les objets de projection sont majoritairement des records immuables, ce qui évite les effets de bord entre les couches. Troisièmement, les relations many-to-many sont évitées : chaque lien métier passe par une entité ou un identifiant explicite, comme `idLot` ou `idOrdonnance`.

# 6. Cas d'utilisation et fiches détaillées

## 6.1 Acteurs et frontière du système

Les acteurs sont le visiteur, le client, le pharmacien et l'administrateur. Le système est découpé en cinq espaces : l'espace public, l'espace client, l'espace pharmacien, l'espace administrateur et le socle transverse (authentification, notifications, journal). Les cas d'utilisation sont numérotés `UC-01` à `UC-25` et servent de référence aux fiches détaillées, aux diagrammes de séquence et aux tests de recette.

**Tableau 6 — Cas d'utilisation de l'espace public**

| ID | Cas d'utilisation | Acteur | Résultat attendu |
|---|---|---|---|
| UC-01 | Consulter le catalogue public | Visiteur | Liste des médicaments disponibles, sans données internes |
| UC-02 | Rechercher un médicament | Visiteur | Résultats filtrés par nom, catégorie ou disponibilité |
| UC-03 | Créer un compte client | Visiteur | Compte client actif et connexion possible |
| UC-04 | Se connecter | Tous | Session ouverte avec le rôle et les permissions |
| UC-05 | Réinitialiser le mot de passe | Tous | Nouveau mot de passe enregistré, token consommé |

**Tableau 7 — Cas d'utilisation de l'espace client**

| ID | Cas d'utilisation | Acteur | Résultat attendu |
|---|---|---|---|
| UC-06 | Gérer son panier | Client | Panier modifiable avant commande |
| UC-07 | Passer une commande | Client | Lot `R-xxxxx` créé au statut En attente |
| UC-08 | Téléverser une ordonnance | Client | Fichier contrôlé et enregistré au statut En attente |
| UC-09 | Payer une commande | Client | Paiement créé puis confirmé selon le moyen |
| UC-10 | Suivre ses réservations | Client | Statuts et montants de ses lots |
| UC-11 | Consulter ses achats | Client | Historique de ses ventes |
| UC-12 | Télécharger une facture | Client | PDF de facture de vente ou de commande |
| UC-13 | Gérer son profil | Client | Coordonnées mises à jour, e-mail conservé |

**Tableau 8 — Cas d'utilisation de l'espace pharmacien**

| ID | Cas d'utilisation | Acteur | Résultat attendu |
|---|---|---|---|
| UC-14 | Gérer le catalogue | Pharmacien | Médicaments, catégories et fournisseurs à jour |
| UC-15 | Gérer le stock | Pharmacien | Entrées, sorties et sorties pour péremption tracées |
| UC-16 | Enregistrer une vente | Pharmacien | Vente, stock, réservation et facture cohérents |
| UC-17 | Traiter les commandes | Pharmacien | Lignes confirmées ou refusées, prix figés |
| UC-18 | Contrôler les ordonnances | Pharmacien | Ordonnance validée ou refusée avec traçabilité |
| UC-19 | Encaisser un paiement | Pharmacien | Paiement espèces confirmé |
| UC-20 | Éditer une facture | Pharmacien | PDF généré, facture marquée éditée |
| UC-21 | Consulter le tableau de bord | Pharmacien | Indicateurs et alertes du jour |

**Tableau 9 — Cas d'utilisation de l'espace administrateur**

| ID | Cas d'utilisation | Acteur | Résultat attendu |
|---|---|---|---|
| UC-22 | Gérer les utilisateurs | Administrateur | Comptes créés, suspendus ou réactivés |
| UC-23 | Gérer les clients | Administrateur | Fiches clients créées et modifiées |
| UC-24 | Consulter les statistiques | Administrateur | Indicateurs par période et exports CSV |
| UC-25 | Consulter le journal d'activité | Administrateur | Actions tracées avec auteur et date |

## 6.2 Diagrammes de cas d'utilisation

Les diagrammes présentent les acteurs et les cas d'utilisation sans les relations `<<include>>` et `<<extend>>`, qui sont reportées dans le tableau 10 pour ne pas surcharger la lecture. Les cinq vues correspondent à l'espace public, à l'espace client, à l'espace pharmacien, à l'espace administrateur et à une vue consolidée.

![Figure 8 — Cas d'utilisation de l'espace public](uml/png/08_uc_public.png){width=14cm}

![Figure 9 — Cas d'utilisation de l'espace client](uml/png/09_uc_client.png){height=20cm}

![Figure 10 — Cas d'utilisation de l'espace pharmacien](uml/png/10_uc_pharmacien.png){height=20cm}

![Figure 11 — Cas d'utilisation de l'espace administrateur](uml/png/11_uc_administrateur.png){height=20cm}

![Figure 12 — Vue consolidée des cas d'utilisation](uml/png/12_uc_global.png){width=14cm}

La vue consolidée ne remplace pas les vues par espace : elle montre les grandes capacités du système et les acteurs qui les déclenchent. Un même cas peut apparaître dans plusieurs vues lorsqu'il est partagé, par exemple la consultation du catalogue ou l'encaissement.

## 6.3 Relations entre cas d'utilisation

**Tableau 10 — Inclusions et extensions**

| Cas source | Relation | Cas cible | Justification |
|---|---|---|---|
| UC-07 Passer une commande | `<<include>>` | UC-06 Gérer son panier | La commande est construite à partir du panier validé |
| UC-07 Passer une commande | `<<extend>>` | UC-08 Téléverser une ordonnance | L'extension n'est obligatoire que si un médicament le requiert |
| UC-09 Payer une commande | `<<include>>` | UC-07 Passer une commande | Un paiement porte toujours sur un lot existant |
| UC-12 Télécharger une facture | `<<extend>>` | UC-11 Consulter ses achats | Le téléchargement prolonge la consultation d'un achat |
| UC-16 Enregistrer une vente | `<<include>>` | UC-20 Éditer une facture | La facture est proposée après la vente |
| UC-17 Traiter les commandes | `<<include>>` | UC-18 Contrôler les ordonnances | Une ligne sur ordonnance exige un contrôle préalable |
| UC-25 Consulter le journal | `<<include>>` | UC-24 Consulter les statistiques | Le journal fournit le détail des actions agrégées |
| UC-24 Consulter les statistiques | `<<extend>>` | UC-25 Consulter le journal | L'utilisateur peut demander le détail d'une période |
| UC-02 Rechercher un médicament | `<<extend>>` | UC-01 Consulter le catalogue | La recherche affine la consultation |

## 6.4 Matrice acteurs / cas d'utilisation

**Tableau 11 — Matrice de couverture des cas d'utilisation**

| Cas | Visiteur | Client | Pharmacien | Administrateur |
|---|:---:|:---:|:---:|:---:|
| UC-01 à UC-02 | Oui | Oui | Oui | Oui |
| UC-03 | Oui | — | — | — |
| UC-04 à UC-05 | Oui | Oui | Oui | Oui |
| UC-06 à UC-13 | — | Oui | — | — |
| UC-14 à UC-21 | — | — | Oui | Partiel |
| UC-22 à UC-25 | — | — | — | Oui |

Les mentions « Partiel » correspondent aux droits réellement accordés : l'administrateur gère le catalogue, le stock, les clients, le tableau de bord, les statistiques et le journal, mais il ne peut ni enregistrer une vente, ni traiter une commande, ni contrôler une ordonnance. Ces restrictions sont volontaires et traduites dans `AccessControl`.

## 6.5 Fiches détaillées

Les fiches ci-dessous décrivent les scénarios nominaux et les variantes significatives. Elles constituent la base des tests de recette du chapitre 15 et des diagrammes de séquence du chapitre 7. Les références aux règles `RG-xx` renvoient au chapitre 4.

### UC-01 — Consulter le catalogue public

**Acteur principal :** Visiteur. **Acteurs secondaires :** aucun. **Objectif :** consulter les médicaments disponibles sans authentification.

**Préconditions :** l'application est démarrée et la base est accessible. **Déclencheur :** ouverture de l'espace public.

**Scénario nominal :**

1. Le visiteur ouvre l'espace public.
2. Le système charge les médicaments dont le stock est disponible et dont la date d'expiration est valide.
3. Le système affiche le nom, la description, le prix de vente, l'image, la catégorie et le type de vente.
4. Le visiteur parcourt la liste ou sélectionne une catégorie.
5. Le système met à jour la liste affichée.

**Variantes :**

- 2a. Aucun médicament disponible : le système affiche un message explicite et propose de revenir plus tard.
- 4a. Le visiteur saisit un critère de recherche : le scénario se poursuit avec UC-02.
- 5a. La base est indisponible : le système affiche une erreur générique sans exposer de détail technique.

**Postconditions :** aucune donnée n'est modifiée. **Règles :** RG-14, RG-18. **Diagramme :** figure 8.

### UC-03 — Créer un compte client

**Acteur principal :** Visiteur. **Objectif :** disposer d'un compte client actif.

**Préconditions :** l'adresse e-mail n'est pas déjà utilisée. **Déclencheur :** sélection de « Créer un compte ».

**Scénario nominal :**

1. Le visiteur saisit son prénom, son nom, son téléphone, son e-mail, son adresse et son mot de passe.
2. Le système valide les champs obligatoires et le format de l'e-mail.
3. Le système vérifie l'unicité de l'e-mail.
4. Le système hache le mot de passe avec un sel aléatoire de 16 octets.
5. Le système crée l'utilisateur et la fiche client dans une transaction.
6. Le système affiche une confirmation et propose la connexion.

**Variantes :**

- 2a. Un champ obligatoire manque : le système signale le champ concerné.
- 3a. L'e-mail existe déjà : le système refuse la création avec un message générique.
- 5a. L'insertion échoue : la transaction est annulée et aucun compte partiel n'est créé.

**Postconditions :** le compte existe avec le rôle Client et n'est pas suspendu. **Règles :** RG-03, RG-04, RG-05. **Diagramme :** figure 8.

### UC-04 — Se connecter

**Acteur principal :** Tous. **Objectif :** ouvrir une session conforme au rôle.

**Préconditions :** le compte existe. **Déclencheur :** soumission du formulaire de connexion.

**Scénario nominal :**

1. L'utilisateur saisit son e-mail et son mot de passe.
2. Le système recherche l'utilisateur par e-mail.
3. Le système vérifie que le compte n'est pas suspendu.
4. Le système compare le mot de passe au sel et au hachage stockés.
5. Le système ouvre la session et conserve l'utilisateur.
6. Le système affiche l'espace correspondant au rôle.

**Variantes :**

- 2a. L'e-mail est inconnu : le système affiche un message générique.
- 3a. Le compte est suspendu : le système affiche un message spécifique et refuse la session.
- 4a. Le mot de passe est incorrect : le système affiche le même message générique qu'en 2a.
- 6a. Le rôle est inconnu : la session est refusée et l'incident est journalisé.

**Postconditions :** une session est ouverte ou aucune session n'est créée. **Règles :** RG-01 à RG-05. **Diagramme :** figure 13.

### UC-05 — Réinitialiser le mot de passe

**Acteur principal :** Tous. **Objectif :** définir un nouveau mot de passe sans connaître l'ancien.

**Préconditions :** l'utilisateur dispose d'un accès à son e-mail ou le mode simulation est actif. **Déclencheur :** sélection de « Mot de passe oublié ».

**Scénario nominal :**

1. L'utilisateur saisit son adresse e-mail.
2. Le système génère un token aléatoire de 32 octets et le hache en SHA-256.
3. Le système enregistre le hachage avec une expiration de 30 minutes et un indicateur non utilisé.
4. Le système envoie un lien contenant le token en clair par SMTP.
5. L'utilisateur ouvre le lien, saisit le token et un nouveau mot de passe.
6. Le système vérifie que le token existe, n'est pas expiré et n'a pas été utilisé.
7. Le système enregistre le nouveau mot de passe haché et marque le token utilisé.

**Variantes :**

- 1a. L'e-mail est inconnu : le système affiche une réponse générique pour ne pas révéler l'existence du compte.
- 4a. La configuration SMTP est absente : le code est affiché dans une alerte JavaFX, en mode simulation.
- 6a. Le token est expiré ou déjà utilisé : le système refuse et invite à recommencer.
- 7a. Le mot de passe est vide : le système refuse. La longueur minimale actuelle est de 2 caractères (LIM-01).

**Postconditions :** le mot de passe est modifié et le token est consommé. **Règles :** RG-06 à RG-08. **Diagramme :** figure 20.

### UC-06 — Gérer son panier

**Acteur principal :** Client. **Objectif :** préparer une commande.

**Préconditions :** le client est authentifié. **Déclencheur :** ajout d'un médicament depuis le catalogue.

**Scénario nominal :**

1. Le client consulte le catalogue.
2. Le client ajoute un médicament avec la quantité souhaitée.
3. Le système vérifie que le médicament est disponible et non expiré.
4. Le système ajoute la ligne au panier.
5. Le client peut modifier la quantité ou retirer une ligne.
6. Le système recalcule le montant indicatif du panier.

**Variantes :**

- 3a. Le stock est insuffisant : le système refuse l'ajout et indique la quantité disponible.
- 5a. La quantité est ramenée à zéro : la ligne est supprimée.
- 6a. Le panier est vide : le bouton de commande est désactivé.

**Postconditions :** le panier contient des lignes valides ou est vide. **Règles :** RG-39, RG-40. **Diagramme :** figure 9.

### UC-07 — Passer une commande

**Acteur principal :** Client. **Objectif :** créer un lot de réservations.

**Préconditions :** le panier contient au moins une ligne. **Déclencheur :** validation du panier.

**Scénario nominal :**

1. Le client vérifie les lignes et les quantités.
2. Le système contrôle chaque ligne : stock, expiration et quantité strictement positive.
3. Si un médicament est de type Ordonnance, le système exige une ordonnance validée ou téléversée.
4. Le système crée un identifiant de lot et une réservation `En attente` par ligne.
5. Le système affiche le numéro `R-xxxxx` et la confirmation de transmission.

**Variantes :**

- 2a. Une ligne est invalide : le système refuse la commande et identifie la ligne.
- 3a. L'ordonnance manque : le système propose UC-08 et n'enregistre pas le lot.
- 4a. L'insertion échoue : le lot complet est annulé, aucune ligne orpheline n'est créée.

**Postconditions :** un lot de réservations en attente existe. **Règles :** RG-37 à RG-41. **Diagramme :** figure 15.

### UC-08 — Téléverser une ordonnance

**Acteur principal :** Client. **Objectif :** joindre une prescription à une commande.

**Préconditions :** le client est authentifié. **Déclencheur :** sélection d'un fichier par le client.

**Scénario nominal :**

1. Le client sélectionne un fichier PDF, JPG ou PNG.
2. Le système vérifie la présence du fichier, sa taille inférieure ou égale à 5 Mo et son extension.
3. Le système contrôle la signature binaire du fichier.
4. Le système sécurise le nom d'origine.
5. Le système enregistre le contenu, le type MIME, la taille et la date.
6. Le système crée l'ordonnance au statut `En attente` et l'affiche dans la commande.

**Variantes :**

- 1a. Le fichier est vide ou absent : le système refuse.
- 2a. Le fichier dépasse 5 Mo : le système refuse et indique la limite.
- 3a. La signature ne correspond pas à l'extension : le système refuse pour éviter un fichier déguisé.
- 5a. L'écriture échoue : aucune ordonnance partielle n'est conservée.

**Postconditions :** une ordonnance en attente est disponible pour le pharmacien. **Règles :** RG-58 à RG-60. **Diagramme :** figure 9.

### UC-09 — Payer une commande

**Acteur principal :** Client. **Acteurs secondaires :** Pharmacien ou Administrateur pour les espèces. **Objectif :** régler un lot traité.

**Préconditions :** le lot est entièrement traité, non vendu et comporte au moins une ligne confirmée. **Déclencheur :** sélection de « Payer ».

**Scénario nominal :**

1. Le client choisit un moyen : Wave, Orange Money ou espèces.
2. Le système vérifie qu'il est propriétaire du lot et qu'aucun paiement n'existe déjà.
3. Le système fige les prix manquants et calcule le montant à payer.
4. Le système crée un paiement `EN_ATTENTE` avec une référence `PAY-xxxxx-XXXXXXXX`.
5. Pour un paiement mobile, le client confirme la simulation avant 15 minutes ; pour les espèces, le pharmacien confirme l'encaissement.
6. Le système passe le paiement à `CONFIRME` et prépare la facture `FAC-R-xxxxx`.

**Variantes :**

- 1a. Le moyen est inconnu : le système refuse (RG-48).
- 2a. Le lot n'est pas entièrement traité : le système refuse et indique les lignes en attente.
- 2b. Un paiement existe déjà : le système affiche son statut au lieu d'en créer un second.
- 5a. Le paiement mobile expire : il passe à `EXPIRE` et la commande doit être relancée.
- 5b. Le client tente de confirmer un paiement espèces : le système refuse, la permission `ENCAISSER_PAIEMENT` est requise.

**Postconditions :** un paiement confirmé existe et la vente de retrait est autorisée. **Règles :** RG-48 à RG-57. **Diagrammes :** figures 17 et 18.

### UC-10 — Suivre ses réservations

**Acteur principal :** Client. **Objectif :** connaître l'état de ses demandes.

**Préconditions :** le client est authentifié. **Déclencheur :** ouverture de l'écran « Mes réservations ».

**Scénario nominal :**

1. Le système charge les lots du client.
2. Le système calcule pour chaque lot le nombre de lignes, les statuts et les montants.
3. Le système affiche les numéros `R-xxxxx`, les dates et les statuts.
4. Le client sélectionne un lot pour en voir le détail.
5. Le système affiche les lignes, l'ordonnance éventuelle et le paiement associé.

**Variantes :**

- 1a. Le client n'a aucune réservation : un message vide est affiché.
- 4a. Le lot appartient à un autre client : l'accès est refusé (RG-75).
- 3a. Une ligne a expiré : elle apparaît `Annulée` avec sa date.

**Postconditions :** aucune modification. **Règles :** RG-45, RG-75. **Diagramme :** figure 9.

### UC-12 — Télécharger une facture

**Acteur principal :** Client. **Objectif :** obtenir le PDF d'une facture de vente ou de commande.

**Préconditions :** la facture existe ou peut être créée à la demande. **Déclencheur :** sélection de « Télécharger la facture ».

**Scénario nominal :**

1. Le client sélectionne un achat ou une commande.
2. Le système vérifie que la donnée appartient au client.
3. Le système charge ou crée la facture correspondante.
4. Le système génère le PDF avec l'identité de l'officine et les lignes.
5. Le système propose le fichier et marque la facture éditée si la génération réussit.

**Variantes :**

- 2a. La donnée appartient à un autre client : le système refuse sans révéler son existence.
- 3a. Aucune ligne n'est facturable : la facture de commande n'est pas créée (RG-70).
- 4a. La génération échoue : la facture reste non éditée et l'erreur est signalée.

**Postconditions :** le PDF est téléchargé ; `editee` et `dateEdition` sont renseignés en cas de succès. **Règles :** RG-66 à RG-71. **Diagramme :** figure 9.

### UC-13 — Gérer son profil

**Acteur principal :** Client. **Objectif :** mettre à jour ses coordonnées.

**Préconditions :** le client est authentifié. **Déclencheur :** ouverture de « Mon profil ».

**Scénario nominal :**

1. Le système affiche les données actuelles du client.
2. Le client modifie son prénom, son nom, son téléphone ou son adresse.
3. Le système valide les champs et conserve l'e-mail obligatoire.
4. Le système enregistre les modifications.
5. Le système affiche une confirmation.

**Variantes :**

- 3a. L'e-mail est vide : le système refuse.
- 4a. L'écriture échoue : aucune modification partielle n'est conservée.

**Postconditions :** le profil est à jour. **Règles :** RG-05, RG-75. **Diagramme :** figure 9.

### UC-14 — Gérer le catalogue

**Acteur principal :** Pharmacien ou Administrateur. **Objectif :** maintenir les médicaments, catégories et fournisseurs.

**Préconditions :** l'utilisateur possède `GERER_CATALOGUE`. **Déclencheur :** ouverture de l'écran Catalogue.

**Scénario nominal :**

1. Le système affiche la liste des médicaments et les filtres.
2. L'utilisateur crée ou modifie un médicament.
3. Le système valide les champs, les prix, les dates et les références.
4. Le système enregistre le médicament et, si nécessaire, son stock initial.
5. L'utilisateur peut créer ou modifier une catégorie ou un fournisseur.

**Variantes :**

- 3a. La date d'expiration précède la fabrication : le système refuse (RG-10).
- 4a. Le fournisseur ou la catégorie est absent : le système refuse.
- 5a. La suppression est demandée alors que des médicaments existent : le système refuse (RG-12, RG-13).

**Postconditions :** le catalogue est cohérent. **Règles :** RG-09 à RG-14. **Diagramme :** figure 10.

### UC-15 — Gérer le stock

**Acteur principal :** Pharmacien ou Administrateur. **Objectif :** enregistrer les mouvements de stock.

**Préconditions :** l'utilisateur possède `GERER_STOCK`. **Déclencheur :** ouverture de l'écran Stock.

**Scénario nominal :**

1. L'utilisateur sélectionne un médicament.
2. L'utilisateur choisit une entrée, une sortie ou une sortie pour péremption.
3. L'utilisateur saisit une quantité strictement positive.
4. Le système met à jour la quantité disponible.
5. Le système enregistre un mouvement avec le type, la quantité et la date.
6. Le système recalcule les alertes et journalise l'opération.

**Variantes :**

- 3a. La quantité est nulle ou négative : le système refuse (RG-16).
- 4a. La sortie dépasse le stock : le système refuse.
- 5a. Le mouvement échoue : la quantité n'est pas modifiée.

**Postconditions :** le stock et l'historique sont cohérents. **Règles :** RG-15 à RG-23. **Diagramme :** figures 3 et 26.

### UC-16 — Enregistrer une vente au comptoir

**Acteur principal :** Pharmacien. **Objectif :** vendre un ou plusieurs médicaments à un client.

**Préconditions :** le pharmacien possède `ENREGISTRER_VENTE`. **Déclencheur :** validation de l'écran de vente.

**Scénario nominal :**

1. Le pharmacien sélectionne le client.
2. Le pharmacien ajoute une ou plusieurs lignes avec le médicament, la quantité et le prix.
3. Le système vérifie la permission, la quantité, le prix et l'expiration.
4. Pour un médicament sur ordonnance, le système exige `ordonnanceVerifiee = true`.
5. Pour une ligne issue d'une réservation, le système vérifie le client, la quantité, le prix et le paiement confirmé.
6. Le système enregistre la vente, les lignes, les mouvements de stock, la clôture des réservations et la facture dans une transaction.
7. Le système affiche le ticket et propose la facture PDF.

**Variantes :**

- 3a. Une quantité est nulle : refus (RG-26).
- 3b. Un prix est négatif : refus (RG-27).
- 3c. Le médicament est expiré : refus (RG-28).
- 4a. L'ordonnance n'est pas vérifiée : refus (RG-29).
- 5a. Le paiement n'est pas confirmé : refus (RG-33, RG-57).
- 6a. Une écriture échoue : la transaction est annulée intégralement (RG-35).

**Postconditions :** la vente est enregistrée, le stock décrémenté et la facture disponible. **Règles :** RG-24 à RG-36. **Diagrammes :** figures 14, 19 et 24.

### UC-17 — Traiter les commandes clients

**Acteur principal :** Pharmacien. **Objectif :** confirmer ou refuser les lignes en attente.

**Préconditions :** le pharmacien possède `GERER_RESERVATION`. **Déclencheur :** ouverture de l'écran des commandes.

**Scénario nominal :**

1. Le système exécute le contrôle d'expiration à 3 heures.
2. Le système affiche les lots et leurs lignes en attente.
3. Le pharmacien sélectionne une ligne.
4. Le système vérifie le stock, l'expiration et, si nécessaire, l'ordonnance.
5. Le pharmacien confirme ou refuse la ligne.
6. Le système met à jour le statut, fige le prix et la date de validation en cas de confirmation.
7. Lorsque toutes les lignes sont traitées, le système propose le paiement au client.

**Variantes :**

- 1a. Une ligne a plus de 3 heures et le lot n'a pas de paiement bloquant : elle passe à `Annulée`.
- 4a. Le stock est insuffisant : la confirmation est refusée.
- 4b. L'ordonnance n'est pas valide : la confirmation est refusée.
- 5a. Le pharmacien retire une ligne confirmée d'une vente : elle passe à `Refusée` sauf paiement bloquant.

**Postconditions :** les statuts des lignes sont à jour et les prix confirmés sont figés. **Règles :** RG-42 à RG-47. **Diagrammes :** figures 16 et 25.

### UC-18 — Contrôler une ordonnance

**Acteur principal :** Pharmacien. **Objectif :** valider ou refuser une prescription.

**Préconditions :** le pharmacien possède `GERER_ORDONNANCE` ; l'ordonnance est `En attente`. **Déclencheur :** ouverture d'une ordonnance.

**Scénario nominal :**

1. Le pharmacien consulte le fichier et les informations du client.
2. Le pharmacien vérifie la lisibilité et la cohérence de la prescription.
3. Le pharmacien valide ou refuse.
4. Le système enregistre le statut, le pharmacien contrôleur et la date de contrôle.
5. Le système journalise l'action.

**Variantes :**

- 1a. Le fichier est illisible : le pharmacien refuse et peut demander un nouveau téléversement.
- 3a. L'ordonnance n'est plus en attente : le système refuse l'action.
- 4a. L'écriture échoue : le statut reste inchangé.

**Postconditions :** l'ordonnance est définitivement validée ou refusée. **Règles :** RG-61 à RG-65. **Diagramme :** figure 16.

### UC-22 — Gérer les utilisateurs

**Acteur principal :** Administrateur. **Objectif :** administrer les comptes et les suspensions.

**Préconditions :** l'administrateur possède `GERER_UTILISATEURS`. **Déclencheur :** ouverture de l'écran Utilisateurs.

**Scénario nominal :**

1. Le système affiche les utilisateurs et leur rôle.
2. L'administrateur crée un pharmacien ou un client, ou sélectionne un compte existant.
3. Le système valide les champs et l'unicité de l'e-mail.
4. Le système crée ou met à jour l'utilisateur et sa spécialisation.
5. L'administrateur suspend ou réactive un compte.
6. Le système enregistre le nouvel état et journalise l'action.

**Variantes :**

- 2a. Le rôle demandé n'est pas autorisé : le système refuse.
- 4a. L'e-mail existe déjà : le système refuse.
- 5a. L'administrateur tente de supprimer un compte : l'opération n'est pas exposée, la suspension est proposée (RG-74).

**Postconditions :** les comptes sont à jour et les suspensions sont effectives à la connexion. **Règles :** RG-02, RG-05, RG-72, RG-74. **Diagramme :** figure 11.


# 7. Diagrammes de séquence

## 7.1 Lecture des diagrammes

Les huit diagrammes de séquence décrivent les interactions les plus structurantes du système. Ils suivent la convention suivante : un acteur déclenche une opération depuis une vue JavaFX, le contrôleur transmet la demande au service métier, le service applique les permissions et les règles, puis sollicite un ou plusieurs DAO. Les retours sont représentés par des flèches en pointillés. Les traitements internes au service sont figurés par des auto-messages lorsqu'ils portent une décision métier importante.

Les diagrammes ne prétendent pas reproduire chaque appel de méthode. Ils mettent en évidence l'ordre des contrôles, les points d'échec et les effets persistants. Les numéros d'étape renvoient aux scénarios des fiches détaillées du chapitre 6.

## 7.2 Authentification

La connexion commence par la recherche de l'utilisateur par e-mail. Le service vérifie ensuite la suspension avant de comparer le mot de passe. Ce choix est volontaire : un compte suspendu ne doit pas révéler si son mot de passe est correct. La comparaison utilise le sel stocké et `MessageDigest.isEqual`. En cas de succès, `SessionManager` conserve l'utilisateur et le contrôleur ouvre l'espace correspondant au rôle.

![Figure 13 — Séquence de connexion](uml/png/13_seq_connexion.png){width=16.4cm}

Le message d'échec est identique pour un e-mail inconnu et un mot de passe incorrect (RG-01). La distinction n'est faite que pour un compte suspendu, car l'utilisateur doit comprendre qu'il doit contacter l'administrateur (RG-02).

## 7.3 Vente au comptoir

La vente au comptoir est l'opération la plus contrôlée. Le service vérifie la permission `ENREGISTRER_VENTE`, puis valide chaque ligne : quantité strictement positive, prix non négatif, médicament non expiré et, pour un produit sur ordonnance, indicateur de vérification. Les lignes issues d'une réservation subissent des contrôles supplémentaires : appartenance du client, égalité de quantité et de prix, paiement confirmé.

![Figure 14 — Séquence d'enregistrement d'une vente au comptoir](uml/png/14_seq_vente_comptoir.png){width=16.4cm}

Une fois les contrôles passés, la vente, les lignes, les mouvements de stock, la clôture des réservations et la facture sont écrits dans une même transaction. Si une écriture échoue, l'ensemble est annulé (RG-35). Le diagramme montre la création de la vente avant les mouvements, mais l'ordre exact dépend des DAO ; l'important est l'atomicité.

## 7.4 Commande client

La commande est créée à partir du panier. Le service vérifie d'abord la disponibilité et l'expiration de chaque médicament. Si au moins un produit est de type Ordonnance, il exige une ordonnance conforme. Le lot est ensuite créé avec une ligne par médicament, toutes au statut `En attente`. Le numéro `R-xxxxx` est dérivé de l'identifiant du lot.

![Figure 15 — Séquence de création d'une commande client](uml/png/15_seq_commande_client.png){width=16.4cm}

Le stock n'est pas réservé à la création de la commande (RG-21). Deux clients peuvent donc demander le même produit ; le pharmacien arbitre au moment de la confirmation. Ce choix évite de bloquer du stock pour des demandes non confirmées, mais il impose de vérifier la disponibilité deux fois : à la création et à la confirmation.

## 7.5 Contrôle d'une ordonnance

Le pharmacien ouvre une ordonnance en attente, consulte le fichier, puis valide ou refuse. Le service vérifie la permission `GERER_ORDONNANCE`, recharge l'ordonnance et contrôle qu'elle est toujours en attente. La validation renseigne le pharmacien contrôleur et la date. Le refus est définitif : l'ordonnance ne pourra plus servir à confirmer une réservation.

![Figure 16 — Séquence de validation d'une ordonnance](uml/png/16_seq_validation_ordonnance.png){width=16.4cm}

Le contrôle est journalisé. Le journal conserve l'auteur et la date, mais jamais le contenu binaire de l'ordonnance. La consultation du fichier est une action distincte, qui peut elle aussi être tracée.

## 7.6 Paiement mobile

Le paiement mobile est une simulation. Le client choisit Wave ou Orange Money, le service vérifie qu'il est propriétaire d'un lot entièrement traité, non vendu et comportant au moins une ligne confirmée. Il fige les prix manquants, crée un paiement `EN_ATTENTE` avec une expiration de 15 minutes et une référence unique. La confirmation est faite par le client avant expiration ; aucun appel réel à une passerelle n'est effectué.

![Figure 17 — Séquence d'initiation et de confirmation d'un paiement mobile](uml/png/17_seq_paiement_mobile.png){width=16.4cm}

Un paiement expiré ne peut plus être confirmé. Le client doit relancer la commande, ce qui crée un nouveau paiement. Le lien vers la facture de commande est préparé dès l'initiation, mais la facture n'est acquittée qu'après confirmation.

## 7.7 Encaissement en espèces

Le paiement en espèces est confirmé par le pharmacien ou l'administrateur, jamais par le client. Le service vérifie la permission `ENCAISSER_PAIEMENT`, charge le paiement du lot et refuse si un paiement mobile est déjà confirmé. Sinon, il passe le paiement à `CONFIRME`, enregistre le pharmacien encaisseur et prépare la facture acquittée.

![Figure 18 — Séquence d'encaissement d'un paiement en espèces](uml/png/18_seq_encaissement_especes.png){width=16.4cm}

Un paiement espèces créé en attente expire après 24 heures (RG-52). Cette tolérance permet au client de retirer sa commande le lendemain, tout en évitant qu'un paiement reste indéfiniment ouvert.

## 7.8 Vente d'une commande

La vente d'une commande est une vente au comptoir particulière : elle porte sur un lot payé. Le service charge les réservations confirmées, vérifie que le paiement est `CONFIRME`, puis contrôle le client, la quantité et le prix figé de chaque ligne. Il enregistre la vente avec `issueCommande = true`, décrémente le stock, passe les réservations à `Vendue`, lie le paiement à la vente et crée la facture.

![Figure 19 — Séquence de vente d'une commande payée](uml/png/19_seq_vente_commande.png){width=16.4cm}

Une ligne confirmée ne peut être vendue partiellement, à un autre client ou à un autre prix (RG-47). Si le pharmacien retire une ligne de la vente, elle passe à `Refusée`, sauf si un paiement en attente ou confirmé interdit ce retrait (RG-34).

## 7.9 Réinitialisation du mot de passe

La réinitialisation repose sur un token aléatoire de 32 octets, haché en SHA-256. Le token en clair n'est jamais stocké : seul son hachage est conservé, avec une expiration de 30 minutes et un indicateur d'utilisation. Si la configuration SMTP est complète, un lien est envoyé ; sinon, le code est affiché dans une alerte JavaFX.

![Figure 20 — Séquence de réinitialisation du mot de passe](uml/png/20_seq_reinitialisation.png){width=16.4cm}

La réponse à la demande est générique, que l'e-mail existe ou non. Cette précaution évite l'énumération des comptes. À la soumission du nouveau mot de passe, le service vérifie le token, le marque utilisé et enregistre le nouveau hachage.

# 8. Diagrammes d'états

## 8.1 Objet et conventions

Trois objets possèdent un cycle de vie suffisamment riche pour justifier un diagramme d'états : la réservation, le paiement et l'ordonnance. Les diagrammes représentent les états observables et les transitions autorisées. Les gardes et les actions sont indiquées sur les transitions. Les états définis dans le code mais jamais atteints sont signalés dans le texte, sans être représentés comme des transitions artificielles.

## 8.2 Cycle de vie d'une réservation

Une réservation naît au statut `En attente`. Le pharmacien peut la confirmer ou la refuser. Une ligne non traitée depuis plus de 3 heures passe à `Annulée`, sauf si le lot possède un paiement en attente ou confirmé. Une ligne confirmée devient `Vendue` lors de la vente de retrait payée. Elle peut aussi passer à `Refusée` si le pharmacien la retire de la vente, sauf si un paiement bloque ce retrait.

![Figure 21 — Diagramme d'états d'une réservation](uml/png/21_etat_reservation.png){width=14cm}

**Tableau 12 — Transitions de la réservation**

| État source | Événement | Garde | État cible | Effet |
|---|---|---|---|---|
| — | Création de la ligne | Quantité > 0, stock suffisant, produit non expiré | En attente | Date de réservation renseignée |
| En attente | Confirmation | Stock suffisant, ordonnance valide si requise | Confirmée | Prix figé, date de validation |
| En attente | Refus | Aucune | Refusée | Ligne non facturable |
| En attente | Expiration 3 h | Aucun paiement EN_ATTENTE ou CONFIRME | Annulée | Ligne retirée du traitement |
| Confirmée | Vente de retrait | Paiement CONFIRME, client et prix conformes | Vendue | Stock décrémenté, ligne facturée |
| Confirmée | Retrait de la vente | Aucun paiement bloquant | Refusée | Ligne retirée de la vente |
| Vendue | Fin de cycle | — | — | Aucun retour possible |

La réservation ne possède pas d'état « payée » distinct. Le paiement est porté par le lot, pas par la ligne. Cette séparation évite de dupliquer l'information de paiement sur chaque réservation et permet à un lot de contenir des lignes confirmées et des lignes refusées.

## 8.3 Cycle de vie d'un paiement

Un paiement est créé `EN_ATTENTE`. Il devient `CONFIRME` par confirmation mobile simulée ou par encaissement en espèces. Il devient `EXPIRE` après 15 minutes pour un paiement mobile ou 24 heures pour un paiement en espèces. Un paiement confirmé autorise la vente ; un paiement expiré oblige à relancer la commande.

![Figure 22 — Diagramme d'états d'un paiement](uml/png/22_etat_paiement.png){width=12cm}

**Tableau 13 — Transitions du paiement**

| État source | Événement | Garde | État cible | Effet |
|---|---|---|---|---|
| — | Initiation | Lot traité, non vendu, au moins une ligne confirmée | EN_ATTENTE | Référence et expiration créées |
| EN_ATTENTE | Confirmation mobile | Client propriétaire, avant expiration, simulation | CONFIRME | Date de confirmation |
| EN_ATTENTE | Encaissement espèces | Permission ENCAISSER_PAIEMENT | CONFIRME | Pharmacien encaisseur |
| EN_ATTENTE | Expiration mobile | 15 minutes écoulées | EXPIRE | Paiement inutilisable |
| EN_ATTENTE | Expiration espèces | 24 heures écoulées | EXPIRE | Paiement inutilisable |
| CONFIRME | Vente de retrait | Réservations confirmées | — | Lien vers la vente |

Les statuts `ANNULE` et `ECHOUE` sont déclarés dans `Paiement` mais ne sont jamais produits par les services actuels (RG-56, LIM-08). Ils sont conservés pour une évolution future, notamment l'annulation d'une commande ou l'échec d'une passerelle réelle.

## 8.4 Cycle de vie d'une ordonnance

Une ordonnance est créée `En attente` après téléversement. Le pharmacien la valide ou la refuse. La validation permet de l'utiliser pour confirmer des réservations ; le refus interdit définitivement cet usage. Une ordonnance validée ne peut pas être remise en attente.

![Figure 23 — Diagramme d'états d'une ordonnance](uml/png/23_etat_ordonnance.png){width=11cm}

**Tableau 14 — Transitions de l'ordonnance**

| État source | Événement | Garde | État cible | Effet |
|---|---|---|---|---|
| — | Téléversement | PDF/JPG/PNG, ≤ 5 Mo, signature valide | En attente | Contenu, MIME et date enregistrés |
| En attente | Validation | Permission GERER_ORDONNANCE | Validée | Pharmacien et date de contrôle |
| En attente | Refus | Permission GERER_ORDONNANCE | Refusée | Usage interdit |
| Validée | Rattachement | Réservation non encore confirmée | — | Ordonnance liée au lot |
| Refusée | Fin de cycle | — | — | Aucun retour possible |

# 9. Diagrammes d'activités

## 9.1 Portée

Les diagrammes d'activités décrivent trois processus opérationnels : la vente au comptoir, le traitement d'une commande et le réapprovisionnement. Ils complètent les séquences en montrant les décisions et les chemins d'échec, sans entrer dans le détail des appels de méthodes.

## 9.2 Vente au comptoir

Le processus commence par l'identification du client et la saisie des lignes. Les contrôles sont regroupés dans une partition « Système — contrôles » : permission, quantité, prix, expiration, ordonnance. Les échecs conduisent à un refus motivé et à l'arrêt du processus. Une fois les contrôles passés, la partition « Système — transaction » crée la vente, décrémente le stock, enregistre les mouvements, clôture les réservations et crée la facture.

![Figure 24 — Activité de vente au comptoir](uml/png/24_act_vente_comptoir.png){width=15.5cm}

Le diagramme montre deux issues d'échec avant la transaction : une ligne invalide et une ordonnance non vérifiée. Les erreurs de stock ou de paiement d'une réservation sont traitées dans la même phase de contrôle, mais elles ne sont pas toutes représentées pour ne pas surcharger la lecture. Elles sont décrites dans les règles RG-31 à RG-35.

## 9.3 Traitement d'une commande

Le processus démarre par la liste des lignes en attente. Le contrôle d'expiration à 3 heures est exécuté en premier. Une ligne expirée sans paiement bloquant est annulée. Sinon, le pharmacien examine le stock, l'expiration et l'ordonnance. Il confirme ou refuse la ligne. Lorsque toutes les lignes du lot sont traitées, le système propose le paiement au client.

![Figure 25 — Activité de traitement d'une commande](uml/png/25_act_traitement_commande.png){width=14cm}

Le traitement est itératif : le pharmacien peut traiter les lignes d'un lot en plusieurs passages. Le système ne propose le paiement que lorsque aucune ligne n'est encore en attente. Une ligne confirmée fige son prix ; une ligne refusée ne peut plus être payée.

## 9.4 Réapprovisionnement et sorties de stock

Le processus de réapprovisionnement couvre trois opérations : l'entrée de stock, la sortie manuelle et la sortie pour péremption. L'utilisateur choisit le médicament et le type d'opération, saisit la quantité, puis le système vérifie qu'elle est strictement positive. Il met à jour le stock, enregistre le mouvement, recalcule les alertes et journalise l'opération.

![Figure 26 — Activité de réapprovisionnement et de sortie de stock](uml/png/26_act_reapprovisionnement.png){width=13cm}

La sortie pour péremption solde le stock restant d'un produit périmé (RG-22). Elle ne passe pas par le circuit de vente et ne crée pas de facture. L'entrée de stock peut correspondre à une réception manuelle ; elle ne provient pas d'une commande fournisseur, fonctionnalité hors périmètre.


# 10. Architecture logicielle et composants

## 10.1 Architecture en couches

L'application suit une architecture en couches inspirée du modèle MVC. La couche présentation regroupe les vues FXML et les 28 contrôleurs JavaFX. La couche métier contient 22 services qui portent les règles de gestion, les permissions et les transactions. La couche persistance expose 17 interfaces DAO et leurs 17 implémentations JDBC. La couche domaine contient 33 modèles et records. Les utilitaires transverses — sécurité, session, PDF, CSV, e-mail, QR code, images — sont regroupés dans 26 classes.

Le projet comporte 149 fichiers Java et 28 fichiers FXML. L'application est un client lourd : elle s'exécute sur le poste de l'officine et se connecte directement à MySQL par JDBC. Il n'y a pas de serveur applicatif intermédiaire ni d'API REST. Ce choix simplifie le déploiement d'une officine unique, mais il concentre la logique et la connexion base dans le poste client.

## 10.2 Composants

Le diagramme de composants présente les grands blocs et leurs dépendances. La présentation ne dialogue jamais directement avec les DAO : elle passe par les services. Les services vérifient les permissions avec `AccessControl` et manipulent les modèles. Les implémentations DAO traduisent les appels en SQL et utilisent `ConnexionBD` pour obtenir une connexion MySQL.

![Figure 27 — Diagramme de composants](uml/png/27_composants.png){width=16.4cm}

Le planificateur d'expiration est un composant interne qui s'exécute toutes les 30 secondes. Il appelle `ReservationService` pour annuler les lignes non traitées depuis plus de 3 heures, sauf si un paiement en attente ou confirmé bloque l'annulation. Il ne possède pas d'interface utilisateur.

**Tableau 15 — Composants et responsabilités**

| Composant | Nature | Responsabilité | Dépendances |
|---|---|---|---|
| Vues JavaFX / FXML | Présentation | Afficher les écrans, collecter les saisies, appliquer les styles | Contrôleurs, modèles |
| Contrôleurs | Présentation | Traduire les actions utilisateur en appels de services | Services, session, modèles |
| Services métier | Métier | Appliquer les règles, les permissions, les transactions | DAO, modèles, utilitaires |
| Contrôle d'accès | Métier | Vérifier les permissions par rôle | Modèles, session |
| Planificateur d'expiration | Métier | Annuler les réservations expirées toutes les 30 s | ReservationService |
| Interfaces DAO | Persistance | Définir les contrats de lecture et d'écriture | Modèles |
| Implémentations JDBC | Persistance | Exécuter les requêtes, gérer les transactions | Interfaces DAO, connexion |
| Connexion MySQL | Persistance | Fournir les connexions et les paramètres JDBC | MySQL |
| Modèles et records | Domaine | Porter les données et les projections | Aucune |
| Sécurité et session | Utilitaire | Hachage, sel, tokens, utilisateur courant | Modèles |
| PDF, CSV, e-mail, QR | Utilitaire | Produire les exports, envoyer les messages, générer les QR | Bibliothèques |
| MySQL 8 | Infrastructure | Persister les 18 tables InnoDB | — |
| SMTP | Infrastructure | Transporter les e-mails de réinitialisation | — |
| Système de fichiers | Infrastructure | Stocker les PDF et images exportés | — |

## 10.3 Règles de dépendance

Les dépendances autorisées vont de la présentation vers le métier, puis vers la persistance et le domaine. Une vue ne doit pas importer un DAO ; un contrôleur ne doit pas exécuter de SQL. Les services peuvent dépendre de plusieurs DAO et d'utilitaires. Les modèles ne dépendent d'aucune couche technique.

Le contrôle d'accès est appliqué dans les services, pas seulement dans les contrôleurs. Cette double barrière est essentielle : masquer un bouton ne protège pas une opération. `AccessControl.exiger` lève une exception si la permission manque, et cette exception est traduite en message utilisateur par le contrôleur.

## 10.4 Gestion des transactions

Les opérations critiques sont transactionnelles : création d'un utilisateur et de sa spécialisation, enregistrement d'une vente avec ses lignes, ses mouvements, ses réservations et sa facture, création d'un lot de réservations, confirmation d'un paiement. Les DAO reçoivent une connexion ouverte par le service, ce qui permet de valider ou d'annuler l'ensemble.

Les lectures ne sont pas transactionnelles au sens fort. Elles peuvent voir des données en cours de modification, mais les contraintes d'intégrité et les vérifications de statut empêchent les incohérences majeures. Les traitements concurrents sur un même lot sont arbitrés par les mises à jour conditionnelles et les contraintes d'unicité.

# 11. Modèle de données et persistance

## 11.1 Principes

La base est MySQL 8 avec le moteur InnoDB. Le schéma comporte 18 tables : `UTILISATEUR`, `CLIENT`, `PHARMACIEN`, `ADMINISTRATEUR`, `TOKEN_REINITIALISATION`, `CATEGORIE`, `FOURNISSEUR`, `MEDICAMENT`, `STOCK`, `MOUVEMENT`, `LOTRESERVATION`, `RESERVATION`, `ORDONNANCE`, `VENTE`, `DETAILVENTE`, `FACTURE`, `PAIEMENT` et `JOURNALACTIVITE`.

Le projet ne fournit pas de script complet de création du schéma. Il contient des migrations ciblées (`migration_paiement.sql`, `migration_facture_commande.sql`, `migration_suspension_client.sql`, `migration_token_reinitialisation.sql`), des scénarios de données et un jeu de données de test (`seed_test_data.sql`). Cette absence de script unique est une limite de livraison (LIM-05).

**Tableau 16 — Tables de la base de données**

| Table | Clé principale | Rôle | Points d'intégrité |
|---|---|---|---|
| UTILISATEUR | IDUTIL | Identité, e-mail, mot de passe haché | E-mail unique, champs obligatoires |
| CLIENT | IDCL | Spécialisation client, adresse, suspension | FK vers UTILISATEUR |
| PHARMACIEN | IDPH | Spécialisation pharmacien, numéro d'ordre | FK vers UTILISATEUR |
| ADMINISTRATEUR | IDADMIN | Spécialisation administrateur | FK vers UTILISATEUR |
| TOKEN_REINITIALISATION | IDTOKEN | Hachage du token, expiration, usage | FK vers UTILISATEUR |
| CATEGORIE | IDCAT | Libellé de catégorie | Libellé unique |
| FOURNISSEUR | IDFOUR | Coordonnées du fournisseur | — |
| MEDICAMENT | IDMED | Catalogue, prix, dates, type de vente | FK catégorie et fournisseur |
| STOCK | IDSTOCK | Quantité disponible par médicament | FK médicament, quantité ≥ 0 |
| MOUVEMENT | IDMOUV | Historique des variations de stock | FK stock, quantité > 0 |
| LOTRESERVATION | IDLOT | Entête de lot de commande | — |
| RESERVATION | IDRES | Ligne de commande, statut, prix figé | FK lot, client, médicament, ordonnance |
| ORDONNANCE | IDORD | Fichier, MIME, taille, statut, contrôle | FK client, pharmacien |
| VENTE | IDVENTE | Entête de vente, client, pharmacien, total | FK client et pharmacien |
| DETAILVENTE | IDDETAIL | Ligne de vente, quantité, prix, montant | FK vente, médicament, réservation |
| FACTURE | IDFACT | Facture de vente, numéro, édition | FK vente, numéro unique |
| PAIEMENT | IDPAY | Paiement de lot, moyen, statut, référence | UNQ lot, UNQ référence, FK client |
| JOURNALACTIVITE | IDJOURNAL | Trace des actions | FK utilisateur |

## 11.2 Relations et contraintes

Les relations principales sont portées par des clés étrangères. La table `CLIENT`, `PHARMACIEN` et `ADMINISTRATEUR` partagent la clé de `UTILISATEUR`, ce qui matérialise l'héritage. La table `RESERVATION` référence le lot, le client, le médicament et éventuellement l'ordonnance. La table `DETAILVENTE` référence la vente, le médicament et éventuellement la réservation d'origine. La table `PAIEMENT` référence le lot et le client, puis la vente après le retrait.

Deux contraintes d'unicité sont particulièrement importantes : `UNQ_PAIEMENT_LOT` empêche deux paiements pour un même lot, et `UNQ_PAIEMENT_REFERENCE` garantit l'unicité de la référence `PAY-xxxxx-XXXXXXXX`. La table `FACTURE` possède également une contrainte d'unicité sur le numéro et sur la vente.

Les suppressions sont encadrées. Un fournisseur ou une catégorie encore utilisé ne peut pas être supprimé. Un utilisateur n'est pas supprimé par les services exposés : il est suspendu. Les lignes de vente et de réservation ne sont pas supprimées après coup ; leur statut porte l'historique.

## 11.3 Accès aux données

Les DAO utilisent des requêtes préparées pour éviter les injections SQL. Les paramètres sont liés par type, et les résultats sont convertis vers les modèles. Les dates sont manipulées avec `java.sql.Date`, `Timestamp` ou `LocalDate` selon les besoins. Les montants sont stockés en `DECIMAL` ou en `DOUBLE` selon les tables existantes ; les calculs applicatifs utilisent `double`, avec une tolérance de 0,001 pour comparer les prix figés.

La connexion est centralisée dans `ConnexionBD`, qui lit les paramètres dans `dao.properties`. Ce fichier ne doit jamais être versionné avec des identifiants réels. Le document ne reproduit aucun mot de passe, aucune URL SMTP et aucun identifiant de connexion.

## 11.4 Jeu de données et migrations

Le fichier `seed_test_data.sql` fournit des catégories, des fournisseurs, des médicaments, des stocks, des clients, des pharmaciens, des réservations, des ventes et des paiements de démonstration. Il permet de tester les écrans et les statistiques sans saisie manuelle. Les migrations ajoutent progressivement la suspension des clients, les tokens de réinitialisation, les paiements et la facture de commande.

Une installation propre doit donc appliquer le schéma de référence, puis les migrations dans l'ordre, puis le jeu de données. En l'absence de script complet, cette procédure doit être reconstituée à partir des DAO et des migrations. La livraison recommande de produire un script `schema.sql` unique et un script `migration.sql` idempotent.

# 12. Déploiement et exploitation

## 12.1 Architecture de déploiement

Le système est déployé sur un poste de l'officine équipé de Java 21 et de JavaFX 21.0.11. L'application est packagée dans `SmartPharmacy.jar` et se connecte au serveur MySQL 8 de l'officine par JDBC sur le port 3306. Les e-mails de réinitialisation passent par un serveur SMTP configuré. Les factures PDF et les exports CSV sont écrits dans le système de fichiers ou envoyés à l'imprimante.

![Figure 28 — Diagramme de déploiement](uml/png/28_deploiement.png){width=15.5cm}

Il n'y a pas de serveur d'application. Cette architecture à deux niveaux est adaptée à une officine unique, mais elle suppose que le poste client ait un accès réseau direct à MySQL. Pour une installation multi-postes, il est recommandé de placer MySQL sur un serveur dédié et de restreindre les droits réseau aux postes autorisés.

## 12.2 Prérequis

- Java 21 (JDK ou JRE) installé sur le poste.
- JavaFX 21.0.11, soit via le SDK fourni dans `lib`, soit via un runtime intégré.
- MySQL 8 avec le moteur InnoDB et un utilisateur dédié à l'application.
- Un serveur SMTP accessible si l'envoi réel des e-mails est activé.
- Un lecteur PDF pour consulter les factures générées.
- Une imprimante ou un dossier d'export accessible en écriture.

## 12.3 Configuration

La configuration de la base se trouve dans `dao.properties` ; la configuration e-mail dans `email.properties`. Ces fichiers contiennent des paramètres sensibles et ne doivent pas être diffusés. Le document ne reproduit ni les hôtes, ni les ports, ni les identifiants, ni les mots de passe.

Les paramètres attendus sont : l'URL JDBC, le nom d'utilisateur, le mot de passe, le pilote, l'hôte SMTP, le port, l'utilisateur SMTP, le mot de passe SMTP, l'adresse d'expédition et l'activation TLS. En l'absence de configuration SMTP complète, l'application bascule en mode simulation et affiche le code de réinitialisation dans une alerte JavaFX.

## 12.4 Procédure d'installation

1. Installer Java 21 et vérifier la version avec `java -version`.
2. Créer la base MySQL et l'utilisateur applicatif avec les droits limités aux tables nécessaires.
3. Appliquer le schéma et les migrations dans l'ordre.
4. Charger le jeu de données de démonstration si nécessaire.
5. Renseigner `dao.properties` et, si disponible, `email.properties`.
6. Placer le JAR et le dossier `lib` sur le poste.
7. Lancer l'application et vérifier la connexion, le catalogue et un parcours de vente.
8. Configurer la sauvegarde quotidienne de la base.

## 12.5 Exploitation et sauvegarde

La sauvegarde doit être quotidienne et conservée hors du poste. Une sauvegarde logique `mysqldump` avant chaque mise à jour est recommandée. Les fichiers PDF générés peuvent être conservés dans un dossier d'archive, mais la source de vérité reste la base. Les journaux d'activité doivent être conservés selon la politique de l'officine.

La supervision porte sur l'espace disque, la disponibilité de MySQL, les erreurs JDBC, les échecs SMTP et les alertes de stock. Un tableau de bord quotidien permet de détecter les ruptures, les produits périmés et les commandes en attente. Les sauvegardes doivent être testées par une restauration périodique.

## 12.6 Sécurité d'exploitation

L'utilisateur MySQL doit être dédié et ne pas disposer des droits `DROP` ou `GRANT`. Le port 3306 ne doit pas être exposé sur Internet. Les fichiers de configuration doivent être protégés en lecture. Les mots de passe SMTP et base doivent être renouvelés après tout soupçon de compromission. Les comptes suspendus doivent être vérifiés dans le journal.

# 13. Exigences non fonctionnelles

## 13.1 Mode d'évaluation

Les exigences non fonctionnelles sont identifiées `ENF-xx`. Chaque exigence est associée à un critère vérifiable et à une priorité. Les cibles sont adaptées à une officine unique et à un poste de travail, et non à un service Internet à fort trafic.

**Tableau 17 — Exigences non fonctionnelles**

| ID | Domaine | Exigence | Critère de vérification | Priorité |
|---|---|---|---|---|
| ENF-01 | Performance | Afficher le catalogue de 500 médicaments en moins de 2 secondes | Mesure sur poste de référence | Indispensable |
| ENF-02 | Performance | Enregistrer une vente de 20 lignes en moins de 3 secondes | Chronométrage de la transaction | Indispensable |
| ENF-03 | Performance | Ouvrir le tableau de bord en moins de 3 secondes | Mesure avec 10 000 ventes | Important |
| ENF-04 | Sécurité | Ne jamais stocker de mot de passe en clair | Inspection de la base et du code | Indispensable |
| ENF-05 | Sécurité | Utiliser des requêtes préparées pour tous les accès SQL | Revue des DAO | Indispensable |
| ENF-06 | Sécurité | Vérifier les permissions dans les services | Tests d'accès direct | Indispensable |
| ENF-07 | Sécurité | Token de réinitialisation à usage unique, expirant en 30 min | Test de rejeu et d'expiration | Indispensable |
| ENF-08 | Intégrité | Vente, stock, réservations et facture atomiques | Test d'échec injecté | Indispensable |
| ENF-09 | Intégrité | Un seul paiement par lot et une référence unique | Test de double soumission | Indispensable |
| ENF-10 | Disponibilité | Application utilisable pendant les heures d'ouverture | Taux de disponibilité observé | Important |
| ENF-11 | Reprise | Restaurer une sauvegarde en moins de 2 heures | Exercice de restauration | Important |
| ENF-12 | Ergonomie | Parcours de vente en moins de 8 actions | Test utilisateur | Important |
| ENF-13 | Ergonomie | Messages d'erreur compréhensibles et non techniques | Revue des écrans | Important |
| ENF-14 | Accessibilité | Navigation clavier et contraste suffisant | Test sur les écrans principaux | Souhaitable |
| ENF-15 | Maintenabilité | Séparation présentation, métier, persistance | Revue d'architecture | Indispensable |
| ENF-16 | Maintenabilité | Aucune requête SQL dans les contrôleurs | Analyse statique | Indispensable |
| ENF-17 | Portabilité | Fonctionner sous Windows 10/11 et Linux avec Java 21 | Recette sur deux postes | Important |
| ENF-18 | Traçabilité | Journaliser les actions significatives avec auteur et date | Consultation du journal | Indispensable |
| ENF-19 | Confidentialité | Un client ne voit que ses propres données | Test d'accès croisé | Indispensable |
| ENF-20 | Capacité | Supporter 10 000 ventes et 5 000 réservations | Jeu de données de charge | Important |
| ENF-21 | Sauvegarde | Sauvegarde quotidienne vérifiable | Journal de sauvegarde | Indispensable |
| ENF-22 | Localisation | Interface, messages et documents en français | Revue linguistique | Important |

## 13.2 Sécurité

La sécurité repose sur quatre mécanismes : l'authentification, la session, le contrôle d'accès et le hachage des mots de passe. La session est conservée en mémoire sur le poste ; elle n'est pas un jeton web. Le contrôle d'accès est appliqué dans les services. Les fichiers téléversés sont contrôlés par extension, taille et signature binaire. Les noms d'origine sont sécurisés avant stockage.

Les risques résiduels sont l'absence de chiffrement de la connexion JDBC, l'absence de politique de complexité des mots de passe et la présence d'identifiants SMTP réels dans le fichier de configuration. Ces points sont traités au chapitre 14.

## 13.3 Performance et capacité

Les volumes cibles sont ceux d'une officine unique : quelques centaines de médicaments, quelques milliers de clients, quelques dizaines de milliers de lignes de vente sur plusieurs années. Les requêtes sont majoritairement des lectures filtrées et des écritures courtes. Les index doivent couvrir les clés étrangères, les dates de vente, les statuts de réservation et les numéros de facture.

Les points de vigilance sont le tableau de bord, qui agrège plusieurs requêtes, et l'écran des commandes, qui charge les lots et leurs lignes. Une pagination ou un filtre par date est recommandée au-delà de 5 000 lots.

## 13.4 Maintenabilité et qualité

Le code est organisé par couche et par domaine. Les services portent les règles, les DAO portent le SQL, les contrôleurs restent fins. Les modèles sont des objets simples. Les records sont utilisés pour les projections immuables. Cette organisation facilite les tests unitaires, mais le dépôt ne contient pas de tests automatisés (LIM-07).

La qualité repose sur des conventions de nommage, des messages en français et des exceptions métier. La revue de code doit vérifier l'absence de SQL dans les contrôleurs, l'usage systématique de `AccessControl.exiger` et la présence des transactions sur les opérations critiques.

# 14. Contraintes, hypothèses et limites

## 14.1 Contraintes

**Tableau 18 — Contraintes du projet**

| ID | Contrainte | Impact |
|---|---|---|
| CON-01 | Java 21 et JavaFX 21.0.11 | Version imposée par le socle existant |
| CON-02 | MySQL 8 avec moteur InnoDB | Transactions, clés étrangères, intégrité |
| CON-03 | Application de bureau | Pas d'accès web ni mobile natif |
| CON-04 | Connexion JDBC directe | Le poste doit joindre le serveur MySQL |
| CON-05 | Trois rôles et 19 permissions | Aucune permission supplémentaire sans évolution du modèle |
| CON-06 | Interface en français | Libellés, messages et documents |
| CON-07 | Téléversement limité à 5 Mo | PDF, JPG ou PNG uniquement |
| CON-08 | Réservation non traitée annulée après 3 heures | Planificateur toutes les 30 secondes |
| CON-09 | Paiement mobile expirant en 15 minutes | Confirmation simulée uniquement |
| CON-10 | Paiement espèces expirant en 24 heures | Encaissement par pharmacien ou administrateur |
| CON-11 | Un seul paiement par lot | Contrainte d'unicité en base |
| CON-12 | Facture de vente unique par vente | Numéro `FAC-année-identifiant` |

## 14.2 Hypothèses

- L'officine est unique et dispose d'un seul serveur MySQL.
- Le poste client est un ordinateur de bureau sous Windows ou Linux avec Java 21.
- Le personnel est formé à l'usage de l'application et respecte les procédures de contrôle.
- Les médicaments sont identifiés par leur fiche catalogue, sans gestion de lots physiques.
- Les paiements mobiles sont simulés : aucune passerelle réelle n'est appelée.
- Le réseau local est disponible pendant les heures d'ouverture.
- Les sauvegardes sont réalisées par l'exploitant selon la procédure définie.
- Les données de démonstration ne sont pas utilisées en production.

## 14.3 Limites connues

**Tableau 19 — Limites de la version étudiée**

| ID | Limite | Conséquence | Recommandation |
|---|---|---|---|
| LIM-01 | Longueur minimale du mot de passe fixée à 2 caractères | Faible robustesse | Relever à 8 caractères et ajouter une politique |
| LIM-02 | Paiement mobile simulé | Aucun encaissement réel | Intégrer une passerelle et gérer les webhooks |
| LIM-03 | Pas de commande fournisseur | Réapprovisionnement manuel | Ajouter un module d'achat |
| LIM-04 | Pas de remboursement ni d'annulation de vente | Opérations après-vente limitées | Ajouter un avoir et un remboursement |
| LIM-05 | Pas de script complet de schéma | Installation plus difficile | Livrer `schema.sql` et un script de migration |
| LIM-06 | Mono-officine | Pas de transfert de stock | Étudier un mode multi-établissements |
| LIM-07 | Aucun test automatisé dans le dépôt | Régression non détectée | Ajouter JUnit et tests d'intégration |
| LIM-08 | Statuts `ANNULE` et `ECHOUE` non utilisés | Modèle partiellement inexploité | Documenter ou implémenter les transitions |
| LIM-09 | Stock non réservé à la confirmation | Risque de conflit entre commandes | Arbitrage pharmacien ou réservation temporaire |
| LIM-10 | Pas d'API ni de client web | Accès limité au poste | Évaluer une API REST et un front web |
| LIM-11 | Pas de chiffrement TLS pour JDBC | Écoute réseau possible | Activer TLS et restreindre le réseau |
| LIM-12 | Identifiants SMTP réels dans `email.properties` | Risque de compromission | Retirer du dépôt et renouveler les secrets |

# 15. Traçabilité, recette et livrables

## 15.1 Traçabilité des exigences

La matrice ci-dessous relie les besoins fonctionnels aux cas d'utilisation, aux règles et aux diagrammes. Elle permet de vérifier qu'aucun besoin indispensable n'est sans conception et qu'aucun diagramme n'est orphelin.

**Tableau 20 — Matrice de traçabilité**

| Besoin | Cas d'utilisation | Règles | Diagrammes |
|---|---|---|---|
| BF-01 à BF-07 | UC-03, UC-04, UC-05 | RG-01 à RG-08 | Figures 8, 13, 20 |
| BF-08 à BF-12 | UC-01, UC-02, UC-14 | RG-09 à RG-14 | Figures 2, 8, 10 |
| BF-13 à BF-18 | UC-15 | RG-15 à RG-23 | Figures 3, 26 |
| BF-19 à BF-26 | UC-16, UC-20 | RG-24 à RG-36, RG-66 à RG-69 | Figures 4, 14, 24 |
| BF-27 à BF-33 | UC-07, UC-10, UC-12 | RG-37 à RG-47, RG-70, RG-71 | Figures 5, 15, 21 |
| BF-34 à BF-36 | UC-08, UC-18 | RG-58 à RG-65 | Figures 16, 23 |
| BF-37 à BF-41 | UC-09, UC-19 | RG-48 à RG-57 | Figures 6, 17, 18, 22 |
| BF-42 à BF-46 | UC-11, UC-12, UC-13 | RG-05, RG-66 à RG-75 | Figures 1, 9 |
| BF-47 à BF-50 | UC-21, UC-24 | ENF-01 à ENF-03 | Figures 7, 12, 27 |
| BF-51 à BF-53 | UC-22, UC-23, UC-25 | RG-72 à RG-75 | Figures 11, 27, 28 |

## 15.2 Stratégie de recette

La recette est organisée en scénarios fonctionnels exécutés sur une base de démonstration. Chaque scénario précise les préconditions, les actions et le résultat attendu. Les tests de sécurité vérifient les accès directs aux services, pas seulement les boutons masqués. Les tests d'intégrité provoquent des échecs contrôlés pour vérifier l'annulation des transactions.

**Tableau 21 — Scénarios de recette**

| ID | Scénario | Résultat attendu | Priorité |
|---|---|---|---|
| REC-01 | Connexion avec un compte client valide | Espace client ouvert, session active | Indispensable |
| REC-02 | Connexion avec un mot de passe erroné | Message générique, aucune session | Indispensable |
| REC-03 | Connexion d'un compte suspendu | Refus explicite | Indispensable |
| REC-04 | Création d'un compte client | Compte et fiche client créés | Indispensable |
| REC-05 | Réinitialisation avec token valide | Mot de passe modifié, token consommé | Indispensable |
| REC-06 | Réinitialisation avec token expiré | Refus, aucun changement | Indispensable |
| REC-07 | Commande avec stock insuffisant | Refus, aucune ligne créée | Indispensable |
| REC-08 | Commande avec ordonnance obligatoire | Téléversement requis | Indispensable |
| REC-09 | Validation d'une ordonnance | Statut Validée, contrôleur et date | Indispensable |
| REC-10 | Paiement mobile confirmé avant 15 min | Paiement CONFIRME | Indispensable |
| REC-11 | Paiement mobile après expiration | Paiement EXPIRE, vente refusée | Indispensable |
| REC-12 | Encaissement espèces par le pharmacien | Paiement CONFIRME, facture acquittée | Indispensable |
| REC-13 | Vente au comptoir de 3 lignes | Vente, stock, mouvements et facture cohérents | Indispensable |
| REC-14 | Vente avec ordonnance non vérifiée | Refus RG-29 | Indispensable |
| REC-15 | Vente d'une commande non payée | Refus RG-57 | Indispensable |
| REC-16 | Double paiement d'un lot | Second paiement refusé | Indispensable |
| REC-17 | Accès d'un client aux données d'un autre | Refus, aucune fuite | Indispensable |
| REC-18 | Annulation automatique après 3 heures | Ligne Annulée | Important |
| REC-19 | Modification de stock avec quantité nulle | Refus RG-16 | Indispensable |
| REC-20 | Suppression d'un fournisseur utilisé | Refus RG-12 | Important |
| REC-21 | Téléchargement d'une facture | PDF conforme, facture marquée éditée | Important |
| REC-22 | Export CSV des statistiques | Fichier lisible et complet | Souhaitable |

## 15.3 Livrables

**Tableau 22 — Livrables de la documentation**

| Livrable | Format | Contenu | Destinataire |
|---|---|---|---|
| Cahier des charges fonctionnel | DOCX | Document complet, 28 figures, 22 tableaux | Commanditaire, équipe |
| Source du cahier des charges | Markdown | Texte structuré et figures référencées | Équipe de rédaction |
| Sources PlantUML | Texte | 28 fichiers `.puml` en annexe B | Concepteurs |
| Diagrammes rendus | PNG | 28 figures haute résolution | Équipe, soutenance |
| Modèle de données | SQL | Migrations et jeu de données existants | Développeurs, exploitants |
| Code source | Java | Application JavaFX et DAO | Développeurs |
| Procédure d'installation | Section 12 | Prérequis, configuration, sauvegarde | Exploitants |

## 15.4 Conclusion

Le cahier des charges couvre l'ensemble du périmètre observé dans le code : authentification, catalogue, stock, ventes, commandes, ordonnances, paiements, factures, tableau de bord, statistiques et administration. Les 28 diagrammes donnent une vue complète des classes, des cas d'utilisation, des séquences, des états, des activités, des composants et du déploiement.

Les principales réserves portent sur la robustesse des mots de passe, l'absence de tests automatisés, l'absence de script complet de schéma, la simulation des paiements et la présence de secrets dans la configuration. Ces points sont documentés comme limites et accompagnés de recommandations. Ils ne remettent pas en cause le fonctionnement nominal, mais conditionnent une mise en production durable.

# Annexe A — Glossaire

| Terme | Définition |
|---|---|
| Administrateur | Rôle de supervision, de gestion des utilisateurs, du catalogue, du stock et des statistiques |
| Client | Rôle authentifié qui commande, paie, suit ses réservations et télécharge ses factures |
| Commande | Lot de réservations partageant le même identifiant de lot |
| Détail de vente | Ligne d'une vente associant un médicament, une quantité et un prix |
| Facture | Document PDF généré pour une vente ou une commande |
| Facture de commande | Facture `FAC-R-xxxxx` préparée à partir des lignes confirmées d'un lot |
| InnoDB | Moteur MySQL transactionnel utilisé par la base |
| Lot | Ensemble de réservations identifié par `idLot` et numéroté `R-xxxxx` |
| Mouvement | Trace d'une entrée, d'une sortie ou d'une sortie pour péremption |
| Ordonnance | Prescription téléversée par un client et contrôlée par un pharmacien |
| Paiement | Encaissement Wave, Orange Money ou espèces associé à un lot |
| Permission | Droit élémentaire vérifié par `AccessControl` |
| Pharmacien | Rôle habilité à vendre, gérer le stock, traiter les commandes et contrôler les ordonnances |
| Réservation | Ligne d'une commande, avec un médicament, une quantité et un statut |
| Rôle | Type concret d'utilisateur : Client, Pharmacien ou Administrateur |
| Stock | Quantité disponible d'un médicament |
| Token | Jeton aléatoire haché utilisé pour la réinitialisation du mot de passe |
| Visiteur | Personne non authentifiée consultant l'espace public |


# Annexe B — Sources PlantUML

Les sources ci-dessous correspondent exactement aux 28 figures du document. Elles ont été rendues avec PlantUML 1.2024.7. Les diagrammes de classes utilisent le moteur ELK et un style de paquetage rectangulaire, à l'exception de la figure 6 qui utilise Smetana pour obtenir une disposition horizontale compacte ; les autres diagrammes utilisent également Smetana. Chaque source est autonome et peut être recompilée avec la commande `java -jar plantuml.jar -tpng fichier.puml`.

**Convention de compilation.** Les fichiers sont nommés selon le numéro de figure. Le rendu doit être placé dans le sous-dossier `png`. Pour obtenir une résolution adaptée à l'impression, la limite de taille PlantUML est portée à 16 384 pixels.

**B.1 — `01_classes_utilisateurs.puml`**

Source de la figure 1 — Diagramme de classes du domaine « Utilisateurs et sécurité ».

```plantuml
@startuml
!pragma layout elk
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 10
skinparam classBackgroundColor #FDFDFD
skinparam classBorderColor #5B6B84
skinparam classHeaderBackgroundColor #E8EEF7
skinparam classAttributeIconSize 0
skinparam packageStyle rectangle
skinparam shadowing false
hide empty members
hide methods

package "Utilisateurs et sécurité" #F7F9FC {
  abstract class Utilisateur {
    - idUser : Integer
    - prenom : String
    - nom : String
    - motDePasse : String
    - email : String
    - telephone : String
  }
  class Client {
    - idClient : Integer
    - adresse : String
    - suspendu : boolean
  }
  class Pharmacien {
    - idPharmacien : Integer
    - numeroOrdre : String
    - dateDEmbauche : Date
    - suspendu : boolean
  }
  class Administrateur {
    - dateDerniereSupervision : Timestamp
  }
  class TokenReinitialisation {
    - idToken : Integer
    - idUtil : Integer
    - tokenHache : String
    - dateExpiration : LocalDateTime
    - utilise : boolean
  }
}
Utilisateur <|-- Client
Utilisateur <|-- Pharmacien
Utilisateur <|-- Administrateur
Utilisateur "1" -- "0..1" TokenReinitialisation : réinitialise >
@enduml
```

**B.2 — `02_classes_catalogue.puml`**

Source de la figure 2 — Diagramme de classes du domaine « Catalogue ».

```plantuml
@startuml
!pragma layout elk
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 10
skinparam classBackgroundColor #FDFDFD
skinparam classBorderColor #5B6B84
skinparam classHeaderBackgroundColor #E8EEF7
skinparam classAttributeIconSize 0
skinparam packageStyle rectangle
skinparam shadowing false
hide empty members
hide methods

package "Catalogue" #F7F9FC {
  class Categorie {
    - idCategorie : Integer
    - nomCategorie : String
  }
  class Fournisseur {
    - idFournisseur : Integer
    - nomEntrepriseFournisseur : String
    - nomResponsableFournisseur : String
    - telephoneFournisseur : String
    - emailFournisseur : String
    - adresseFournisseur : String
  }
  class Medicament {
    - idMedicament : Integer
    - nomMedicament : String
    - descriptionMedicament : String
    - prixDAchatMedicament : double
    - prixDeVenteMedicament : double
    - seuilMinimalMedicament : int
    - dateDeFabricationMedicament : Date
    - dateDExpirationMedicament : Date
    - typeVente : String
    - image : String
  }
}
Categorie "1" -- "0..*" Medicament : classe >
Fournisseur "1" -- "0..*" Medicament : fournit >
@enduml
```

**B.3 — `03_classes_stock.puml`**

Source de la figure 3 — Diagramme de classes du domaine « Stock et alertes ».

```plantuml
@startuml
!pragma layout elk
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 10
skinparam classBackgroundColor #FDFDFD
skinparam classBorderColor #5B6B84
skinparam classHeaderBackgroundColor #E8EEF7
skinparam classAttributeIconSize 0
skinparam packageStyle rectangle
skinparam shadowing false
hide empty members
hide methods

package "Stock et alertes" #F7F9FC {
  class Stock {
    - idStock : Integer
    - quantiteStockDisponible : int
  }
  class Mouvement {
    - idMouvement : Integer
    - typeMouvement : String
    - quantiteMouvement : int
    - dateMouvement : Date
  }
  class ProduitAlerte <<record>> {
    + nom : String
    + quantite : int
    + seuil : int
    + expiration : LocalDate
    + joursRestants : Integer
    + valeurAchat : double
    + statut : String
  }
  class ResumeStock <<record>> {
    + valeurAchat : double
    + valeurVente : double
    + nombreProduits : int
    + ruptures : int
    + stockFaible : int
    + perimes : int
    + expirations30 : int
    + alertes : List<ProduitAlerte>
  }
  class LigneStock <<record>> {
    + nom : String
    + quantite : int
    + seuil : int
    + expiration : LocalDate
    + prixAchat : double
    + prixVente : double
  }
}
Medicament "1" -- "1" Stock : possède >
Stock "1" -- "0..*" Mouvement : historise >
Stock ..> LigneStock : projette >
ResumeStock o-- "0..*" ProduitAlerte : agrège >
@enduml
```

**B.4 — `04_classes_ventes.puml`**

Source de la figure 4 — Diagramme de classes du domaine « Ventes et facturation ».

```plantuml
@startuml
!pragma layout elk
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 10
skinparam classBackgroundColor #FDFDFD
skinparam classBorderColor #5B6B84
skinparam classHeaderBackgroundColor #E8EEF7
skinparam classAttributeIconSize 0
skinparam packageStyle rectangle
skinparam shadowing false
hide empty members
hide methods
package "Ventes et facturation" #F7F9FC {
  class Vente {
    - idVente : Integer
    - dateVente : Date
    - montantTotalVente : double
    - issueCommande : boolean
  }
  class DetailVente {
    - idDetailVente : Integer
    - quantiteDetailVente : int
    - prixUnitaire : double
    - montantDetailVente : double
    - ordonnanceVerifiee : boolean
  }
  class Facture {
    - idFacture : Integer
    - idVente : Integer
    - numero : String
    - dateFacture : Timestamp
    - montantTotal : double
    - editee : boolean
    - dateEdition : Timestamp
  }
  class IndicateursVentes <<record>> {
    + chiffreAffaires : double
    + nombreVentes : int
    + panierMoyen : double
    + marge : double
    + tauxMarge : double
  }
}
Vente "1" *-- "1..*" DetailVente : compose >
Vente "1" -- "0..1" Facture : facture >
Vente --> IndicateursVentes : alimente >
@enduml
```

**B.5 — `05_classes_commandes.puml`**

Source de la figure 5 — Diagramme de classes du domaine « Commandes et réservations ».

```plantuml
@startuml
!pragma layout elk
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 10
skinparam classBackgroundColor #FDFDFD
skinparam classBorderColor #5B6B84
skinparam classHeaderBackgroundColor #E8EEF7
skinparam classAttributeIconSize 0
skinparam packageStyle rectangle
skinparam shadowing false
hide empty members
hide methods

package "Commandes et réservations" #F7F9FC {
  class Reservation {
    - idReservation : Integer
    - idLot : Integer
    - dateReservation : Timestamp
    - quantite : int
    - statut : String
    - idOrdonnance : Integer
    - prixUnitaire : Double
    - dateValidation : Timestamp
  }
  class ReservationGroupe {
    - idLot : Integer
    - lignes : List<Reservation>
  }
  class ResumeCommande {
    - idLot : int
    - date : Timestamp
    - nombreLignes : int
    - nombreArticles : int
    - lignesEnAttente : int
    - lignesConfirmees : int
    - lignesVendues : int
    - montantConfirme : double
  }
  class ResumeDemandesClient {
    - enAttente : int
    - confirmees : int
    - plusAncienne : Timestamp
  }
}
ReservationGroupe "1" *-- "1..*" Reservation : regroupe >
Reservation "0..*" --> "1" ResumeCommande : agrège >
Reservation "0..*" --> "1" ResumeDemandesClient : agrège >
@enduml
```

**B.6 — `06_classes_paiements.puml`**

Source de la figure 6 — Diagramme de classes du domaine « Paiements et facture de commande ».

```plantuml
@startuml
!pragma layout smetana
left to right direction
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 10
skinparam classBackgroundColor #FDFDFD
skinparam classBorderColor #5B6B84
skinparam classHeaderBackgroundColor #E8EEF7
skinparam classAttributeIconSize 0
skinparam packageStyle rectangle
skinparam shadowing false
hide empty members
hide methods

package "Paiements et facture de commande" #F7F9FC {
  class Paiement {
    - idPaiement : Integer
    - idLot : Integer
    - idClient : Integer
    - numeroFacture : String
    - montant : double
    - moyen : String
    - statut : String
    - reference : String
    - dateCreation : Timestamp
    - dateExpiration : Timestamp
    - dateConfirmation : Timestamp
    - idPharmacien : Integer
    - idVente : Integer
  }
  class FactureCommande <<record>> {
    + idLot : Integer
    + numero : String
    + date : Timestamp
    + client : String
    + pharmacien : String
    + montantTotal : double
    + partielle : boolean
    + payee : boolean
    + moyenPaiement : String
    + noteLigne1 : String
    + noteLigne2 : String
  }
  class Ligne <<record>> {
    + medicament : String
    + quantite : int
    + prixUnitaire : double
    + montant : double
  }
}
Paiement "0..1" -- "1" FactureCommande : justifie >
FactureCommande "1" *-- "1..*" Ligne : détaille >
@enduml
```

**B.7 — `07_classes_transverses.puml`**

Source de la figure 7 — Diagramme de classes du domaine « Transverse ».

```plantuml
@startuml
!pragma layout elk
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 10
skinparam classBackgroundColor #FDFDFD
skinparam classBorderColor #5B6B84
skinparam classHeaderBackgroundColor #E8EEF7
skinparam classAttributeIconSize 0
skinparam packageStyle rectangle
skinparam shadowing false
hide empty members
hide methods

package "Transverse" #F7F9FC {
  class Ordonnance {
    - idOrdonnance : Integer
    - idClient : Integer
    - nomOriginal : String
    - typeMime : String
    - taille : long
    - contenu : byte[]
    - dateUpload : Timestamp
    - statut : String
    - idPharmacien : Integer
    - dateControle : Timestamp
  }
  class JournalActivite {
    - idJournal : int
    - idUtil : int
    - action : String
    - dateHeure : Timestamp
  }
  class JournalEntree {
    - idJournal : Integer
    - utilisateur : String
    - action : String
    - dateHeure : LocalDateTime
  }
  class InfoPharmacie {
    - nomPharmacie : String
    - adresse : String
    - telephone : String
  }
  class PeriodeStatistique <<record>> {
    + debut : LocalDate
    + finExcl : LocalDate
  }
}
Client "1" -- "0..*" Ordonnance : dépose >
Pharmacien "0..1" -- "0..*" Ordonnance : contrôle >
Utilisateur "1" -- "0..*" JournalActivite : produit >
JournalActivite ..> JournalEntree : projeté en >
@enduml
```

**B.8 — `08_uc_public.puml`**

Source de la figure 8 — Cas d'utilisation de l'espace public.

```plantuml
@startuml
!pragma layout smetana
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 11
skinparam shadowing false
skinparam actorStyle awesome
skinparam usecaseBackgroundColor #F2F6FC
skinparam usecaseBorderColor #31456A
skinparam packageStyle rectangle
left to right direction

actor "Visiteur" as V
rectangle "Espace public" {
  usecase "UC-01\nConsulter le catalogue public" as UC01
  usecase "UC-02\nRechercher un médicament" as UC02
  usecase "UC-03\nCréer un compte client" as UC03
  usecase "UC-04\nSe connecter" as UC04
  usecase "UC-05\nRéinitialiser le mot de passe" as UC05
}
V --> UC01
V --> UC02
V --> UC03
V --> UC04
V --> UC05
@enduml
```

**B.9 — `09_uc_client.puml`**

Source de la figure 9 — Cas d'utilisation de l'espace client.

```plantuml
@startuml
!pragma layout smetana
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 11
skinparam shadowing false
skinparam actorStyle awesome
skinparam usecaseBackgroundColor #F2F6FC
skinparam usecaseBorderColor #31456A
skinparam packageStyle rectangle
left to right direction

actor "Client" as C
rectangle "Espace client" {
  usecase "UC-06\nGérer son panier" as UC06
  usecase "UC-07\nPasser une commande" as UC07
  usecase "UC-08\nTéléverser une ordonnance" as UC08
  usecase "UC-09\nPayer une commande" as UC09
  usecase "UC-10\nSuivre ses réservations" as UC10
  usecase "UC-11\nConsulter ses achats" as UC11
  usecase "UC-12\nTélécharger une facture" as UC12
  usecase "UC-13\nGérer son profil" as UC13
}
C --> UC06
C --> UC07
C --> UC09
C --> UC10
C --> UC11
C --> UC12
C --> UC13
@enduml
```

**B.10 — `10_uc_pharmacien.puml`**

Source de la figure 10 — Cas d'utilisation de l'espace pharmacien.

```plantuml
@startuml
!pragma layout smetana
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 11
skinparam shadowing false
skinparam actorStyle awesome
skinparam usecaseBackgroundColor #F2F6FC
skinparam usecaseBorderColor #31456A
skinparam packageStyle rectangle
left to right direction

actor "Pharmacien" as P
rectangle "Espace pharmacien" {
  usecase "UC-14\nGérer le catalogue" as UC14
  usecase "UC-15\nGérer le stock" as UC15
  usecase "UC-16\nEnregistrer une vente" as UC16
  usecase "UC-17\nTraiter les commandes" as UC17
  usecase "UC-18\nContrôler les ordonnances" as UC18
  usecase "UC-19\nEncaisser un paiement" as UC19
  usecase "UC-20\nÉditer une facture" as UC20
  usecase "UC-21\nConsulter le tableau de bord" as UC21
}
P --> UC14
P --> UC15
P --> UC16
P --> UC17
P --> UC18
P --> UC19
P --> UC20
P --> UC21
@enduml
```

**B.11 — `11_uc_administrateur.puml`**

Source de la figure 11 — Cas d'utilisation de l'espace administrateur.

```plantuml
@startuml
!pragma layout smetana
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 11
skinparam shadowing false
skinparam actorStyle awesome
skinparam usecaseBackgroundColor #F2F6FC
skinparam usecaseBorderColor #31456A
skinparam packageStyle rectangle
left to right direction

actor "Administrateur" as A
rectangle "Espace administrateur" {
  usecase "UC-22\nGérer les utilisateurs" as UC22
  usecase "UC-23\nGérer les clients" as UC23
  usecase "UC-24\nConsulter les statistiques" as UC24
  usecase "UC-25\nConsulter le journal d'activité" as UC25
  usecase "UC-21\nConsulter le tableau de bord" as UC21
  usecase "UC-14\nGérer le catalogue" as UC14
  usecase "UC-15\nGérer le stock" as UC15
  usecase "UC-19\nEncaisser un paiement" as UC19
}
A --> UC22
A --> UC23
A --> UC24
A --> UC25
A --> UC21
A --> UC14
A --> UC15
A --> UC19
@enduml
```

**B.12 — `12_uc_global.puml`**

Source de la figure 12 — Vue consolidée des cas d'utilisation.

```plantuml
@startuml
!pragma layout smetana
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 11
skinparam shadowing false
skinparam actorStyle awesome
skinparam usecaseBackgroundColor #F2F6FC
skinparam usecaseBorderColor #31456A
skinparam packageStyle rectangle
left to right direction

actor "Visiteur" as V
actor "Client" as C
actor "Pharmacien" as P
actor "Administrateur" as A
rectangle "Smart Pharmacy Management" {
  usecase "Consulter le catalogue" as U1
  usecase "Commander et payer" as U2
  usecase "Vendre au comptoir" as U3
  usecase "Traiter les commandes" as U4
  usecase "Gérer le stock" as U5
  usecase "Administrer le système" as U6
  usecase "Piloter l'officine" as U7
}
V --> U1
C --> U1
C --> U2
P --> U3
P --> U4
P --> U5
A --> U5
A --> U6
A --> U7
P --> U7
@enduml
```

**B.13 — `13_seq_connexion.puml`**

Source de la figure 13 — Séquence de connexion.

```plantuml
@startuml
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 12
skinparam shadowing false
skinparam sequence {
  ArrowColor #31456A
  ActorBorderColor #31456A
  LifeLineBorderColor #8C9BB3
  ParticipantBackgroundColor #F2F6FC
  ParticipantBorderColor #31456A
  GroupBackgroundColor #F7F9FC
  GroupBorderColor #8C9BB3
}
autonumber

actor "Utilisateur" as U
participant "LoginController" as C
participant "AuthService" as S
participant "UtilisateurDAO" as D
participant "SessionManager" as SM
U -> C : saisir l'e-mail et le mot de passe
C -> S : authentifier(email, motDePasse)
S -> D : trouverParEmail(email)
D --> S : utilisateur ou null
alt compte inexistant
  S --> C : échec générique
else compte trouvé
  S -> S : contrôler la suspension
  alt compte suspendu
    S --> C : compte suspendu
  else compte actif
    S -> S : vérifier le sel et le hachage SHA-256
    alt mot de passe valide
      S -> SM : ouvrirSession(utilisateur)
      S --> C : utilisateur authentifié
      C --> U : ouvrir l'espace du rôle
    else mot de passe invalide
      S --> C : échec générique
    end
  end
end
@enduml
```

**B.14 — `14_seq_vente_comptoir.puml`**

Source de la figure 14 — Séquence d'enregistrement d'une vente au comptoir.

```plantuml
@startuml
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 12
skinparam shadowing false
skinparam sequence {
  ArrowColor #31456A
  ActorBorderColor #31456A
  LifeLineBorderColor #8C9BB3
  ParticipantBackgroundColor #F2F6FC
  ParticipantBorderColor #31456A
  GroupBackgroundColor #F7F9FC
  GroupBorderColor #8C9BB3
}
autonumber

actor "Pharmacien" as P
participant "VenteView" as V
participant "VenteService" as S
participant "AccessControl" as AC
participant "StockService" as SS
participant "VenteDAO" as VD
P -> V : sélectionner le client\net les lignes
V -> S : enregistrerVente(client, lignes)
S -> AC : exiger(ENREGISTRER_VENTE)
AC --> S : autorisé
S -> S : valider quantités, prix\net ordonnances
S -> SS : vérifier stock\net expiration
SS --> S : lignes conformes
alt contrôle en échec
  S --> V : refus (RG-26 à RG-29)
else contrôles satisfaits
  S -> VD : créer vente, lignes\net mouvements
  VD --> S : idVente
  S -> S : créer la facture\net journaliser
  S --> V : vente enregistrée
  V --> P : ticket et facture PDF
end
@enduml
```

**B.15 — `15_seq_commande_client.puml`**

Source de la figure 15 — Séquence de création d'une commande client.

```plantuml
@startuml
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 12
skinparam shadowing false
skinparam sequence {
  ArrowColor #31456A
  ActorBorderColor #31456A
  LifeLineBorderColor #8C9BB3
  ParticipantBackgroundColor #F2F6FC
  ParticipantBorderColor #31456A
  GroupBackgroundColor #F7F9FC
  GroupBorderColor #8C9BB3
}
autonumber

actor "Client" as C
participant "CatalogueClientView" as V
participant "ReservationService" as S
participant "StockService" as SS
participant "OrdonnanceService" as OS
participant "ReservationDAO" as D
C -> V : ajouter des médicaments\nau panier
V -> S : créerCommande(client, lignes)
S -> SS : vérifier disponibilité\net expiration
SS --> S : stock suffisant
alt stock insuffisant ou expiré
  S --> V : refus (RG-40)
else médicament sur ordonnance
  S -> OS : exiger une ordonnance\nvalidée
  OS --> S : ordonnance conforme
end
S -> D : créer le lot et les lignes\nau statut En attente
D --> S : idLot
S --> V : numéro R-xxxxx
V --> C : demande transmise\nau pharmacien
@enduml
```

**B.16 — `16_seq_validation_ordonnance.puml`**

Source de la figure 16 — Séquence de validation d'une ordonnance.

```plantuml
@startuml
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 12
skinparam shadowing false
skinparam sequence {
  ArrowColor #31456A
  ActorBorderColor #31456A
  LifeLineBorderColor #8C9BB3
  ParticipantBackgroundColor #F2F6FC
  ParticipantBorderColor #31456A
  GroupBackgroundColor #F7F9FC
  GroupBorderColor #8C9BB3
}
autonumber

actor "Pharmacien" as P
participant "OrdonnanceView" as V
participant "OrdonnanceService" as S
participant "AccessControl" as AC
participant "OrdonnanceDAO" as D
participant "JournalService" as J
P -> V : ouvrir une ordonnance\nen attente
V -> S : valider(idOrdonnance, pharmacien)
S -> AC : exiger(GERER_ORDONNANCE)
AC --> S : autorisé
S -> D : charger(idOrdonnance)
D --> S : ordonnance
alt statut différent de En attente
  S --> V : refus (RG-61)
else ordonnance en attente
  S -> D : statut Validée,\npharmacien et date
  D --> S : mise à jour
  S -> J : journaliser la validation
  S --> V : ordonnance validée
  V --> P : liste rafraîchie
end
@enduml
```

**B.17 — `17_seq_paiement_mobile.puml`**

Source de la figure 17 — Séquence d'initiation et de confirmation d'un paiement mobile.

```plantuml
@startuml
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 12
skinparam shadowing false
skinparam sequence {
  ArrowColor #31456A
  ActorBorderColor #31456A
  LifeLineBorderColor #8C9BB3
  ParticipantBackgroundColor #F2F6FC
  ParticipantBorderColor #31456A
  GroupBackgroundColor #F7F9FC
  GroupBorderColor #8C9BB3
}
autonumber

actor "Client" as C
participant "ReservationClientView" as V
participant "PaiementService" as S
participant "ReservationDAO" as RD
participant "PaiementDAO" as PD
participant "FactureCommandeService" as FS
C -> V : choisir Wave\nou Orange Money
V -> S : initier(idLot, moyen, client)
S -> RD : charger le lot
RD --> S : réservations
S -> S : vérifier propriétaire,\nlot traité et non vendu
S -> PD : créer EN_ATTENTE\navec expiration +15 min
PD --> S : PAY-xxxxx-XXXXXXXX
S -> FS : préparer FAC-R-xxxxx
FS --> S : facture de commande
S --> V : montant et référence
C -> V : confirmer la simulation
V -> S : confirmer(reference, client)
S -> PD : charger le paiement
PD --> S : paiement
alt expiré ou non propriétaire
  S --> V : refus (RG-53 / RG-55)
else paiement valide
  S -> PD : statut CONFIRME\net date de confirmation
  S --> V : commande payée
end
@enduml
```

**B.18 — `18_seq_encaissement_especes.puml`**

Source de la figure 18 — Séquence d'encaissement d'un paiement en espèces.

```plantuml
@startuml
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 12
skinparam shadowing false
skinparam sequence {
  ArrowColor #31456A
  ActorBorderColor #31456A
  LifeLineBorderColor #8C9BB3
  ParticipantBackgroundColor #F2F6FC
  ParticipantBorderColor #31456A
  GroupBackgroundColor #F7F9FC
  GroupBorderColor #8C9BB3
}
autonumber

actor "Pharmacien" as P
participant "VentesCommandesView" as V
participant "PaiementService" as S
participant "AccessControl" as AC
participant "PaiementDAO" as D
participant "FactureCommandeService" as FS
P -> V : sélectionner une commande\nà encaisser
V -> S : confirmerEspeces(idLot, pharmacien)
S -> AC : exiger(ENCAISSER_PAIEMENT)
AC --> S : autorisé
S -> D : charger le paiement du lot
D --> S : paiement EN_ATTENTE\nou absent
alt commande déjà payée
  S --> V : refus
else paiement en espèces
  S -> D : statut CONFIRME\net identifiant du pharmacien
  D --> S : paiement confirmé
  S -> FS : préparer la facture\nacquittée
  FS --> S : FAC-R-xxxxx
  S --> V : encaissement enregistré
  V --> P : reçu affiché
end
@enduml
```

**B.19 — `19_seq_vente_commande.puml`**

Source de la figure 19 — Séquence de vente d'une commande payée.

```plantuml
@startuml
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 12
skinparam shadowing false
skinparam sequence {
  ArrowColor #31456A
  ActorBorderColor #31456A
  LifeLineBorderColor #8C9BB3
  ParticipantBackgroundColor #F2F6FC
  ParticipantBorderColor #31456A
  GroupBackgroundColor #F7F9FC
  GroupBorderColor #8C9BB3
}
autonumber

actor "Pharmacien" as P
participant "VenteView" as V
participant "VenteService" as S
participant "ReservationDAO" as RD
participant "PaiementDAO" as PD
participant "VenteDAO" as VD
P -> V : ouvrir une commande payée
V -> S : vendreCommande(idLot, lignes)
S -> RD : charger les lignes confirmées
RD --> S : réservations
S -> PD : charger le paiement du lot
PD --> S : paiement
alt paiement absent\nou non CONFIRME
  S --> V : refus (RG-57)
else paiement confirmé
  S -> S : contrôler client,\nquantité et prix figé
  S -> VD : créer la vente et les lignes\n(mouvements de stock)
  VD --> S : idVente
  S -> RD : passer les lignes à Vendue
  S -> PD : lier le paiement à la vente
  S --> V : vente de commande\nenregistrée
  V --> P : reçu et facture
end
@enduml
```

**B.20 — `20_seq_reinitialisation.puml`**

Source de la figure 20 — Séquence de réinitialisation du mot de passe.

```plantuml
@startuml
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 12
skinparam shadowing false
skinparam sequence {
  ArrowColor #31456A
  ActorBorderColor #31456A
  LifeLineBorderColor #8C9BB3
  ParticipantBackgroundColor #F2F6FC
  ParticipantBorderColor #31456A
  GroupBackgroundColor #F7F9FC
  GroupBorderColor #8C9BB3
}
autonumber

actor "Visiteur" as U
participant "MotDePasseOublieView" as V
participant "MotDePasseService" as S
participant "UtilisateurDAO" as UD
participant "TokenDAO" as TD
participant "EmailUtil" as E
U -> V : saisir l'adresse e-mail
V -> S : demander(email)
S -> UD : trouverParEmail(email)
UD --> S : utilisateur ou null
S --> V : réponse générique
S -> S : générer 32 octets\net hacher SHA-256
S -> TD : enregistrer le hachage,\n+30 min, non utilisé
S -> E : envoyer le lien
alt SMTP configuré
  E --> S : message envoyé
else mode simulation
  S --> V : afficher le code
end
U -> V : saisir le token\net le nouveau mot de passe
V -> S : réinitialiser(token, nouveau)
S -> TD : trouver par hachage
TD --> S : token valide ou expiré
alt token inconnu, utilisé ou expiré
  S --> V : refus (RG-07)
else token valide
  S -> UD : mettre à jour le mot de passe
  S -> TD : marquer le token utilisé
  S --> V : mot de passe modifié
end
@enduml
```

**B.21 — `21_etat_reservation.puml`**

Source de la figure 21 — Diagramme d'états d'une réservation.

```plantuml
@startuml
!pragma layout smetana
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 11
skinparam shadowing false
skinparam state {
  BackgroundColor #F2F6FC
  BorderColor #31456A
  ArrowColor #31456A
}

state "En attente" as ATT
state "Confirmée" as CONF
state "Refusée" as REF
state "Vendue" as VEND
state "Annulée" as ANN
[*] --> ATT : création de la ligne
ATT --> CONF : confirmation du pharmacien\nstock et ordonnance vérifiés
ATT --> REF : refus du pharmacien
ATT --> ANN : 3 heures sans traitement\nsauf paiement en attente/confirmé
CONF --> VEND : vente de retrait\npaiement confirmé
CONF --> REF : retrait de la vente\nsans paiement bloquant
VEND --> [*]
REF --> [*]
ANN --> [*]
@enduml
```

**B.22 — `22_etat_paiement.puml`**

Source de la figure 22 — Diagramme d'états d'un paiement.

```plantuml
@startuml
!pragma layout smetana
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 11
skinparam shadowing false
skinparam state {
  BackgroundColor #F2F6FC
  BorderColor #31456A
  ArrowColor #31456A
}

state "EN_ATTENTE" as ATT
state "CONFIRME" as CONF
state "EXPIRE" as EXP
[*] --> ATT : initiation du paiement\nWave, Orange Money ou espèces
ATT --> CONF : confirmation mobile simulée\nou encaissement par le pharmacien
ATT --> EXP : 15 minutes (mobile)\nou 24 heures (espèces)
CONF --> [*] : vente autorisée
EXP --> [*] : commande à relancer
@enduml
```

**B.23 — `23_etat_ordonnance.puml`**

Source de la figure 23 — Diagramme d'états d'une ordonnance.

```plantuml
@startuml
!pragma layout smetana
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 11
skinparam shadowing false
skinparam state {
  BackgroundColor #F2F6FC
  BorderColor #31456A
  ArrowColor #31456A
}

state "En attente" as ATT
state "Validée" as VAL
state "Refusée" as REF
[*] --> ATT : téléversement du client
ATT --> VAL : validation du pharmacien
ATT --> REF : refus du pharmacien
VAL --> [*] : rattachement possible\naux réservations
REF --> [*] : usage interdit
@enduml
```

**B.24 — `24_act_vente_comptoir.puml`**

Source de la figure 24 — Activité de vente au comptoir.

```plantuml
@startuml
!pragma layout smetana
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 10
skinparam shadowing false
skinparam activity {
  BackgroundColor #F2F6FC
  BorderColor #31456A
  ArrowColor #31456A
  DiamondBackgroundColor #FFF4D6
  DiamondBorderColor #8C6D1F
}
skinparam partition {
  BorderColor #8C9BB3
  BackgroundColor #FBFCFE
}

start
:identifier le client;
:ajouter une ou plusieurs lignes;
partition "Système — contrôles" {
  :vérifier permission ENREGISTRER_VENTE;
  if (quantité > 0 et prix >= 0 ?) then (oui)
    if (médicament expiré ?) then (oui)
      :refuser la ligne;
      stop
    else (non)
      if (médicament sur ordonnance ?) then (oui)
        if (ordonnance vérifiée ?) then (oui)
          :poursuivre;
        else (non)
          :refuser RG-29;
          stop
        endif
      else (non)
        :poursuivre;
      endif
    endif
  else (non)
    :refuser RG-26 / RG-27;
    stop
  endif
}
partition "Système — transaction" {
  :créer la vente et les lignes;
  :décrémenter le stock;
  :enregistrer les mouvements SORTIE;
  :clôturer les réservations liées;
  :créer la facture;
}
:éditer le ticket ou la facture PDF;
stop
@enduml
```

**B.25 — `25_act_traitement_commande.puml`**

Source de la figure 25 — Activité de traitement d'une commande.

```plantuml
@startuml
!pragma layout smetana
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 10
skinparam shadowing false
skinparam activity {
  BackgroundColor #F2F6FC
  BorderColor #31456A
  ArrowColor #31456A
  DiamondBackgroundColor #FFF4D6
  DiamondBorderColor #8C6D1F
}
skinparam partition {
  BorderColor #8C9BB3
  BackgroundColor #FBFCFE
}

start
:lister les lignes en attente;
:exécuter le contrôle d'expiration à 3 heures;
if (ligne expirée et sans paiement ?) then (oui)
  :passer la ligne à Annulée;
else (non)
  :charger le stock et l'ordonnance;
  if (stock suffisant, produit non expiré\net ordonnance valide ?) then (oui)
    :confirmer la ligne;
    :figer le prix unitaire et la date;
  else (non)
    :refuser la ligne;
  endif
endif
if (toutes les lignes du lot sont traitées ?) then (oui)
  :proposer le paiement au client;
else (non)
  :attendre les autres lignes;
endif
stop
@enduml
```

**B.26 — `26_act_reapprovisionnement.puml`**

Source de la figure 26 — Activité de réapprovisionnement et de sortie de stock.

```plantuml
@startuml
!pragma layout smetana
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 10
skinparam shadowing false
skinparam activity {
  BackgroundColor #F2F6FC
  BorderColor #31456A
  ArrowColor #31456A
  DiamondBackgroundColor #FFF4D6
  DiamondBorderColor #8C6D1F
}
skinparam partition {
  BorderColor #8C9BB3
  BackgroundColor #FBFCFE
}

start
:choisir un médicament;
:choisir le type d'opération;
if (entrée de stock ?) then (oui)
  :saisir la quantité reçue;
  :augmenter le stock;
else (non)
  if (sortie pour péremption ?) then (oui)
    :solder le stock restant;
  else (non)
    :saisir la quantité sortie;
    :diminuer le stock;
  endif
endif
if (quantité strictement positive ?) then (oui)
  :enregistrer le mouvement;
  :recalculer les alertes;
  :journaliser l'opération;
else (non)
  :refuser RG-16;
endif
stop
@enduml
```

**B.27 — `27_composants.puml`**

Source de la figure 27 — Diagramme de composants.

```plantuml
@startuml
!pragma layout smetana
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 10
skinparam shadowing false
skinparam packageStyle rectangle
skinparam componentStyle rectangle
skinparam component {
  BackgroundColor #F2F6FC
  BorderColor #31456A
}
skinparam interface {
  BackgroundColor #FFFFFF
  BorderColor #31456A
}
package "Présentation" {
  [Vues JavaFX / FXML] as UI
  [Contrôleurs] as CTRL
}
package "Métier" {
  [Services métier] as SVC
  [Contrôle d'accès] as ACL
  [Planificateur d'expiration] as SCH
}
package "Persistance" {
  [Interfaces DAO] as DAO
  [Implémentations JDBC] as DAOIMPL
  [Connexion MySQL] as DB
}
package "Domaine" {
  [Modèles et records] as MODEL
}
package "Utilitaires" {
  [Sécurité et session] as SEC
  [PDF, CSV, e-mail, QR] as UTIL
}
database "MySQL 8" as MYSQL
cloud "SMTP" as SMTP
folder "Système de fichiers" as FS
UI --> CTRL
CTRL --> SVC
CTRL --> ACL
SVC --> ACL
SVC --> MODEL
SVC --> DAO
SCH --> SVC
DAO <|.. DAOIMPL
DAOIMPL --> DB
DB --> MYSQL
SVC --> SEC
SVC --> UTIL
UTIL --> SMTP
UTIL --> FS
CTRL --> MODEL
@enduml
```

**B.28 — `28_deploiement.puml`**

Source de la figure 28 — Diagramme de déploiement.

```plantuml
@startuml
!pragma layout smetana
skinparam backgroundColor #FFFFFF
skinparam defaultFontName "DejaVu Sans"
skinparam defaultFontSize 10
skinparam shadowing false
skinparam packageStyle rectangle
skinparam node {
  BackgroundColor #F2F6FC
  BorderColor #31456A
}
skinparam database {
  BackgroundColor #FFF4D6
  BorderColor #8C6D1F
}
node "Poste de l'officine" {
  node "JVM Java 21" {
    artifact "SmartPharmacy.jar" as APP
    artifact "JavaFX 21.0.11" as FX
    artifact "PlantUML (documentation)" as DOC
  }
  node "Navigateur PDF" as PDF
}
node "Serveur de base de données" {
  database "MySQL 8 — InnoDB" as DB
}
cloud "Serveur SMTP" as SMTP
node "Imprimante / dossier d'export" as PRINT
APP --> DB : JDBC/TCP 3306
APP --> SMTP : SMTP/TLS
APP --> PRINT : PDF / impression
FX --> APP
PDF --> PRINT
@enduml
```


# Annexe C — Table des figures

[[INDEX_FIGURES]]

# Annexe D — Table des tableaux

[[INDEX_TABLES]]
