/*==============================================================*/
/* Nom de SGBD :  MySQL 5.0                                     */
/* Date de création :  21/08/2026 08:00:59                      */
/*==============================================================*/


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

drop table if exists RESERVATION;

drop table if exists STOCK;

drop table if exists UTILISATEUR;

drop table if exists VENTE;

/*==============================================================*/
/* Table : ADMINISTRATEUR                                       */
/*==============================================================*/
create table ADMINISTRATEUR
(
   IDUTIL               int not null,
   USERNAME             longtext,
   TELEPHONE            longtext,
   NOM                  longtext,
   MOTDEPAS             longtext,
   DATEDERNIERSUPERVISION timestamp,
   primary key (IDUTIL)
);

/*==============================================================*/
/* Table : CATEGORIE                                            */
/*==============================================================*/
create table CATEGORIE
(
   IDCAT                int not null,
   NOM                  longtext,
   primary key (IDCAT)
);

/*==============================================================*/
/* Table : CLIENT                                               */
/*==============================================================*/
create table CLIENT
(
   NOM                  longtext,
   PRENOM               longtext,
   TELEPHONE            longtext,
   ADRESSE              longtext,
   EMAIL                varchar(15),
   IDCL                 int not null,
   primary key (IDCL)
);

/*==============================================================*/
/* Table : DETAILVENTE                                          */
/*==============================================================*/
create table DETAILVENTE
(
   IDDET                int not null,
   IDMED                int not null,
   IDVENT               int not null,
   QUANTITE             int,
   PRIXUNITAIRE         float,
   MONTANT              float,
   primary key (IDDET)
);

/*==============================================================*/
/* Table : FACTURE                                              */
/*==============================================================*/
create table FACTURE
(
   IDFAC                int not null,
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
   INFOUR               int not null,
   NOMENTREPRISE        longtext,
   NOMRESPONSABLE       longtext,
   TELEPHONE            longtext,
   ADRESSE              longtext,
   EMAIL                varchar(15),
   primary key (INFOUR)
);

/*==============================================================*/
/* Table : JOURNALACTIVITE                                      */
/*==============================================================*/
create table JOURNALACTIVITE
(
   IDJOURNAL            int not null,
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
   IDMED                int not null,
   INFOUR               int not null,
   IDCAT                int not null,
   NOM                  longtext,
   DESCRIPTION          longtext,
   PRIXACHAT            float,
   PRIXVENTE            float,
   QUANTITESTOCK        int,
   SEUILMINIMAL         int,
   DATEEXPIRATION       date,
   DATEFABRICATION      date,
   TYPEVENTE            longtext,
   primary key (IDMED)
);

/*==============================================================*/
/* Table : MOUVEMENT                                            */
/*==============================================================*/
create table MOUVEMENT
(
   IDMOUV               int not null,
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
   ADM_IDUTIL           int not null,
   USERNAME             longtext,
   TELEPHONE            longtext,
   NOM                  longtext,
   MOTDEPAS             longtext,
   NUMEROORDRE          varchar(15),
   DATEEMBAUCHE         date,
   primary key (IDUTIL)
);

/*==============================================================*/
/* Table : RESERVATION                                          */
/*==============================================================*/
create table RESERVATION
(
   IDRES                int not null,
   IDMED                int not null,
   IDCL                 int not null,
   DATERES              timestamp,
   QUANTITE             int,
   STATUT               longtext,
   primary key (IDRES)
);

/*==============================================================*/
/* Table : STOCK                                                */
/*==============================================================*/
create table STOCK
(
   IDSTOC               int not null,
   IDMED                int not null,
   QUANTIEDISPONIBLE    int,
   primary key (IDSTOC)
);

/*==============================================================*/
/* Table : UTILISATEUR                                          */
/*==============================================================*/
create table UTILISATEUR
(
   IDUTIL               int not null,
   USERNAME             longtext,
   TELEPHONE            longtext,
   NOM                  longtext,
   MOTDEPAS             longtext,
   primary key (IDUTIL)
);

/*==============================================================*/
/* Table : VENTE                                                */
/*==============================================================*/
create table VENTE
(
   IDVENT               int not null,
   IDCL                 int not null,
   IDUTIL               int not null,
   DATEVENT             timestamp,
   MONTANTTOTAL         float,
   primary key (IDVENT)
);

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

alter table PHARMACIEN add constraint FK_ADMINISTRATION foreign key (ADM_IDUTIL)
      references ADMINISTRATEUR (IDUTIL) on delete restrict on update restrict;

alter table PHARMACIEN add constraint FK_HERITAGE_2 foreign key (IDUTIL)
      references UTILISATEUR (IDUTIL) on delete restrict on update restrict;

alter table RESERVATION add constraint FK_DEMANDE foreign key (IDCL)
      references CLIENT (IDCL) on delete restrict on update restrict;

alter table RESERVATION add constraint FK_RESERVER foreign key (IDMED)
      references MEDICAMENT (IDMED) on delete restrict on update restrict;

alter table STOCK add constraint FK_POSSEDE foreign key (IDMED)
      references MEDICAMENT (IDMED) on delete restrict on update restrict;

alter table VENTE add constraint FK_EFFECTUE foreign key (IDCL)
      references CLIENT (IDCL) on delete restrict on update restrict;

alter table VENTE add constraint FK_ENREGISTRE foreign key (IDUTIL)
      references PHARMACIEN (IDUTIL) on delete restrict on update restrict;

