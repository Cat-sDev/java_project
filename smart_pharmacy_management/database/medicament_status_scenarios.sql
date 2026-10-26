-- 20 scenarios pour chaque cas : expire, expiration proche, stock faible, rupture.
-- Les dates sont relatives a CURDATE() et le script est reexecutable.
USE smart_pharmacy_management;

START TRANSACTION;

-- Conserve les scenarios deja crees sur les medicaments existants.
UPDATE MEDICAMENT
SET DATEFABRICATION = DATE_SUB(CURDATE(), INTERVAL 2 YEAR),
    DATEEXPIRATION = DATE_SUB(CURDATE(), INTERVAL 20 DAY)
WHERE IDMED = 5;
UPDATE MEDICAMENT
SET DATEFABRICATION = DATE_SUB(CURDATE(), INTERVAL 2 YEAR),
    DATEEXPIRATION = DATE_SUB(CURDATE(), INTERVAL 3 DAY)
WHERE IDMED = 12;
UPDATE MEDICAMENT
SET DATEFABRICATION = DATE_SUB(CURDATE(), INTERVAL 1 YEAR),
    DATEEXPIRATION = DATE_ADD(CURDATE(), INTERVAL 12 DAY)
WHERE IDMED = 6;
UPDATE MEDICAMENT
SET DATEFABRICATION = DATE_SUB(CURDATE(), INTERVAL 1 YEAR),
    DATEEXPIRATION = DATE_ADD(CURDATE(), INTERVAL 25 DAY)
WHERE IDMED = 16;
UPDATE STOCK SET QUANTIEDISPONIBLE = 6 WHERE IDMED = 7;
UPDATE STOCK SET QUANTIEDISPONIBLE = 4 WHERE IDMED = 17;
UPDATE STOCK SET QUANTIEDISPONIBLE = 2 WHERE IDMED = 23;
UPDATE STOCK SET QUANTIEDISPONIBLE = 8 WHERE IDMED = 14;
UPDATE STOCK SET QUANTIEDISPONIBLE = 0 WHERE IDMED = 22;
UPDATE STOCK SET QUANTIEDISPONIBLE = 0 WHERE IDMED = 25;

-- Table temporaire : 18 expires + 18 proches + 16 stocks faibles + 18 ruptures.
DROP TEMPORARY TABLE IF EXISTS TMP_SCENARIOS;
CREATE TEMPORARY TABLE TMP_SCENARIOS (
    NOM varchar(255) NOT NULL,
    IDCAT int NOT NULL,
    INFOUR int NOT NULL,
    DESCRIPTION text,
    PRIXACHAT float,
    PRIXVENTE float,
    SEUILMINIMAL int,
    DATEFABRICATION date,
    DATEEXPIRATION date,
    TYPEVENTE varchar(50),
    QUANTITE int
);

INSERT INTO TMP_SCENARIOS
(NOM, IDCAT, INFOUR, DESCRIPTION, PRIXACHAT, PRIXVENTE, SEUILMINIMAL,
 DATEFABRICATION, DATEEXPIRATION, TYPEVENTE, QUANTITE)
VALUES
('Paracetamol 500 mg - Lot EXP-01', 1, 1, 'Produit de demonstration pour tester le statut expire (lot EXP-01).', 250, 500, 20, DATE_SUB(CURDATE(), INTERVAL 730 DAY), DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'Libre', 40) ,
('Paracetamol 1000 mg - Lot EXP-02', 1, 1, 'Produit de demonstration pour tester le statut expire (lot EXP-02).', 400, 750, 15, DATE_SUB(CURDATE(), INTERVAL 730 DAY), DATE_SUB(CURDATE(), INTERVAL 6 DAY), 'Libre', 35) ,
('Amoxicilline 500 mg - Lot EXP-03', 2, 2, 'Produit de demonstration pour tester le statut expire (lot EXP-03).', 1200, 1800, 10, DATE_SUB(CURDATE(), INTERVAL 730 DAY), DATE_SUB(CURDATE(), INTERVAL 7 DAY), 'Ordonnance', 30) ,
('Amoxicilline 1 g - Lot EXP-04', 2, 2, 'Produit de demonstration pour tester le statut expire (lot EXP-04).', 1800, 2500, 10, DATE_SUB(CURDATE(), INTERVAL 730 DAY), DATE_SUB(CURDATE(), INTERVAL 8 DAY), 'Ordonnance', 30) ,
('Artemether Lumefantrine - Lot EXP-05', 3, 3, 'Produit de demonstration pour tester le statut expire (lot EXP-05).', 1500, 2200, 15, DATE_SUB(CURDATE(), INTERVAL 730 DAY), DATE_SUB(CURDATE(), INTERVAL 9 DAY), 'Ordonnance', 35) ,
('Coartem 20/120 mg - Lot EXP-06', 3, 3, 'Produit de demonstration pour tester le statut expire (lot EXP-06).', 2000, 2800, 10, DATE_SUB(CURDATE(), INTERVAL 730 DAY), DATE_SUB(CURDATE(), INTERVAL 10 DAY), 'Ordonnance', 30) ,
('Ibuprofene 400 mg - Lot EXP-07', 4, 4, 'Produit de demonstration pour tester le statut expire (lot EXP-07).', 500, 900, 15, DATE_SUB(CURDATE(), INTERVAL 730 DAY), DATE_SUB(CURDATE(), INTERVAL 11 DAY), 'Libre', 35) ,
('Diclofenac 50 mg - Lot EXP-08', 4, 4, 'Produit de demonstration pour tester le statut expire (lot EXP-08).', 600, 1000, 15, DATE_SUB(CURDATE(), INTERVAL 730 DAY), DATE_SUB(CURDATE(), INTERVAL 12 DAY), 'Ordonnance', 35) ,
('Cetirizine 10 mg - Lot EXP-09', 5, 5, 'Produit de demonstration pour tester le statut expire (lot EXP-09).', 350, 700, 20, DATE_SUB(CURDATE(), INTERVAL 730 DAY), DATE_SUB(CURDATE(), INTERVAL 13 DAY), 'Libre', 40) ,
('Vitamine C 500 mg - Lot EXP-10', 6, 5, 'Produit de demonstration pour tester le statut expire (lot EXP-10).', 800, 1200, 20, DATE_SUB(CURDATE(), INTERVAL 730 DAY), DATE_SUB(CURDATE(), INTERVAL 14 DAY), 'Libre', 40) ,
('Vitamine D3 - Lot EXP-11', 6, 6, 'Produit de demonstration pour tester le statut expire (lot EXP-11).', 1500, 2200, 10, DATE_SUB(CURDATE(), INTERVAL 730 DAY), DATE_SUB(CURDATE(), INTERVAL 15 DAY), 'Libre', 30) ,
('Betadine Solution - Lot EXP-12', 7, 6, 'Produit de demonstration pour tester le statut expire (lot EXP-12).', 1800, 2800, 10, DATE_SUB(CURDATE(), INTERVAL 730 DAY), DATE_SUB(CURDATE(), INTERVAL 16 DAY), 'Libre', 30) ,
('Clotrimazole Creme - Lot EXP-13', 8, 7, 'Produit de demonstration pour tester le statut expire (lot EXP-13).', 1000, 1600, 10, DATE_SUB(CURDATE(), INTERVAL 730 DAY), DATE_SUB(CURDATE(), INTERVAL 17 DAY), 'Libre', 30) ,
('Hydrocortisone Creme - Lot EXP-14', 8, 7, 'Produit de demonstration pour tester le statut expire (lot EXP-14).', 1200, 1900, 8, DATE_SUB(CURDATE(), INTERVAL 730 DAY), DATE_SUB(CURDATE(), INTERVAL 18 DAY), 'Ordonnance', 28) ,
('Omeprazole 20 mg - Lot EXP-15', 9, 8, 'Produit de demonstration pour tester le statut expire (lot EXP-15).', 700, 1200, 15, DATE_SUB(CURDATE(), INTERVAL 730 DAY), DATE_SUB(CURDATE(), INTERVAL 19 DAY), 'Ordonnance', 35) ,
('Gaviscon - Lot EXP-16', 9, 8, 'Produit de demonstration pour tester le statut expire (lot EXP-16).', 1800, 2800, 10, DATE_SUB(CURDATE(), INTERVAL 730 DAY), DATE_SUB(CURDATE(), INTERVAL 20 DAY), 'Libre', 30) ,
('Amlodipine 5 mg - Lot EXP-17', 10, 1, 'Produit de demonstration pour tester le statut expire (lot EXP-17).', 900, 1400, 10, DATE_SUB(CURDATE(), INTERVAL 730 DAY), DATE_SUB(CURDATE(), INTERVAL 21 DAY), 'Ordonnance', 30) ,
('Atenolol 50 mg - Lot EXP-18', 10, 2, 'Produit de demonstration pour tester le statut expire (lot EXP-18).', 800, 1300, 10, DATE_SUB(CURDATE(), INTERVAL 730 DAY), DATE_SUB(CURDATE(), INTERVAL 22 DAY), 'Ordonnance', 30) ,
('Paracetamol 500 mg - Lot PRO-01', 1, 1, 'Produit de demonstration pour tester le statut expiration proche (lot PRO-01).', 250, 500, 20, DATE_SUB(CURDATE(), INTERVAL 365 DAY), DATE_ADD(CURDATE(), INTERVAL 4 DAY), 'Libre', 40) ,
('Paracetamol 1000 mg - Lot PRO-02', 1, 1, 'Produit de demonstration pour tester le statut expiration proche (lot PRO-02).', 400, 750, 15, DATE_SUB(CURDATE(), INTERVAL 365 DAY), DATE_ADD(CURDATE(), INTERVAL 5 DAY), 'Libre', 35) ,
('Amoxicilline 500 mg - Lot PRO-03', 2, 2, 'Produit de demonstration pour tester le statut expiration proche (lot PRO-03).', 1200, 1800, 10, DATE_SUB(CURDATE(), INTERVAL 365 DAY), DATE_ADD(CURDATE(), INTERVAL 6 DAY), 'Ordonnance', 30) ,
('Amoxicilline 1 g - Lot PRO-04', 2, 2, 'Produit de demonstration pour tester le statut expiration proche (lot PRO-04).', 1800, 2500, 10, DATE_SUB(CURDATE(), INTERVAL 365 DAY), DATE_ADD(CURDATE(), INTERVAL 7 DAY), 'Ordonnance', 30) ,
('Artemether Lumefantrine - Lot PRO-05', 3, 3, 'Produit de demonstration pour tester le statut expiration proche (lot PRO-05).', 1500, 2200, 15, DATE_SUB(CURDATE(), INTERVAL 365 DAY), DATE_ADD(CURDATE(), INTERVAL 8 DAY), 'Ordonnance', 35) ,
('Coartem 20/120 mg - Lot PRO-06', 3, 3, 'Produit de demonstration pour tester le statut expiration proche (lot PRO-06).', 2000, 2800, 10, DATE_SUB(CURDATE(), INTERVAL 365 DAY), DATE_ADD(CURDATE(), INTERVAL 9 DAY), 'Ordonnance', 30) ,
('Ibuprofene 400 mg - Lot PRO-07', 4, 4, 'Produit de demonstration pour tester le statut expiration proche (lot PRO-07).', 500, 900, 15, DATE_SUB(CURDATE(), INTERVAL 365 DAY), DATE_ADD(CURDATE(), INTERVAL 10 DAY), 'Libre', 35) ,
('Diclofenac 50 mg - Lot PRO-08', 4, 4, 'Produit de demonstration pour tester le statut expiration proche (lot PRO-08).', 600, 1000, 15, DATE_SUB(CURDATE(), INTERVAL 365 DAY), DATE_ADD(CURDATE(), INTERVAL 11 DAY), 'Ordonnance', 35) ,
('Cetirizine 10 mg - Lot PRO-09', 5, 5, 'Produit de demonstration pour tester le statut expiration proche (lot PRO-09).', 350, 700, 20, DATE_SUB(CURDATE(), INTERVAL 365 DAY), DATE_ADD(CURDATE(), INTERVAL 12 DAY), 'Libre', 40) ,
('Vitamine C 500 mg - Lot PRO-10', 6, 5, 'Produit de demonstration pour tester le statut expiration proche (lot PRO-10).', 800, 1200, 20, DATE_SUB(CURDATE(), INTERVAL 365 DAY), DATE_ADD(CURDATE(), INTERVAL 13 DAY), 'Libre', 40) ,
('Vitamine D3 - Lot PRO-11', 6, 6, 'Produit de demonstration pour tester le statut expiration proche (lot PRO-11).', 1500, 2200, 10, DATE_SUB(CURDATE(), INTERVAL 365 DAY), DATE_ADD(CURDATE(), INTERVAL 14 DAY), 'Libre', 30) ,
('Betadine Solution - Lot PRO-12', 7, 6, 'Produit de demonstration pour tester le statut expiration proche (lot PRO-12).', 1800, 2800, 10, DATE_SUB(CURDATE(), INTERVAL 365 DAY), DATE_ADD(CURDATE(), INTERVAL 15 DAY), 'Libre', 30) ,
('Clotrimazole Creme - Lot PRO-13', 8, 7, 'Produit de demonstration pour tester le statut expiration proche (lot PRO-13).', 1000, 1600, 10, DATE_SUB(CURDATE(), INTERVAL 365 DAY), DATE_ADD(CURDATE(), INTERVAL 16 DAY), 'Libre', 30) ,
('Hydrocortisone Creme - Lot PRO-14', 8, 7, 'Produit de demonstration pour tester le statut expiration proche (lot PRO-14).', 1200, 1900, 8, DATE_SUB(CURDATE(), INTERVAL 365 DAY), DATE_ADD(CURDATE(), INTERVAL 17 DAY), 'Ordonnance', 28) ,
('Omeprazole 20 mg - Lot PRO-15', 9, 8, 'Produit de demonstration pour tester le statut expiration proche (lot PRO-15).', 700, 1200, 15, DATE_SUB(CURDATE(), INTERVAL 365 DAY), DATE_ADD(CURDATE(), INTERVAL 18 DAY), 'Ordonnance', 35) ,
('Gaviscon - Lot PRO-16', 9, 8, 'Produit de demonstration pour tester le statut expiration proche (lot PRO-16).', 1800, 2800, 10, DATE_SUB(CURDATE(), INTERVAL 365 DAY), DATE_ADD(CURDATE(), INTERVAL 19 DAY), 'Libre', 30) ,
('Amlodipine 5 mg - Lot PRO-17', 10, 1, 'Produit de demonstration pour tester le statut expiration proche (lot PRO-17).', 900, 1400, 10, DATE_SUB(CURDATE(), INTERVAL 365 DAY), DATE_ADD(CURDATE(), INTERVAL 20 DAY), 'Ordonnance', 30) ,
('Atenolol 50 mg - Lot PRO-18', 10, 2, 'Produit de demonstration pour tester le statut expiration proche (lot PRO-18).', 800, 1300, 10, DATE_SUB(CURDATE(), INTERVAL 365 DAY), DATE_ADD(CURDATE(), INTERVAL 21 DAY), 'Ordonnance', 30) ,
('Paracetamol 500 mg - Lot FAI-01', 1, 1, 'Produit de demonstration pour tester le statut stock faible (lot FAI-01).', 250, 500, 20, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 181 DAY), 'Libre', 10) ,
('Paracetamol 1000 mg - Lot FAI-02', 1, 1, 'Produit de demonstration pour tester le statut stock faible (lot FAI-02).', 400, 750, 15, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 182 DAY), 'Libre', 7) ,
('Amoxicilline 500 mg - Lot FAI-03', 2, 2, 'Produit de demonstration pour tester le statut stock faible (lot FAI-03).', 1200, 1800, 10, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 183 DAY), 'Ordonnance', 5) ,
('Amoxicilline 1 g - Lot FAI-04', 2, 2, 'Produit de demonstration pour tester le statut stock faible (lot FAI-04).', 1800, 2500, 10, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 184 DAY), 'Ordonnance', 5) ,
('Artemether Lumefantrine - Lot FAI-05', 3, 3, 'Produit de demonstration pour tester le statut stock faible (lot FAI-05).', 1500, 2200, 15, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 185 DAY), 'Ordonnance', 7) ,
('Coartem 20/120 mg - Lot FAI-06', 3, 3, 'Produit de demonstration pour tester le statut stock faible (lot FAI-06).', 2000, 2800, 10, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 186 DAY), 'Ordonnance', 5) ,
('Ibuprofene 400 mg - Lot FAI-07', 4, 4, 'Produit de demonstration pour tester le statut stock faible (lot FAI-07).', 500, 900, 15, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 187 DAY), 'Libre', 7) ,
('Diclofenac 50 mg - Lot FAI-08', 4, 4, 'Produit de demonstration pour tester le statut stock faible (lot FAI-08).', 600, 1000, 15, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 188 DAY), 'Ordonnance', 7) ,
('Cetirizine 10 mg - Lot FAI-09', 5, 5, 'Produit de demonstration pour tester le statut stock faible (lot FAI-09).', 350, 700, 20, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 189 DAY), 'Libre', 10) ,
('Vitamine C 500 mg - Lot FAI-10', 6, 5, 'Produit de demonstration pour tester le statut stock faible (lot FAI-10).', 800, 1200, 20, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 190 DAY), 'Libre', 10) ,
('Vitamine D3 - Lot FAI-11', 6, 6, 'Produit de demonstration pour tester le statut stock faible (lot FAI-11).', 1500, 2200, 10, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 191 DAY), 'Libre', 5) ,
('Betadine Solution - Lot FAI-12', 7, 6, 'Produit de demonstration pour tester le statut stock faible (lot FAI-12).', 1800, 2800, 10, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 192 DAY), 'Libre', 5) ,
('Clotrimazole Creme - Lot FAI-13', 8, 7, 'Produit de demonstration pour tester le statut stock faible (lot FAI-13).', 1000, 1600, 10, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 193 DAY), 'Libre', 5) ,
('Hydrocortisone Creme - Lot FAI-14', 8, 7, 'Produit de demonstration pour tester le statut stock faible (lot FAI-14).', 1200, 1900, 8, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 194 DAY), 'Ordonnance', 4) ,
('Omeprazole 20 mg - Lot FAI-15', 9, 8, 'Produit de demonstration pour tester le statut stock faible (lot FAI-15).', 700, 1200, 15, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 195 DAY), 'Ordonnance', 7) ,
('Gaviscon - Lot FAI-16', 9, 8, 'Produit de demonstration pour tester le statut stock faible (lot FAI-16).', 1800, 2800, 10, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 196 DAY), 'Libre', 5) ,
('Paracetamol 500 mg - Lot RUP-01', 1, 1, 'Produit de demonstration pour tester le statut rupture de stock (lot RUP-01).', 250, 500, 20, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 181 DAY), 'Libre', 0) ,
('Paracetamol 1000 mg - Lot RUP-02', 1, 1, 'Produit de demonstration pour tester le statut rupture de stock (lot RUP-02).', 400, 750, 15, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 182 DAY), 'Libre', 0) ,
('Amoxicilline 500 mg - Lot RUP-03', 2, 2, 'Produit de demonstration pour tester le statut rupture de stock (lot RUP-03).', 1200, 1800, 10, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 183 DAY), 'Ordonnance', 0) ,
('Amoxicilline 1 g - Lot RUP-04', 2, 2, 'Produit de demonstration pour tester le statut rupture de stock (lot RUP-04).', 1800, 2500, 10, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 184 DAY), 'Ordonnance', 0) ,
('Artemether Lumefantrine - Lot RUP-05', 3, 3, 'Produit de demonstration pour tester le statut rupture de stock (lot RUP-05).', 1500, 2200, 15, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 185 DAY), 'Ordonnance', 0) ,
('Coartem 20/120 mg - Lot RUP-06', 3, 3, 'Produit de demonstration pour tester le statut rupture de stock (lot RUP-06).', 2000, 2800, 10, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 186 DAY), 'Ordonnance', 0) ,
('Ibuprofene 400 mg - Lot RUP-07', 4, 4, 'Produit de demonstration pour tester le statut rupture de stock (lot RUP-07).', 500, 900, 15, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 187 DAY), 'Libre', 0) ,
('Diclofenac 50 mg - Lot RUP-08', 4, 4, 'Produit de demonstration pour tester le statut rupture de stock (lot RUP-08).', 600, 1000, 15, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 188 DAY), 'Ordonnance', 0) ,
('Cetirizine 10 mg - Lot RUP-09', 5, 5, 'Produit de demonstration pour tester le statut rupture de stock (lot RUP-09).', 350, 700, 20, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 189 DAY), 'Libre', 0) ,
('Vitamine C 500 mg - Lot RUP-10', 6, 5, 'Produit de demonstration pour tester le statut rupture de stock (lot RUP-10).', 800, 1200, 20, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 190 DAY), 'Libre', 0) ,
('Vitamine D3 - Lot RUP-11', 6, 6, 'Produit de demonstration pour tester le statut rupture de stock (lot RUP-11).', 1500, 2200, 10, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 191 DAY), 'Libre', 0) ,
('Betadine Solution - Lot RUP-12', 7, 6, 'Produit de demonstration pour tester le statut rupture de stock (lot RUP-12).', 1800, 2800, 10, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 192 DAY), 'Libre', 0) ,
('Clotrimazole Creme - Lot RUP-13', 8, 7, 'Produit de demonstration pour tester le statut rupture de stock (lot RUP-13).', 1000, 1600, 10, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 193 DAY), 'Libre', 0) ,
('Hydrocortisone Creme - Lot RUP-14', 8, 7, 'Produit de demonstration pour tester le statut rupture de stock (lot RUP-14).', 1200, 1900, 8, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 194 DAY), 'Ordonnance', 0) ,
('Omeprazole 20 mg - Lot RUP-15', 9, 8, 'Produit de demonstration pour tester le statut rupture de stock (lot RUP-15).', 700, 1200, 15, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 195 DAY), 'Ordonnance', 0) ,
('Gaviscon - Lot RUP-16', 9, 8, 'Produit de demonstration pour tester le statut rupture de stock (lot RUP-16).', 1800, 2800, 10, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 196 DAY), 'Libre', 0) ,
('Amlodipine 5 mg - Lot RUP-17', 10, 1, 'Produit de demonstration pour tester le statut rupture de stock (lot RUP-17).', 900, 1400, 10, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 197 DAY), 'Ordonnance', 0) ,
('Atenolol 50 mg - Lot RUP-18', 10, 2, 'Produit de demonstration pour tester le statut rupture de stock (lot RUP-18).', 800, 1300, 10, DATE_SUB(CURDATE(), INTERVAL 300 DAY), DATE_ADD(CURDATE(), INTERVAL 198 DAY), 'Ordonnance', 0);

-- Cree les medicaments manquants, puis remet leurs champs a jour si le script est relance.
INSERT INTO MEDICAMENT
(INFOUR, IDCAT, NOM, DESCRIPTION, PRIXACHAT, PRIXVENTE, SEUILMINIMAL,
 DATEEXPIRATION, DATEFABRICATION, TYPEVENTE, IMAGE)
SELECT t.INFOUR, t.IDCAT, t.NOM, t.DESCRIPTION, t.PRIXACHAT, t.PRIXVENTE,
       t.SEUILMINIMAL, t.DATEEXPIRATION, t.DATEFABRICATION, t.TYPEVENTE, NULL
FROM TMP_SCENARIOS t
WHERE NOT EXISTS (SELECT 1 FROM MEDICAMENT m WHERE m.NOM = t.NOM);

UPDATE MEDICAMENT m
JOIN TMP_SCENARIOS t ON t.NOM = m.NOM
SET m.INFOUR = t.INFOUR,
    m.IDCAT = t.IDCAT,
    m.DESCRIPTION = t.DESCRIPTION,
    m.PRIXACHAT = t.PRIXACHAT,
    m.PRIXVENTE = t.PRIXVENTE,
    m.SEUILMINIMAL = t.SEUILMINIMAL,
    m.DATEFABRICATION = t.DATEFABRICATION,
    m.DATEEXPIRATION = t.DATEEXPIRATION,
    m.TYPEVENTE = t.TYPEVENTE;

INSERT INTO STOCK (IDMED, QUANTIEDISPONIBLE)
SELECT m.IDMED, t.QUANTITE
FROM MEDICAMENT m
JOIN TMP_SCENARIOS t ON t.NOM = m.NOM
WHERE NOT EXISTS (SELECT 1 FROM STOCK s WHERE s.IDMED = m.IDMED);

UPDATE STOCK s
JOIN MEDICAMENT m ON m.IDMED = s.IDMED
JOIN TMP_SCENARIOS t ON t.NOM = m.NOM
SET s.QUANTIEDISPONIBLE = t.QUANTITE;

DROP TEMPORARY TABLE TMP_SCENARIOS;

COMMIT;

-- Verification : chaque compteur doit afficher 20.
SELECT 'Expires' AS CAS, COUNT(*) AS TOTAL
FROM MEDICAMENT
WHERE DATEEXPIRATION < CURDATE()
UNION ALL
SELECT 'Expiration proche', COUNT(*)
FROM MEDICAMENT
WHERE DATEEXPIRATION >= CURDATE()
  AND DATEEXPIRATION < DATE_ADD(CURDATE(), INTERVAL 31 DAY)
UNION ALL
SELECT 'Stock faible', COUNT(*)
FROM STOCK s
JOIN MEDICAMENT m ON m.IDMED = s.IDMED
WHERE s.QUANTIEDISPONIBLE > 0
  AND s.QUANTIEDISPONIBLE <= m.SEUILMINIMAL
UNION ALL
SELECT 'Rupture', COUNT(*)
FROM STOCK
WHERE QUANTIEDISPONIBLE = 0;
