CREATE TABLE IF NOT EXISTS ORDONNANCE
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

ALTER TABLE RESERVATION ADD COLUMN IDORD int null;

ALTER TABLE ORDONNANCE ADD CONSTRAINT FK_ORD_CLIENT
      FOREIGN KEY (IDCL) REFERENCES CLIENT (IDCL)
      ON DELETE RESTRICT ON UPDATE RESTRICT;

ALTER TABLE ORDONNANCE ADD CONSTRAINT FK_ORD_PHARMACIEN
      FOREIGN KEY (IDPHARMACIEN) REFERENCES PHARMACIEN (IDUTIL)
      ON DELETE RESTRICT ON UPDATE RESTRICT;

ALTER TABLE RESERVATION ADD CONSTRAINT FK_RES_ORD
      FOREIGN KEY (IDORD) REFERENCES ORDONNANCE (IDORD)
      ON DELETE SET NULL ON UPDATE RESTRICT;
