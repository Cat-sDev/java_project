/*==============================================================*/
/* Nom de SGBD :  MySQL 5.0                                     */
/* Date de cr�ation :  21/08/2026 08:00:59                      */
/*==============================================================*/

SET FOREIGN_KEY_CHECKS = 0;

drop table if exists UTILISATEUR;

drop table if exists ADMINISTRATEUR;

drop table if exists CATEGORIE;

drop table if exists CLIENT;

drop table if exists DETAILVENTE;

drop table if exists FACTURE;

drop table if exists FOURNISSEUR;

drop table if exists JOURNALACTIVITE;

drop table if exists MEDICAMENT;

drop table if exists MOUVEMENT;

drop table if exists PHARMACIEN;

drop table if exists ORDONNANCE;

drop table if exists RESERVATION;

drop table if exists LOTRESERVATION;

drop table if exists STOCK;

drop table if exists VENTE;

SET FOREIGN_KEY_CHECKS = 1;


/*==============================================================*/
/* Table : UTILISATEUR                                          */
/*==============================================================*/
create table UTILISATEUR
(
   IDUTIL               int not null AUTO_INCREMENT,
   PRENOM             longtext,
   NOM                  longtext,
   EMAIL                varchar(100) unique,
   TELEPHONE            longtext,
   MOTDEPASS             longtext,
   primary key (IDUTIL)
);

/*==============================================================*/
/* Table : ADMINISTRATEUR                                       */
/*==============================================================*/
create table ADMINISTRATEUR
(
   IDUTIL               int not null,
   DATEDERNIERSUPERVISION timestamp,
   primary key (IDUTIL)
);

/*==============================================================*/
/* Table : CATEGORIE                                            */
/*==============================================================*/
create table CATEGORIE
(
   IDCAT                int not null AUTO_INCREMENT,
   NOM                  longtext,
   primary key (IDCAT)
);

/*==============================================================*/
/* Table : CLIENT                                               */
/*==============================================================*/
create table CLIENT
(
   IDUTIL               int not null,
   IDCL                 int not null AUTO_INCREMENT,
   ADRESSE              longtext,
   primary key (IDCL)
);

/*==============================================================*/
/* Table : DETAILVENTE                                          */
/*==============================================================*/
create table DETAILVENTE
(
   IDDET                int not null AUTO_INCREMENT,
   IDMED                int not null,
   IDVENT               int not null,
   QUANTITE             int,
   PRIXUNITAIRE         float,
   MONTANT              float,
   primary key (IDDET),

   CONSTRAINT CHK_PRIX CHECK (MONTANT <= QUANTITE * PRIXUNITAIRE)
);

/*==============================================================*/
/* Table : FACTURE                                              */
/*==============================================================*/
create table FACTURE
(
   IDFAC                int not null AUTO_INCREMENT,
   IDVENT               int,
   NUMERO               varchar(15),
   DATEFACTURE          timestamp,
   MONNTANTTOTAL        float,
   primary key (IDFAC)
);

/*==============================================================*/
/* Table : FOURNISSEUR                                          */
/*==============================================================*/
create table FOURNISSEUR
(
   INFOUR               int not null AUTO_INCREMENT,
   NOMENTREPRISE        longtext,
   NOMRESPONSABLE       longtext,
   TELEPHONE            longtext,
   ADRESSE              longtext,
   EMAIL                varchar(100) unique,
   primary key (INFOUR)
);

/*==============================================================*/
/* Table : JOURNALACTIVITE                                      */
/*==============================================================*/
create table JOURNALACTIVITE
(
   IDJOURNAL            int not null AUTO_INCREMENT,
   IDUTIL               int not null,
   ACTION               longtext,
   DATEHEURE            timestamp,
   primary key (IDJOURNAL)
);

/*==============================================================*/
/* Table : MEDICAMENT                                           */
/*==============================================================*/
create table MEDICAMENT
(
   IDMED                int not null AUTO_INCREMENT,
   INFOUR               int not null,
   IDCAT                int not null,
   NOM                  longtext,
   DESCRIPTION          longtext,
   PRIXACHAT            float,
   PRIXVENTE            float,
   SEUILMINIMAL         int,
   DATEEXPIRATION       date,
   DATEFABRICATION      date,
   TYPEVENTE            longtext,
   IMAGE                varchar(255),
   primary key (IDMED),

    constraint CHK_PRIX_COM check (PRIXVENTE >= PRIXACHAT),
    constraint CHK_DATE check (DATEEXPIRATION > DATEFABRICATION),
    constraint CHK_SEUIL check (SEUILMINIMAL > 0)
);

/*==============================================================*/
/* Table : MOUVEMENT                                            */
/*==============================================================*/
create table MOUVEMENT
(
   IDMOUV               int not null AUTO_INCREMENT,
   IDSTOC               int not null,
   TYPE                 longtext,
   QUANTITE             int,
   DATEMOUV             date,
   primary key (IDMOUV)
);

/*==============================================================*/
/* Table : PHARMACIEN                                           */
/*==============================================================*/
create table PHARMACIEN
(
   IDUTIL               int not null,
   NUMEROORDRE          varchar(15),
   DATEEMBAUCHE         date,
   SUSPENDU             tinyint(1) not null default 0,
   primary key (IDUTIL)
);

/*==============================================================*/
/* Table : ORDONNANCE                                           */
/*==============================================================*/
create table ORDONNANCE
(
   IDORD                int not null AUTO_INCREMENT,
   IDCL                 int not null,
   NOMORIGINAL          varchar(255) not null,
   TYPEMIME             varchar(100) not null,
   TAILLE               bigint not null,
   CONTENU              longblob not null,
   DATEUPLOAD           timestamp not null default current_timestamp,
   STATUT               varchar(20) not null default 'En attente',
   IDPHARMACIEN         int,
   DATECONTROLE         timestamp null,
   primary key (IDORD)
);

/*==============================================================*/
/* Table : LOTRESERVATION                                       */
/*==============================================================*/
create table LOTRESERVATION
(
   IDLOT                int not null AUTO_INCREMENT,
   IDCL                 int not null,
   DATERES              timestamp not null default current_timestamp,
   primary key (IDLOT)
);

/*==============================================================*/
/* Table : RESERVATION                                          */
/*==============================================================*/
create table RESERVATION
(
   IDRES                int not null AUTO_INCREMENT,
   IDLOT                int not null,
   IDMED                int not null,
   IDCL                 int not null,
   DATERES              timestamp,
   QUANTITE             int,
   STATUT               longtext,
   IDORD                int,
   primary key (IDRES)
);

/*==============================================================*/
/* Table : STOCK                                                */
/*==============================================================*/
create table STOCK
(
   IDSTOC               int not null AUTO_INCREMENT,
   IDMED                int not null,
   QUANTIEDISPONIBLE    int,
   primary key (IDSTOC)
);

/*==============================================================*/
/* Table : VENTE                                                */
/*==============================================================*/
create table VENTE
(
   IDVENT               int not null AUTO_INCREMENT,
   IDCL                 int not null,
   IDUTIL               int not null,
   DATEVENTE             timestamp,
   MONTANTTOTAL         float,
   primary key (IDVENT)
);

alter table CLIENT add constraint UNQ_CLIENT_UTIL unique (IDUTIL);

alter table ADMINISTRATEUR add constraint FK_ADMIN foreign key (IDUTIL)
      references UTILISATEUR (IDUTIL) on delete restrict on update restrict;

alter table DETAILVENTE add constraint FK_CONSERVE foreign key (IDMED)
      references MEDICAMENT (IDMED) on delete restrict on update restrict;

alter table DETAILVENTE add constraint FK_FAIT foreign key (IDVENT)
      references VENTE (IDVENT) on delete restrict on update restrict;

alter table FACTURE add constraint FK_ENTRAINE foreign key (IDVENT)
      references VENTE (IDVENT) on delete restrict on update restrict;

alter table JOURNALACTIVITE add constraint FK_GENERE foreign key (IDUTIL)
      references UTILISATEUR (IDUTIL) on delete restrict on update restrict;

alter table MEDICAMENT add constraint FK_CLASSE foreign key (IDCAT)
      references CATEGORIE (IDCAT) on delete restrict on update restrict;

alter table MEDICAMENT add constraint FK_FOURNIT foreign key (INFOUR)
      references FOURNISSEUR (INFOUR) on delete restrict on update restrict;

alter table MOUVEMENT add constraint FK_HISTORIQUE foreign key (IDSTOC)
      references STOCK (IDSTOC) on delete restrict on update restrict;

alter table PHARMACIEN add constraint FK_HERITAGE_2 foreign key (IDUTIL)
      references UTILISATEUR (IDUTIL) on delete restrict on update restrict;

alter table CLIENT add constraint FK_HERITAGE_3 foreign key (IDUTIL)
      references UTILISATEUR (IDUTIL) on delete restrict on update restrict;

alter table ORDONNANCE add constraint FK_ORD_CLIENT foreign key (IDCL)
      references CLIENT (IDCL) on delete restrict on update restrict;

alter table ORDONNANCE add constraint FK_ORD_PHARMACIEN foreign key (IDPHARMACIEN)
      references PHARMACIEN (IDUTIL) on delete restrict on update restrict;

alter table LOTRESERVATION add constraint FK_LOT_CLIENT foreign key (IDCL)
      references CLIENT (IDCL) on delete restrict on update restrict;

alter table RESERVATION add constraint FK_RES_LOT foreign key (IDLOT)
      references LOTRESERVATION (IDLOT) on delete restrict on update restrict;

alter table RESERVATION add constraint FK_DEMANDE foreign key (IDCL)
      references CLIENT (IDCL) on delete restrict on update restrict;

alter table RESERVATION add constraint FK_RESERVER foreign key (IDMED)
      references MEDICAMENT (IDMED) on delete restrict on update restrict;

alter table RESERVATION add constraint FK_RES_ORD foreign key (IDORD)
      references ORDONNANCE (IDORD) on delete set null on update restrict;

alter table STOCK add constraint FK_POSSEDE foreign key (IDMED)
      references MEDICAMENT (IDMED) on delete restrict on update restrict;

alter table VENTE add constraint FK_EFFECTUE foreign key (IDCL)
      references CLIENT (IDCL) on delete restrict on update restrict;

alter table VENTE add constraint FK_ENREGISTRE foreign key (IDUTIL)
      references PHARMACIEN (IDUTIL) on delete restrict on update restrict;

