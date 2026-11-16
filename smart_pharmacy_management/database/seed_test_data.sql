-- ============================================================================
-- Jeu de données de test - Smart Pharmacy Management
-- 100 clients + 100 ventes (achats) + 100 lots de réservation
-- À exécuter sur une base de TEST, une seule fois.
-- Mot de passe de tous les clients de test : Client@123
-- ============================================================================
-- Cas de test couverts :
--   * clients avec achats uniquement, réservations uniquement, ou aucun historique
--   * ventes aujourd'hui / cette semaine / ce mois / mois précédents / > 1 an
--   * ventes à 1, 2, 3 ou 4 lignes, remises, gros volumes
--   * factures créées non éditées, éditées, et ventes sans facture
--   * réservations : En attente, Confirmée, Refusée, Vendue, Annulée
--   * réservations récentes (< 3 h) et expirées (> 3 h) pour l'annulation auto
--   * lots avec statuts mixtes (Vendue/Refusée, Confirmée/En attente, etc.)
--   * rupture de stock (médicament 22 : 0) et stock très faible (médicament 23 : 2)
--   * ordonnances Validée / En attente / Refusée, y compris cas bloquants
--   * médicaments Libres et sur Ordonnance
-- ============================================================================
USE smart_pharmacy_management;

START TRANSACTION;

-- ----------------------------------------------------------------------------
-- 1. 100 clients de test (UTILISATEUR + CLIENT)
-- ----------------------------------------------------------------------------
INSERT INTO UTILISATEUR (PRENOM, NOM, EMAIL, TELEPHONE, MOTDEPASS) VALUES
  ('Aminata', 'Diallo', 'test.client001@pharmacie.sn', '+221 77 101 11 21', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Moussa', 'Camara', 'test.client002@pharmacie.sn', '+221 77 102 12 22', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Fatou', 'Cissokho', 'test.client003@pharmacie.sn', '+221 77 103 13 23', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Cheikh', 'Sow', 'test.client004@pharmacie.sn', '+221 77 104 14 24', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Awa', 'Sy', 'test.client005@pharmacie.sn', '+221 77 105 15 25', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Ibrahima', 'Diagne', 'test.client006@pharmacie.sn', '+221 77 106 16 26', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Ndeye', 'Ndao', 'test.client007@pharmacie.sn', '+221 77 107 17 27', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Oumar', 'Sarr', 'test.client008@pharmacie.sn', '+221 77 108 18 28', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Khady', 'Kane', 'test.client009@pharmacie.sn', '+221 77 109 19 29', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Mamadou', 'Cissokho', 'test.client010@pharmacie.sn', '+221 77 110 20 30', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Aissatou', 'Sow', 'test.client011@pharmacie.sn', '+221 77 111 21 31', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Modou', 'Sy', 'test.client012@pharmacie.sn', '+221 77 112 22 32', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Sokhna', 'Diagne', 'test.client013@pharmacie.sn', '+221 77 113 23 33', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Pape', 'Ndao', 'test.client014@pharmacie.sn', '+221 77 114 24 34', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Marieme', 'Sarr', 'test.client015@pharmacie.sn', '+221 77 115 25 35', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Abdoulaye', 'Kane', 'test.client016@pharmacie.sn', '+221 77 116 26 36', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Coumba', 'Beye', 'test.client017@pharmacie.sn', '+221 77 117 27 37', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Lamine', 'Fall', 'test.client018@pharmacie.sn', '+221 77 118 28 38', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Rokhaya', 'Cisse', 'test.client019@pharmacie.sn', '+221 77 119 29 39', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Serigne', 'Diagne', 'test.client020@pharmacie.sn', '+221 77 120 30 40', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Adama', 'Ndao', 'test.client021@pharmacie.sn', '+221 77 121 31 41', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Bineta', 'Sarr', 'test.client022@pharmacie.sn', '+221 77 122 32 42', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Saliou', 'Kane', 'test.client023@pharmacie.sn', '+221 77 123 33 43', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Dieynaba', 'Beye', 'test.client024@pharmacie.sn', '+221 77 124 34 44', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Alioune', 'Fall', 'test.client025@pharmacie.sn', '+221 77 125 35 45', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Astou', 'Cisse', 'test.client026@pharmacie.sn', '+221 77 126 36 46', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Malick', 'Samb', 'test.client027@pharmacie.sn', '+221 77 127 37 47', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Binta', 'Kebe', 'test.client028@pharmacie.sn', '+221 77 128 38 48', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Samba', 'Gueye', 'test.client029@pharmacie.sn', '+221 77 129 39 49', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Yacine', 'Kane', 'test.client030@pharmacie.sn', '+221 77 130 40 50', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Babacar', 'Beye', 'test.client031@pharmacie.sn', '+221 77 131 41 51', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Ndieme', 'Fall', 'test.client032@pharmacie.sn', '+221 77 132 42 52', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Assane', 'Cisse', 'test.client033@pharmacie.sn', '+221 77 133 43 53', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Mame', 'Samb', 'test.client034@pharmacie.sn', '+221 77 134 44 54', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Elhadji', 'Kebe', 'test.client035@pharmacie.sn', '+221 77 135 45 55', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Amy', 'Gueye', 'test.client036@pharmacie.sn', '+221 77 136 46 56', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Seydou', 'Mbaye', 'test.client037@pharmacie.sn', '+221 77 137 47 57', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Maimouna', 'Niang', 'test.client038@pharmacie.sn', '+221 77 138 48 58', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Tidiane', 'Ndiaye', 'test.client039@pharmacie.sn', '+221 77 139 49 59', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Seynabou', 'Cisse', 'test.client040@pharmacie.sn', '+221 77 140 50 60', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Ousmane', 'Samb', 'test.client041@pharmacie.sn', '+221 77 141 51 61', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Awa', 'Kebe', 'test.client042@pharmacie.sn', '+221 77 142 52 62', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Pape', 'Gueye', 'test.client043@pharmacie.sn', '+221 77 143 53 63', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Aminata', 'Mbaye', 'test.client044@pharmacie.sn', '+221 77 144 54 64', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Cheikh', 'Niang', 'test.client045@pharmacie.sn', '+221 77 145 55 65', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Ndeye', 'Ndiaye', 'test.client046@pharmacie.sn', '+221 77 146 56 66', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Ibrahima', 'Faye', 'test.client047@pharmacie.sn', '+221 77 147 57 67', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Fatou', 'Barry', 'test.client048@pharmacie.sn', '+221 77 148 58 68', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Moussa', 'Dramé', 'test.client049@pharmacie.sn', '+221 77 149 59 69', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Khady', 'Gueye', 'test.client050@pharmacie.sn', '+221 77 150 60 70', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Aminata', 'Mbaye', 'test.client051@pharmacie.sn', '+221 77 151 61 71', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Moussa', 'Niang', 'test.client052@pharmacie.sn', '+221 77 152 62 72', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Fatou', 'Ndiaye', 'test.client053@pharmacie.sn', '+221 77 153 63 73', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Cheikh', 'Faye', 'test.client054@pharmacie.sn', '+221 77 154 64 74', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Awa', 'Barry', 'test.client055@pharmacie.sn', '+221 77 155 65 75', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Ibrahima', 'Dramé', 'test.client056@pharmacie.sn', '+221 77 156 66 76', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Ndeye', 'Ba', 'test.client057@pharmacie.sn', '+221 77 157 67 77', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Oumar', 'Thiam', 'test.client058@pharmacie.sn', '+221 77 158 68 78', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Khady', 'Seck', 'test.client059@pharmacie.sn', '+221 77 159 69 79', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Mamadou', 'Ndiaye', 'test.client060@pharmacie.sn', '+221 77 160 70 80', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Aissatou', 'Faye', 'test.client061@pharmacie.sn', '+221 77 161 71 81', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Modou', 'Barry', 'test.client062@pharmacie.sn', '+221 77 162 72 82', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Sokhna', 'Dramé', 'test.client063@pharmacie.sn', '+221 77 163 73 83', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Pape', 'Ba', 'test.client064@pharmacie.sn', '+221 77 164 74 84', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Marieme', 'Thiam', 'test.client065@pharmacie.sn', '+221 77 165 75 85', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Abdoulaye', 'Seck', 'test.client066@pharmacie.sn', '+221 77 166 76 86', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Coumba', 'Diop', 'test.client067@pharmacie.sn', '+221 77 167 77 87', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Lamine', 'Diallo', 'test.client068@pharmacie.sn', '+221 77 168 78 88', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Rokhaya', 'Camara', 'test.client069@pharmacie.sn', '+221 77 169 79 89', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Serigne', 'Dramé', 'test.client070@pharmacie.sn', '+221 77 170 80 20', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Adama', 'Ba', 'test.client071@pharmacie.sn', '+221 77 171 81 21', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Bineta', 'Thiam', 'test.client072@pharmacie.sn', '+221 77 172 82 22', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Saliou', 'Seck', 'test.client073@pharmacie.sn', '+221 77 173 83 23', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Dieynaba', 'Diop', 'test.client074@pharmacie.sn', '+221 77 174 84 24', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Alioune', 'Diallo', 'test.client075@pharmacie.sn', '+221 77 175 85 25', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Astou', 'Camara', 'test.client076@pharmacie.sn', '+221 77 176 86 26', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Malick', 'Cissokho', 'test.client077@pharmacie.sn', '+221 77 177 87 27', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Binta', 'Sow', 'test.client078@pharmacie.sn', '+221 77 178 88 28', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Samba', 'Sy', 'test.client079@pharmacie.sn', '+221 77 179 89 29', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Yacine', 'Seck', 'test.client080@pharmacie.sn', '+221 77 180 10 30', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Babacar', 'Diop', 'test.client081@pharmacie.sn', '+221 77 181 11 31', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Ndieme', 'Diallo', 'test.client082@pharmacie.sn', '+221 77 182 12 32', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Assane', 'Camara', 'test.client083@pharmacie.sn', '+221 77 183 13 33', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Mame', 'Cissokho', 'test.client084@pharmacie.sn', '+221 77 184 14 34', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Elhadji', 'Sow', 'test.client085@pharmacie.sn', '+221 77 185 15 35', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Amy', 'Sy', 'test.client086@pharmacie.sn', '+221 77 186 16 36', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Seydou', 'Diagne', 'test.client087@pharmacie.sn', '+221 77 187 17 37', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Maimouna', 'Ndao', 'test.client088@pharmacie.sn', '+221 77 188 18 38', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Tidiane', 'Sarr', 'test.client089@pharmacie.sn', '+221 77 189 19 39', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Seynabou', 'Camara', 'test.client090@pharmacie.sn', '+221 77 190 20 40', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Ousmane', 'Cissokho', 'test.client091@pharmacie.sn', '+221 77 191 21 41', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Awa', 'Sow', 'test.client092@pharmacie.sn', '+221 77 192 22 42', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Pape', 'Sy', 'test.client093@pharmacie.sn', '+221 77 193 23 43', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Aminata', 'Diagne', 'test.client094@pharmacie.sn', '+221 77 194 24 44', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Cheikh', 'Ndao', 'test.client095@pharmacie.sn', '+221 77 195 25 45', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Ndeye', 'Sarr', 'test.client096@pharmacie.sn', '+221 77 196 26 46', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Ibrahima', 'Kane', 'test.client097@pharmacie.sn', '+221 77 197 27 47', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Fatou', 'Beye', 'test.client098@pharmacie.sn', '+221 77 198 28 48', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Moussa', 'Fall', 'test.client099@pharmacie.sn', '+221 77 199 29 49', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w='),
  ('Khady', 'Sy', 'test.client100@pharmacie.sn', '+221 77 200 30 50', 'U21hcnRQaGFybWFjeVRzdA==:9Am5g/sMhwK35MN0dPISbIM8q8yywJIJh4rWzBQ714w=');

INSERT INTO CLIENT (IDUTIL, ADRESSE) VALUES
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client001@pharmacie.sn'), '1 Rue de la Paix, Plateau, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client002@pharmacie.sn'), '12 Avenue Bourguiba, Medina, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client003@pharmacie.sn'), '45 Rue Carnot, Fann, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client004@pharmacie.sn'), '8 Cite Keur Gorgui, Point E, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client005@pharmacie.sn'), '23 Route de Ouakam, Liberte 6, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client006@pharmacie.sn'), '67 Rue 10, Ouakam, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client007@pharmacie.sn'), '5 Cite Fann, Yoff, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client008@pharmacie.sn'), '18 Avenue Cheikh Anta Diop, Grand Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client009@pharmacie.sn'), '30 Rue Blaise Diagne, Bambey'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client010@pharmacie.sn'), '9 Quartier Escale, Thiès'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client011@pharmacie.sn'), '14 Avenue de la Republique, Saint-Louis'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client012@pharmacie.sn'), '22 Rue du Commerce, Kaolack'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client013@pharmacie.sn'), '7 Boulevard de Berlin, Ziguinchor'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client014@pharmacie.sn'), '11 Cite Sacre-Coeur, Touba'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client015@pharmacie.sn'), '3 Rue de Thiong, Mbour'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client016@pharmacie.sn'), '25 Avenue Pompidou, Rufisque'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client017@pharmacie.sn'), '6 Cite Millionnaire, Pikine'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client018@pharmacie.sn'), '40 Rue 22, Guédiawaye'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client019@pharmacie.sn'), '2 Avenue Lamine Gueye, Kolda'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client020@pharmacie.sn'), '16 Quartier Daga, Tambacounda'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client021@pharmacie.sn'), '1 Rue de la Paix, Plateau, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client022@pharmacie.sn'), '12 Avenue Bourguiba, Medina, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client023@pharmacie.sn'), '45 Rue Carnot, Fann, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client024@pharmacie.sn'), '8 Cite Keur Gorgui, Point E, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client025@pharmacie.sn'), '23 Route de Ouakam, Liberte 6, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client026@pharmacie.sn'), '67 Rue 10, Ouakam, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client027@pharmacie.sn'), '5 Cite Fann, Yoff, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client028@pharmacie.sn'), '18 Avenue Cheikh Anta Diop, Grand Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client029@pharmacie.sn'), '30 Rue Blaise Diagne, Bambey'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client030@pharmacie.sn'), '9 Quartier Escale, Thiès'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client031@pharmacie.sn'), '14 Avenue de la Republique, Saint-Louis'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client032@pharmacie.sn'), '22 Rue du Commerce, Kaolack'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client033@pharmacie.sn'), '7 Boulevard de Berlin, Ziguinchor'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client034@pharmacie.sn'), '11 Cite Sacre-Coeur, Touba'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client035@pharmacie.sn'), '3 Rue de Thiong, Mbour'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client036@pharmacie.sn'), '25 Avenue Pompidou, Rufisque'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client037@pharmacie.sn'), '6 Cite Millionnaire, Pikine'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client038@pharmacie.sn'), '40 Rue 22, Guédiawaye'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client039@pharmacie.sn'), '2 Avenue Lamine Gueye, Kolda'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client040@pharmacie.sn'), '16 Quartier Daga, Tambacounda'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client041@pharmacie.sn'), '1 Rue de la Paix, Plateau, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client042@pharmacie.sn'), '12 Avenue Bourguiba, Medina, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client043@pharmacie.sn'), '45 Rue Carnot, Fann, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client044@pharmacie.sn'), '8 Cite Keur Gorgui, Point E, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client045@pharmacie.sn'), '23 Route de Ouakam, Liberte 6, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client046@pharmacie.sn'), '67 Rue 10, Ouakam, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client047@pharmacie.sn'), '5 Cite Fann, Yoff, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client048@pharmacie.sn'), '18 Avenue Cheikh Anta Diop, Grand Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client049@pharmacie.sn'), '30 Rue Blaise Diagne, Bambey'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client050@pharmacie.sn'), '9 Quartier Escale, Thiès'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client051@pharmacie.sn'), '14 Avenue de la Republique, Saint-Louis'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client052@pharmacie.sn'), '22 Rue du Commerce, Kaolack'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client053@pharmacie.sn'), '7 Boulevard de Berlin, Ziguinchor'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client054@pharmacie.sn'), '11 Cite Sacre-Coeur, Touba'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client055@pharmacie.sn'), '3 Rue de Thiong, Mbour'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client056@pharmacie.sn'), '25 Avenue Pompidou, Rufisque'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client057@pharmacie.sn'), '6 Cite Millionnaire, Pikine'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client058@pharmacie.sn'), '40 Rue 22, Guédiawaye'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client059@pharmacie.sn'), '2 Avenue Lamine Gueye, Kolda'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client060@pharmacie.sn'), '16 Quartier Daga, Tambacounda'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client061@pharmacie.sn'), '1 Rue de la Paix, Plateau, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client062@pharmacie.sn'), '12 Avenue Bourguiba, Medina, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client063@pharmacie.sn'), '45 Rue Carnot, Fann, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client064@pharmacie.sn'), '8 Cite Keur Gorgui, Point E, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client065@pharmacie.sn'), '23 Route de Ouakam, Liberte 6, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client066@pharmacie.sn'), '67 Rue 10, Ouakam, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client067@pharmacie.sn'), '5 Cite Fann, Yoff, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client068@pharmacie.sn'), '18 Avenue Cheikh Anta Diop, Grand Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client069@pharmacie.sn'), '30 Rue Blaise Diagne, Bambey'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client070@pharmacie.sn'), '9 Quartier Escale, Thiès'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client071@pharmacie.sn'), '14 Avenue de la Republique, Saint-Louis'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client072@pharmacie.sn'), '22 Rue du Commerce, Kaolack'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client073@pharmacie.sn'), '7 Boulevard de Berlin, Ziguinchor'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client074@pharmacie.sn'), '11 Cite Sacre-Coeur, Touba'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client075@pharmacie.sn'), '3 Rue de Thiong, Mbour'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client076@pharmacie.sn'), '25 Avenue Pompidou, Rufisque'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client077@pharmacie.sn'), '6 Cite Millionnaire, Pikine'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client078@pharmacie.sn'), '40 Rue 22, Guédiawaye'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client079@pharmacie.sn'), '2 Avenue Lamine Gueye, Kolda'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client080@pharmacie.sn'), '16 Quartier Daga, Tambacounda'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client081@pharmacie.sn'), '1 Rue de la Paix, Plateau, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client082@pharmacie.sn'), '12 Avenue Bourguiba, Medina, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client083@pharmacie.sn'), '45 Rue Carnot, Fann, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client084@pharmacie.sn'), '8 Cite Keur Gorgui, Point E, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client085@pharmacie.sn'), '23 Route de Ouakam, Liberte 6, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client086@pharmacie.sn'), '67 Rue 10, Ouakam, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client087@pharmacie.sn'), '5 Cite Fann, Yoff, Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client088@pharmacie.sn'), '18 Avenue Cheikh Anta Diop, Grand Dakar'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client089@pharmacie.sn'), '30 Rue Blaise Diagne, Bambey'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client090@pharmacie.sn'), '9 Quartier Escale, Thiès'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client091@pharmacie.sn'), '14 Avenue de la Republique, Saint-Louis'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client092@pharmacie.sn'), '22 Rue du Commerce, Kaolack'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client093@pharmacie.sn'), '7 Boulevard de Berlin, Ziguinchor'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client094@pharmacie.sn'), '11 Cite Sacre-Coeur, Touba'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client095@pharmacie.sn'), '3 Rue de Thiong, Mbour'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client096@pharmacie.sn'), '25 Avenue Pompidou, Rufisque'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client097@pharmacie.sn'), '6 Cite Millionnaire, Pikine'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client098@pharmacie.sn'), '40 Rue 22, Guédiawaye'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client099@pharmacie.sn'), '2 Avenue Lamine Gueye, Kolda'),
  ((SELECT IDUTIL FROM UTILISATEUR WHERE EMAIL = 'test.client100@pharmacie.sn'), '16 Quartier Daga, Tambacounda');

-- Table temporaire de correspondance numéro de test -> identifiants réels
CREATE TEMPORARY TABLE seed_client_map (
    n INT PRIMARY KEY,
    idutil INT NOT NULL,
    idcl INT NOT NULL
);
INSERT INTO seed_client_map (n, idutil, idcl)
SELECT CAST(SUBSTRING(u.EMAIL, 12, 3) AS UNSIGNED), u.IDUTIL, c.IDCL
FROM UTILISATEUR u
JOIN CLIENT c ON c.IDUTIL = u.IDUTIL
WHERE u.EMAIL LIKE 'test.client%@pharmacie.sn';

-- ----------------------------------------------------------------------------
-- 2. 100 ventes (achats) + lignes + factures + mouvements de stock
-- ----------------------------------------------------------------------------
SET @premier_vente = NULL;
SET @dernier_vente = NULL;

-- Vente 001 : client test 001, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 9 MINUTE);
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 1;
SET @vente = LAST_INSERT_ID();
SET @premier_vente = @vente;
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 8, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 8;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 002 : client test 002, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 13 MINUTE);
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 2;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 15, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 15;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 20, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 20;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 003 : client test 003, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 17 MINUTE);
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 3;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 23, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 23;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 3, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 3;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 8, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 8;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 004 : client test 004, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 21 MINUTE);
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 4;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 5, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 5;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 10, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 10;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 005 : client test 005, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 25 MINUTE);
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 5;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 12, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 12;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 006 : client test 006, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 29 MINUTE);
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 6;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 19, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 19;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 25, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 25;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 5, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 5;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 10, @vente, 2, ROUND(m.PRIXVENTE * 0.90, 2), 2 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 10;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 007 : client test 007, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 33 MINUTE);
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 7;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 23, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 23;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 2, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 2;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;

-- Vente 008 : client test 008, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 37 MINUTE);
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 8;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 9, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 9;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 14, @vente, 2, ROUND(m.PRIXVENTE * 0.90, 2), 2 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 14;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 19, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 19;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 009 : client test 009, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 41 MINUTE);
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 9;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 16, @vente, 2, ROUND(m.PRIXVENTE * 0.90, 2), 2 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 16;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 21, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 21;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 010 : client test 010, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 45 MINUTE);
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 10;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 24, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 24;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 011 : client test 011, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 23 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 11;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 6, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 6;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 012 : client test 012, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 12 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 12;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 13, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 13;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 18, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 18;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 013 : client test 013, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 1 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 13;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 20, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 20;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 1, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 1;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 6, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 6;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 014 : client test 014, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 14 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 14;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 3, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 3;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 8, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 8;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 015 : client test 015, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 1 DAY) - INTERVAL 3 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 15;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 10, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 10;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 016 : client test 016, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 16 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 16;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 17, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 17;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 24, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 24;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 3, @vente, 3, ROUND(m.PRIXVENTE * 0.90, 2), 3 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 3;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 8, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 8;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;

-- Vente 017 : client test 017, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 5 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 17;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 25, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 25;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 5, @vente, 3, ROUND(m.PRIXVENTE * 0.90, 2), 3 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 5;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 018 : client test 018, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 18 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 18;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 7, @vente, 3, ROUND(m.PRIXVENTE * 0.90, 2), 3 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 7;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 12, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 12;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 17, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 17;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 019 : client test 019, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 7 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 19;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 14, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 14;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 19, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 19;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 020 : client test 020, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 2 DAY) - INTERVAL 20 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 20;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 21, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 21;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 021 : client test 021, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 3 DAY) - INTERVAL 3 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 21;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 4, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 4;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 022 : client test 022, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 3 DAY) - INTERVAL 10 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 22;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 11, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 11;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 16, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 16;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 023 : client test 023, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 3 DAY) - INTERVAL 17 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 23;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 18, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 18;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 24, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 24;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 4, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 4;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 024 : client test 024, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 4 DAY) - INTERVAL 0 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 24;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 1, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 1;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 6, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 6;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 025 : client test 025, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 4 DAY) - INTERVAL 7 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 25;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 25, @vente, 20, m.PRIXVENTE, 20 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 25;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;

-- Vente 026 : client test 026, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 4 DAY) - INTERVAL 14 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 26;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 15, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 15;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 20, @vente, 4, ROUND(m.PRIXVENTE * 0.90, 2), 4 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 20;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 1, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 1;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 6, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 6;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 027 : client test 027, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 5 DAY) - INTERVAL 21 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 27;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 24, @vente, 4, ROUND(m.PRIXVENTE * 0.90, 2), 4 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 24;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 3, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 3;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 028 : client test 028, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 5 DAY) - INTERVAL 4 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 28;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 5, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 5;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 10, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 10;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 15, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 15;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 029 : client test 029, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 5 DAY) - INTERVAL 11 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 29;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 12, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 12;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 17, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 17;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 030 : client test 030, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 6 DAY) - INTERVAL 18 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 30;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 19, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 19;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 031 : client test 031, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 7 DAY) - INTERVAL 11 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 31;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 2, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 2;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 032 : client test 032, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 8 DAY) - INTERVAL 16 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 32;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 9, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 9;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 14, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 14;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 033 : client test 033, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 9 DAY) - INTERVAL 21 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 33;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 16, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 16;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 21, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 21;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 2, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 2;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 034 : client test 034, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 10 DAY) - INTERVAL 2 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 34;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 24, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 24;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 4, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 4;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;

-- Vente 035 : client test 035, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 11 DAY) - INTERVAL 7 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 35;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 6, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 6;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 036 : client test 036, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 12 DAY) - INTERVAL 12 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 36;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 13, @vente, 1, ROUND(m.PRIXVENTE * 0.90, 2), 1 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 13;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 18, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 18;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 24, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 24;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 4, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 4;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 037 : client test 037, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 13 DAY) - INTERVAL 17 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 37;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 20, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 20;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 1, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 1;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 038 : client test 038, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 14 DAY) - INTERVAL 22 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 38;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 24, @vente, 10, m.PRIXVENTE, 10 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 24;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 3, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 3;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 8, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 8;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 039 : client test 039, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 15 DAY) - INTERVAL 3 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 39;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 10, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 10;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 15, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 15;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 040 : client test 040, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 16 DAY) - INTERVAL 8 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 40;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 17, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 17;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 041 : client test 041, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 17 DAY) - INTERVAL 13 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 41;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 25, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 25;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 042 : client test 042, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 18 DAY) - INTERVAL 18 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 42;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 7, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 7;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 12, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 12;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 043 : client test 043, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 19 DAY) - INTERVAL 23 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 43;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 14, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 14;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 19, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 19;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 25, @vente, 2, ROUND(m.PRIXVENTE * 0.90, 2), 2 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 25;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;

-- Vente 044 : client test 044, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 20 DAY) - INTERVAL 4 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 44;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 21, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 21;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 2, @vente, 2, ROUND(m.PRIXVENTE * 0.90, 2), 2 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 2;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 045 : client test 045, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 21 DAY) - INTERVAL 9 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 45;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 4, @vente, 2, ROUND(m.PRIXVENTE * 0.90, 2), 2 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 4;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 046 : client test 046, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 22 DAY) - INTERVAL 14 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 46;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 11, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 11;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 16, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 16;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 21, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 21;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 2, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 2;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 047 : client test 047, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 23 DAY) - INTERVAL 19 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 47;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 18, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 18;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 24, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 24;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 048 : client test 048, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 24 DAY) - INTERVAL 0 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 48;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 1, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 1;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 6, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 6;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 11, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 11;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 049 : client test 049, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 25 DAY) - INTERVAL 5 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 49;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 8, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 8;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 13, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 13;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 050 : client test 050, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 26 DAY) - INTERVAL 10 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 50;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 1, @vente, 12, ROUND(m.PRIXVENTE * 0.90, 2), 12 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 1;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 051 : client test 051, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 30 DAY) - INTERVAL 9 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 51;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 24, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 24;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 052 : client test 052, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 31 DAY) - INTERVAL 12 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 52;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 5, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 5;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 10, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 10;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;

-- Vente 053 : client test 053, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 32 DAY) - INTERVAL 15 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 53;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 12, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 12;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 17, @vente, 3, ROUND(m.PRIXVENTE * 0.90, 2), 3 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 17;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 24, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 24;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 054 : client test 054, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 33 DAY) - INTERVAL 18 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 54;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 19, @vente, 3, ROUND(m.PRIXVENTE * 0.90, 2), 3 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 19;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 25, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 25;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 055 : client test 055, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 34 DAY) - INTERVAL 21 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 55;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 2, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 2;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 056 : client test 056, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 35 DAY) - INTERVAL 0 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 56;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 9, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 9;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 14, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 14;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 19, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 19;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 25, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 25;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 057 : client test 057, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 36 DAY) - INTERVAL 3 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 57;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 16, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 16;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 21, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 21;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 058 : client test 058, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 37 DAY) - INTERVAL 6 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 58;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 24, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 24;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 4, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 4;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 9, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 9;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 059 : client test 059, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 38 DAY) - INTERVAL 9 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 59;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 7, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 7;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 11, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 11;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 060 : client test 060, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 39 DAY) - INTERVAL 12 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 60;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 13, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 13;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 061 : client test 061, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 40 DAY) - INTERVAL 15 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 61;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 20, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 20;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;

-- Vente 062 : client test 062, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 41 DAY) - INTERVAL 18 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 62;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 3, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 3;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 8, @vente, 4, ROUND(m.PRIXVENTE * 0.90, 2), 4 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 8;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 063 : client test 063, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 42 DAY) - INTERVAL 21 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 63;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 10, @vente, 4, ROUND(m.PRIXVENTE * 0.90, 2), 4 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 10;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 15, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 15;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 20, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 20;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 064 : client test 064, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 43 DAY) - INTERVAL 0 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 64;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 17, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 17;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 24, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 24;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 065 : client test 065, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 44 DAY) - INTERVAL 3 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 65;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 25, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 25;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 066 : client test 066, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 45 DAY) - INTERVAL 6 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 66;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 7, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 7;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 12, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 12;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 17, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 17;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 24, @vente, 6, m.PRIXVENTE, 6 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 24;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 067 : client test 067, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 46 DAY) - INTERVAL 9 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 67;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 14, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 14;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 19, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 19;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 068 : client test 068, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 47 DAY) - INTERVAL 12 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 68;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 21, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 21;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 2, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 2;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 7, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 7;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 069 : client test 069, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 48 DAY) - INTERVAL 15 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 69;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 5, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 5;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 9, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 9;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 070 : client test 070, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 49 DAY) - INTERVAL 18 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 70;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 11, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 11;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;

-- Vente 071 : client test 071, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 90 DAY) - INTERVAL 21 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 71;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 18, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 18;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 072 : client test 072, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 95 DAY) - INTERVAL 0 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 72;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 1, @vente, 1, ROUND(m.PRIXVENTE * 0.90, 2), 1 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 1;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 7, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 7;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 073 : client test 073, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 100 DAY) - INTERVAL 3 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 73;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 8, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 8;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 13, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 13;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 19, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 19;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 074 : client test 074, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 105 DAY) - INTERVAL 6 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 74;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 15, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 15;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 20, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 20;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 075 : client test 075, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 110 DAY) - INTERVAL 9 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 75;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 24, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 24;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 076 : client test 076, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 115 DAY) - INTERVAL 12 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 76;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 5, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 5;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 10, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 10;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 15, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 15;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 20, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 20;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 077 : client test 077, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 120 DAY) - INTERVAL 15 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 77;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 12, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 12;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 17, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 17;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 078 : client test 078, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 125 DAY) - INTERVAL 18 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 78;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 19, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 19;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 25, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 25;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 5, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 5;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 079 : client test 079, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 130 DAY) - INTERVAL 21 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 79;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 2, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 2;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 7, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 7;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;

-- Vente 080 : client test 080, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 135 DAY) - INTERVAL 0 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 80;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 9, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 9;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 081 : client test 001, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 140 DAY) - INTERVAL 3 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 1;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 16, @vente, 2, ROUND(m.PRIXVENTE * 0.90, 2), 2 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 16;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 082 : client test 001, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 145 DAY) - INTERVAL 6 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 1;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 24, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 24;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 5, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 5;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 083 : client test 001, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 150 DAY) - INTERVAL 9 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 1;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 7, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 7;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 11, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 11;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 16, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 16;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 084 : client test 001, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 155 DAY) - INTERVAL 12 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 1;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 13, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 13;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 19, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 19;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 085 : client test 001, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 160 DAY) - INTERVAL 15 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 1;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 21, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 21;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 086 : client test 002, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 165 DAY) - INTERVAL 18 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 2;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 3, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 3;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 8, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 8;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 13, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 13;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 19, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 19;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 087 : client test 002, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 170 DAY) - INTERVAL 21 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 2;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 10, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 10;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 15, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 15;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 088 : client test 002, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 175 DAY) - INTERVAL 0 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 2;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 17, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 17;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 24, @vente, 6, m.PRIXVENTE, 6 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 24;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 3, @vente, 3, ROUND(m.PRIXVENTE * 0.90, 2), 3 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 3;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;

-- Vente 089 : client test 002, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 180 DAY) - INTERVAL 3 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 2;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 25, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 25;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 5, @vente, 3, ROUND(m.PRIXVENTE * 0.90, 2), 3 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 5;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 090 : client test 003, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 185 DAY) - INTERVAL 6 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 3;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 7, @vente, 3, ROUND(m.PRIXVENTE * 0.90, 2), 3 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 7;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 091 : client test 003, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 366 DAY) - INTERVAL 9 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 3;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 15, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 15;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;

-- Vente 092 : client test 003, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 406 DAY) - INTERVAL 12 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 3;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 21, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 21;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 2, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 2;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 093 : client test 004, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 446 DAY) - INTERVAL 15 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 4;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 5, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 5;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 9, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 9;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 15, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 15;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 094 : client test 004, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 486 DAY) - INTERVAL 18 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 4;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 11, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 11;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 16, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 16;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;

-- Vente 095 : client test 005, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 526 DAY) - INTERVAL 21 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 5;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 21, @vente, 4, m.PRIXVENTE, 4 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 21;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 0, NULL
FROM VENTE WHERE IDVENT = @vente;

-- Vente 096 : client test 006, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 566 DAY) - INTERVAL 0 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 6;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 1, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 1;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 7, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 7;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 11, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 11;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 17, @vente, 4, ROUND(m.PRIXVENTE * 0.90, 2), 4 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 17;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 097 : client test 007, pharmacien 2
SET @date = DATE_SUB(NOW(), INTERVAL 606 DAY) - INTERVAL 3 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 2, @date, 0 FROM seed_client_map WHERE n = 7;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 9, @vente, 2, m.PRIXVENTE, 2 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 9;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 13, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 13;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;

-- Vente 098 : client test 008, pharmacien 3
SET @date = DATE_SUB(NOW(), INTERVAL 646 DAY) - INTERVAL 6 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 3, @date, 0 FROM seed_client_map WHERE n = 8;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 15, @vente, 3, m.PRIXVENTE, 3 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 15;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 21, @vente, 4, ROUND(m.PRIXVENTE * 0.90, 2), 4 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 21;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 1, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 1;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;
INSERT INTO FACTURE (IDVENT, DATEFACTURE, MONNTANTTOTAL, EDITEE, DATEEDITION)
SELECT @vente, DATE_ADD(@date, INTERVAL 10 MINUTE), MONTANTTOTAL, 1,
       DATE_ADD(@date, INTERVAL 1 DAY)
FROM VENTE WHERE IDVENT = @vente;

-- Vente 099 : client test 009, pharmacien 32
SET @date = DATE_SUB(NOW(), INTERVAL 686 DAY) - INTERVAL 9 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 32, @date, 0 FROM seed_client_map WHERE n = 9;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 24, @vente, 6, ROUND(m.PRIXVENTE * 0.90, 2), 6 * ROUND(m.PRIXVENTE * 0.90, 2)
FROM MEDICAMENT m WHERE m.IDMED = 24;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 3, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 3;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;

-- Vente 100 : client test 010, pharmacien 46
SET @date = DATE_SUB(NOW(), INTERVAL 726 DAY) - INTERVAL 12 HOUR;
INSERT INTO VENTE (IDCL, IDUTIL, DATEVENTE, MONTANTTOTAL)
SELECT idcl, 46, @date, 0 FROM seed_client_map WHERE n = 10;
SET @vente = LAST_INSERT_ID();
SET @dernier_vente = @vente;
INSERT INTO DETAILVENTE (IDMED, IDVENT, QUANTITE, PRIXUNITAIRE, MONTANT)
SELECT 5, @vente, 1, m.PRIXVENTE, 1 * m.PRIXVENTE
FROM MEDICAMENT m WHERE m.IDMED = 5;
UPDATE VENTE SET MONTANTTOTAL = (
    SELECT COALESCE(SUM(MONTANT), 0) FROM DETAILVENTE WHERE IDVENT = @vente
) WHERE IDVENT = @vente;

-- Numérotation des factures de test, au même format que FactureDAOImp
UPDATE FACTURE f
JOIN VENTE v ON v.IDVENT = f.IDVENT
SET f.NUMERO = CONCAT('FAC-', YEAR(f.DATEFACTURE), '-', LPAD(f.IDFAC, 6, '0'))
WHERE v.IDVENT BETWEEN @premier_vente AND @dernier_vente;

-- Sorties de stock liées aux ventes de test
INSERT INTO MOUVEMENT (IDSTOC, TYPE, QUANTITE, DATEMOUV)
SELECT s.IDSTOC, 'SORTIE', d.QUANTITE, DATE(v.DATEVENTE)
FROM DETAILVENTE d
JOIN VENTE v ON v.IDVENT = d.IDVENT
JOIN STOCK s ON s.IDMED = d.IDMED
WHERE v.IDVENT BETWEEN @premier_vente AND @dernier_vente;

UPDATE STOCK s
JOIN (
    SELECT d.IDMED, SUM(d.QUANTITE) AS quantite_vendue
    FROM DETAILVENTE d
    JOIN VENTE v ON v.IDVENT = d.IDVENT
    WHERE v.IDVENT BETWEEN @premier_vente AND @dernier_vente
    GROUP BY d.IDMED
) x ON x.IDMED = s.IDMED
SET s.QUANTIEDISPONIBLE = s.QUANTIEDISPONIBLE - x.quantite_vendue;

-- ----------------------------------------------------------------------------
-- 3. 100 lots de réservation (205 lignes) + ordonnances
-- ----------------------------------------------------------------------------

-- Reservation 001 : client test 041, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 41);
SET @date = DATE_SUB(NOW(), INTERVAL 12 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_001.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 3, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 22, @client, @date, 1, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 1, @client, @date, 2, 'En attente', @ord);

-- Reservation 002 : client test 054, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 54);
SET @date = DATE_SUB(NOW(), INTERVAL 19 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_002.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 32, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 23, @client, @date, 5, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 7, @client, @date, 1, 'En attente', @ord);

-- Reservation 003 : client test 067, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 67);
SET @date = DATE_SUB(NOW(), INTERVAL 26 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_003.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'En attente', NULL, NULL);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 5, @client, @date, 2, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 9, @client, @date, 1, 'En attente', @ord);

-- Reservation 004 : client test 080, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 80);
SET @date = DATE_SUB(NOW(), INTERVAL 33 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_004.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Refusée', 2, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 4, @client, @date, 1, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 12, @client, @date, 2, 'En attente', @ord);

-- Reservation 005 : client test 023, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 23);
SET @date = DATE_SUB(NOW(), INTERVAL 40 MINUTE);
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 10, @client, @date, 3, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 24, @client, @date, 5, 'En attente', @ord);

-- Reservation 006 : client test 036, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 36);
SET @date = DATE_SUB(NOW(), INTERVAL 47 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_006.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 32, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 18, @client, @date, 1, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 23, @client, @date, 2, 'En attente', @ord);

-- Reservation 007 : client test 049, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 49);
SET @date = DATE_SUB(NOW(), INTERVAL 54 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_007.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'En attente', NULL, NULL);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 25, @client, @date, 2, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 5, @client, @date, 3, 'En attente', @ord);

-- Reservation 008 : client test 062, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 62);
SET @date = DATE_SUB(NOW(), INTERVAL 61 MINUTE);
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 7, @client, @date, 3, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 12, @client, @date, 1, 'En attente', @ord);

-- Reservation 009 : client test 075, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 75);
SET @date = DATE_SUB(NOW(), INTERVAL 68 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_009.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 3, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 14, @client, @date, 1, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 19, @client, @date, 2, 'En attente', @ord);

-- Reservation 010 : client test 088, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 88);
SET @date = DATE_SUB(NOW(), INTERVAL 75 MINUTE);
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 21, @client, @date, 2, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 1, @client, @date, 3, 'En attente', @ord);

-- Reservation 011 : client test 031, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 31);
SET @date = DATE_SUB(NOW(), INTERVAL 82 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_011.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Refusée', 46, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 3, @client, @date, 3, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 8, @client, @date, 1, 'En attente', @ord);

-- Reservation 012 : client test 044, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 44);
SET @date = DATE_SUB(NOW(), INTERVAL 89 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_012.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 2, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 10, @client, @date, 1, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 15, @client, @date, 2, 'En attente', @ord);

-- Reservation 013 : client test 057, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 57);
SET @date = DATE_SUB(NOW(), INTERVAL 96 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_013.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'En attente', NULL, NULL);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 17, @client, @date, 2, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 22, @client, @date, 3, 'En attente', @ord);

-- Reservation 014 : client test 070, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 70);
SET @date = DATE_SUB(NOW(), INTERVAL 103 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_014.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Refusée', 32, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 24, @client, @date, 3, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 4, @client, @date, 1, 'En attente', @ord);

-- Reservation 015 : client test 083, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 83);
SET @date = DATE_SUB(NOW(), INTERVAL 110 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_015.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 46, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 6, @client, @date, 1, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 11, @client, @date, 2, 'En attente', @ord);

-- Reservation 016 : client test 026, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 26);
SET @date = DATE_SUB(NOW(), INTERVAL 117 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_016.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'En attente', NULL, NULL);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 13, @client, @date, 2, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 18, @client, @date, 3, 'En attente', @ord);

-- Reservation 017 : client test 039, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 39);
SET @date = DATE_SUB(NOW(), INTERVAL 124 MINUTE);
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 20, @client, @date, 3, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 25, @client, @date, 1, 'En attente', @ord);

-- Reservation 018 : client test 052, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 52);
SET @date = DATE_SUB(NOW(), INTERVAL 131 MINUTE);
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 2, @client, @date, 1, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 7, @client, @date, 2, 'En attente', @ord);

-- Reservation 019 : client test 065, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 65);
SET @date = DATE_SUB(NOW(), INTERVAL 138 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_019.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'En attente', NULL, NULL);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 9, @client, @date, 2, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 14, @client, @date, 3, 'En attente', @ord);

-- Reservation 020 : client test 078, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 78);
SET @date = DATE_SUB(NOW(), INTERVAL 145 MINUTE);
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 16, @client, @date, 3, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 21, @client, @date, 1, 'En attente', @ord);

-- Reservation 021 : client test 021, statuts Confirmée, Confirmée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 21);
SET @date = DATE_SUB(NOW(), INTERVAL 152 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_021.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 3, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 23, @client, @date, 1, 'Confirmée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 3, @client, @date, 2, 'Confirmée', @ord);

-- Reservation 022 : client test 034, statuts Confirmée, Confirmée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 34);
SET @date = DATE_SUB(NOW(), INTERVAL 159 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_022.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 32, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 5, @client, @date, 2, 'Confirmée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 10, @client, @date, 3, 'Confirmée', @ord);

-- Reservation 023 : client test 047, statuts Confirmée, Confirmée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 47);
SET @date = DATE_SUB(NOW(), INTERVAL 6 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_023.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 46, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 12, @client, @date, 3, 'Confirmée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 17, @client, @date, 1, 'Confirmée', @ord);

-- Reservation 024 : client test 060, statuts Confirmée, Confirmée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 60);
SET @date = DATE_SUB(NOW(), INTERVAL 13 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_024.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 2, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 19, @client, @date, 1, 'Confirmée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 24, @client, @date, 2, 'Confirmée', @ord);

-- Reservation 025 : client test 073, statuts Confirmée, Confirmée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 73);
SET @date = DATE_SUB(NOW(), INTERVAL 20 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_025.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 3, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 1, @client, @date, 2, 'Confirmée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 6, @client, @date, 3, 'Confirmée', @ord);

-- Reservation 026 : client test 086, statuts Confirmée, Confirmée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 86);
SET @date = DATE_SUB(NOW(), INTERVAL 27 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_026.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 32, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 8, @client, @date, 3, 'Confirmée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 13, @client, @date, 1, 'Confirmée', @ord);

-- Reservation 027 : client test 029, statuts Confirmée, Confirmée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 29);
SET @date = DATE_SUB(NOW(), INTERVAL 34 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_027.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 46, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 15, @client, @date, 1, 'Confirmée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 20, @client, @date, 2, 'Confirmée', @ord);

-- Reservation 028 : client test 042, statuts Confirmée, Confirmée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 42);
SET @date = DATE_SUB(NOW(), INTERVAL 41 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_028.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 2, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 22, @client, @date, 2, 'Confirmée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 2, @client, @date, 3, 'Confirmée', @ord);

-- Reservation 029 : client test 055, statuts Confirmée, Confirmée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 55);
SET @date = DATE_SUB(NOW(), INTERVAL 48 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_029.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 3, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 4, @client, @date, 3, 'Confirmée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 9, @client, @date, 1, 'Confirmée', @ord);

-- Reservation 030 : client test 068, statuts Confirmée, Confirmée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 68);
SET @date = DATE_SUB(NOW(), INTERVAL 55 MINUTE);
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 11, @client, @date, 1, 'Confirmée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 16, @client, @date, 2, 'Confirmée', @ord);

-- Reservation 031 : client test 081, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 81);
SET @date = DATE_SUB(NOW(), INTERVAL 159 HOUR);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_031.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'En attente', NULL, NULL);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 18, @client, @date, 2, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 23, @client, @date, 3, 'En attente', @ord);

-- Reservation 032 : client test 024, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 24);
SET @date = DATE_SUB(NOW(), INTERVAL 4 HOUR);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_032.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Refusée', 2, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 25, @client, @date, 3, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 5, @client, @date, 1, 'En attente', @ord);

-- Reservation 033 : client test 037, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 37);
SET @date = DATE_SUB(NOW(), INTERVAL 9 HOUR);
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 7, @client, @date, 1, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 12, @client, @date, 2, 'En attente', @ord);

-- Reservation 034 : client test 050, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 50);
SET @date = DATE_SUB(NOW(), INTERVAL 14 HOUR);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_034.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'En attente', NULL, NULL);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 14, @client, @date, 2, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 19, @client, @date, 3, 'En attente', @ord);

-- Reservation 035 : client test 063, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 63);
SET @date = DATE_SUB(NOW(), INTERVAL 19 HOUR);
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 21, @client, @date, 3, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 1, @client, @date, 1, 'En attente', @ord);

-- Reservation 036 : client test 076, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 76);
SET @date = DATE_SUB(NOW(), INTERVAL 24 HOUR);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_036.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 2, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 3, @client, @date, 1, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 8, @client, @date, 2, 'En attente', @ord);

-- Reservation 037 : client test 089, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 89);
SET @date = DATE_SUB(NOW(), INTERVAL 29 HOUR);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_037.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'En attente', NULL, NULL);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 10, @client, @date, 2, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 15, @client, @date, 3, 'En attente', @ord);

-- Reservation 038 : client test 032, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 32);
SET @date = DATE_SUB(NOW(), INTERVAL 34 HOUR);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_038.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Refusée', 32, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 17, @client, @date, 3, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 22, @client, @date, 1, 'En attente', @ord);

-- Reservation 039 : client test 045, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 45);
SET @date = DATE_SUB(NOW(), INTERVAL 39 HOUR);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_039.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 46, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 24, @client, @date, 1, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 4, @client, @date, 2, 'En attente', @ord);

-- Reservation 040 : client test 058, statuts En attente, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 58);
SET @date = DATE_SUB(NOW(), INTERVAL 44 HOUR);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_040.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'En attente', NULL, NULL);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 6, @client, @date, 2, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 11, @client, @date, 3, 'En attente', @ord);

-- Reservation 041 : client test 071, statuts Confirmée, Confirmée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 71);
SET @date = DATE_SUB(NOW(), INTERVAL 49 HOUR);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_041.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 3, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 13, @client, @date, 3, 'Confirmée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 18, @client, @date, 1, 'Confirmée', @ord);

-- Reservation 042 : client test 084, statuts Confirmée, Confirmée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 84);
SET @date = DATE_SUB(NOW(), INTERVAL 54 HOUR);
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 20, @client, @date, 1, 'Confirmée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 25, @client, @date, 2, 'Confirmée', @ord);

-- Reservation 043 : client test 027, statuts Confirmée, Confirmée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 27);
SET @date = DATE_SUB(NOW(), INTERVAL 59 HOUR);
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 2, @client, @date, 2, 'Confirmée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 7, @client, @date, 3, 'Confirmée', @ord);

-- Reservation 044 : client test 040, statuts Confirmée, Confirmée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 40);
SET @date = DATE_SUB(NOW(), INTERVAL 64 HOUR);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_044.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 2, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 9, @client, @date, 3, 'Confirmée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 14, @client, @date, 1, 'Confirmée', @ord);

-- Reservation 045 : client test 053, statuts Confirmée, Confirmée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 53);
SET @date = DATE_SUB(NOW(), INTERVAL 69 HOUR);
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 16, @client, @date, 1, 'Confirmée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 21, @client, @date, 2, 'Confirmée', @ord);

-- Reservation 046 : client test 066, statuts Refusée, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 66);
SET @date = DATE_SUB(NOW(), INTERVAL 140 DAY) - INTERVAL 10 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_046.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Refusée', 32, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 23, @client, @date, 2, 'Refusée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 3, @client, @date, 3, 'Refusée', @ord);

-- Reservation 047 : client test 079, statuts Refusée, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 79);
SET @date = DATE_SUB(NOW(), INTERVAL 143 DAY) - INTERVAL 17 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_047.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 46, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 5, @client, @date, 3, 'Refusée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 10, @client, @date, 1, 'Refusée', @ord);

-- Reservation 048 : client test 022, statuts Refusée, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 22);
SET @date = DATE_SUB(NOW(), INTERVAL 146 DAY) - INTERVAL 0 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_048.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Refusée', 2, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 12, @client, @date, 1, 'Refusée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 17, @client, @date, 2, 'Refusée', @ord);

-- Reservation 049 : client test 035, statuts Refusée, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 35);
SET @date = DATE_SUB(NOW(), INTERVAL 149 DAY) - INTERVAL 7 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_049.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 3, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 19, @client, @date, 2, 'Refusée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 24, @client, @date, 3, 'Refusée', @ord);

-- Reservation 050 : client test 048, statuts Refusée, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 48);
SET @date = DATE_SUB(NOW(), INTERVAL 152 DAY) - INTERVAL 14 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_050.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Refusée', 32, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 1, @client, @date, 3, 'Refusée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 6, @client, @date, 1, 'Refusée', @ord);

-- Reservation 051 : client test 061, statuts Refusée, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 61);
SET @date = DATE_SUB(NOW(), INTERVAL 155 DAY) - INTERVAL 21 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_051.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 46, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 8, @client, @date, 1, 'Refusée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 13, @client, @date, 2, 'Refusée', @ord);

-- Reservation 052 : client test 074, statuts Refusée, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 74);
SET @date = DATE_SUB(NOW(), INTERVAL 158 DAY) - INTERVAL 4 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_052.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Refusée', 2, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 15, @client, @date, 2, 'Refusée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 20, @client, @date, 3, 'Refusée', @ord);

-- Reservation 053 : client test 087, statuts Refusée, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 87);
SET @date = DATE_SUB(NOW(), INTERVAL 161 DAY) - INTERVAL 11 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_053.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 3, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 22, @client, @date, 3, 'Refusée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 2, @client, @date, 1, 'Refusée', @ord);

-- Reservation 054 : client test 030, statuts Refusée, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 30);
SET @date = DATE_SUB(NOW(), INTERVAL 164 DAY) - INTERVAL 18 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_054.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Refusée', 32, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 4, @client, @date, 1, 'Refusée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 9, @client, @date, 2, 'Refusée', @ord);

-- Reservation 055 : client test 043, statuts Refusée, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 43);
SET @date = DATE_SUB(NOW(), INTERVAL 167 DAY) - INTERVAL 1 HOUR;
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 11, @client, @date, 2, 'Refusée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 16, @client, @date, 3, 'Refusée', @ord);

-- Reservation 056 : client test 056, statuts Vendue, Vendue
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 56);
SET @date = DATE_SUB(NOW(), INTERVAL 170 DAY) - INTERVAL 8 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_056.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 2, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 18, @client, @date, 3, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 23, @client, @date, 1, 'Vendue', @ord);

-- Reservation 057 : client test 069, statuts Vendue, Vendue
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 69);
SET @date = DATE_SUB(NOW(), INTERVAL 173 DAY) - INTERVAL 15 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_057.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 3, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 25, @client, @date, 1, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 5, @client, @date, 2, 'Vendue', @ord);

-- Reservation 058 : client test 082, statuts Vendue, Vendue
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 82);
SET @date = DATE_SUB(NOW(), INTERVAL 176 DAY) - INTERVAL 22 HOUR;
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 7, @client, @date, 2, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 12, @client, @date, 3, 'Vendue', @ord);

-- Reservation 059 : client test 025, statuts Vendue, Vendue
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 25);
SET @date = DATE_SUB(NOW(), INTERVAL 179 DAY) - INTERVAL 5 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_059.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 46, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 14, @client, @date, 3, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 19, @client, @date, 1, 'Vendue', @ord);

-- Reservation 060 : client test 038, statuts Vendue, Vendue
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 38);
SET @date = DATE_SUB(NOW(), INTERVAL 182 DAY) - INTERVAL 12 HOUR;
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 21, @client, @date, 1, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 1, @client, @date, 2, 'Vendue', @ord);

-- Reservation 061 : client test 051, statuts Vendue, Vendue
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 51);
SET @date = DATE_SUB(NOW(), INTERVAL 185 DAY) - INTERVAL 19 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_061.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 3, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 3, @client, @date, 2, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 8, @client, @date, 3, 'Vendue', @ord);

-- Reservation 062 : client test 064, statuts Vendue, Vendue
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 64);
SET @date = DATE_SUB(NOW(), INTERVAL 188 DAY) - INTERVAL 2 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_062.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 32, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 10, @client, @date, 3, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 15, @client, @date, 1, 'Vendue', @ord);

-- Reservation 063 : client test 077, statuts Vendue, Vendue
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 77);
SET @date = DATE_SUB(NOW(), INTERVAL 191 DAY) - INTERVAL 9 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_063.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 46, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 17, @client, @date, 1, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 22, @client, @date, 2, 'Vendue', @ord);

-- Reservation 064 : client test 090, statuts Vendue, Vendue
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 90);
SET @date = DATE_SUB(NOW(), INTERVAL 194 DAY) - INTERVAL 16 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_064.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 2, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 24, @client, @date, 2, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 4, @client, @date, 3, 'Vendue', @ord);

-- Reservation 065 : client test 033, statuts Vendue, Vendue
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 33);
SET @date = DATE_SUB(NOW(), INTERVAL 197 DAY) - INTERVAL 23 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_065.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 3, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 6, @client, @date, 3, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 11, @client, @date, 1, 'Vendue', @ord);

-- Reservation 066 : client test 046, statuts Annulée, Annulée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 46);
SET @date = DATE_SUB(NOW(), INTERVAL 200 DAY) - INTERVAL 6 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_066.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 32, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 13, @client, @date, 1, 'Annulée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 18, @client, @date, 2, 'Annulée', @ord);

-- Reservation 067 : client test 059, statuts Annulée, Annulée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 59);
SET @date = DATE_SUB(NOW(), INTERVAL 203 DAY) - INTERVAL 13 HOUR;
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 20, @client, @date, 2, 'Annulée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 25, @client, @date, 3, 'Annulée', @ord);

-- Reservation 068 : client test 072, statuts Annulée, Annulée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 72);
SET @date = DATE_SUB(NOW(), INTERVAL 206 DAY) - INTERVAL 20 HOUR;
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 2, @client, @date, 3, 'Annulée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 7, @client, @date, 1, 'Annulée', @ord);

-- Reservation 069 : client test 085, statuts Annulée, Annulée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 85);
SET @date = DATE_SUB(NOW(), INTERVAL 209 DAY) - INTERVAL 3 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_069.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 3, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 9, @client, @date, 1, 'Annulée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 14, @client, @date, 2, 'Annulée', @ord);

-- Reservation 070 : client test 028, statuts Annulée, Annulée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 28);
SET @date = DATE_SUB(NOW(), INTERVAL 212 DAY) - INTERVAL 10 HOUR;
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 16, @client, @date, 2, 'Annulée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 21, @client, @date, 3, 'Annulée', @ord);

-- Reservation 071 : client test 041, statuts Annulée, Annulée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 41);
SET @date = DATE_SUB(NOW(), INTERVAL 215 DAY) - INTERVAL 17 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_071.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Refusée', 46, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 23, @client, @date, 3, 'Annulée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 3, @client, @date, 1, 'Annulée', @ord);

-- Reservation 072 : client test 054, statuts Annulée, Annulée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 54);
SET @date = DATE_SUB(NOW(), INTERVAL 218 DAY) - INTERVAL 0 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_072.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 2, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 5, @client, @date, 1, 'Annulée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 10, @client, @date, 2, 'Annulée', @ord);

-- Reservation 073 : client test 067, statuts Annulée, Annulée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 67);
SET @date = DATE_SUB(NOW(), INTERVAL 221 DAY) - INTERVAL 7 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_073.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'En attente', NULL, NULL);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 12, @client, @date, 2, 'Annulée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 17, @client, @date, 3, 'Annulée', @ord);

-- Reservation 074 : client test 080, statuts Annulée, Annulée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 80);
SET @date = DATE_SUB(NOW(), INTERVAL 224 DAY) - INTERVAL 14 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_074.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Refusée', 32, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 19, @client, @date, 3, 'Annulée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 24, @client, @date, 1, 'Annulée', @ord);

-- Reservation 075 : client test 023, statuts Annulée, Annulée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 23);
SET @date = DATE_SUB(NOW(), INTERVAL 227 DAY) - INTERVAL 21 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_075.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 46, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 1, @client, @date, 1, 'Annulée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 6, @client, @date, 2, 'Annulée', @ord);

-- Reservation 076 : client test 036, statuts Vendue, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 36);
SET @date = DATE_SUB(NOW(), INTERVAL 230 DAY) - INTERVAL 4 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_076.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 2, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 8, @client, @date, 2, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 13, @client, @date, 3, 'Refusée', @ord);

-- Reservation 077 : client test 049, statuts Vendue, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 49);
SET @date = DATE_SUB(NOW(), INTERVAL 233 DAY) - INTERVAL 11 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_077.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 3, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 15, @client, @date, 3, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 20, @client, @date, 1, 'Refusée', @ord);

-- Reservation 078 : client test 062, statuts Vendue, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 62);
SET @date = DATE_SUB(NOW(), INTERVAL 236 DAY) - INTERVAL 18 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_078.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 32, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 22, @client, @date, 1, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 2, @client, @date, 2, 'Refusée', @ord);

-- Reservation 079 : client test 075, statuts Vendue, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 75);
SET @date = DATE_SUB(NOW(), INTERVAL 239 DAY) - INTERVAL 1 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_079.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 46, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 4, @client, @date, 2, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 9, @client, @date, 3, 'Refusée', @ord);

-- Reservation 080 : client test 088, statuts Vendue, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 88);
SET @date = DATE_SUB(NOW(), INTERVAL 242 DAY) - INTERVAL 8 HOUR;
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 11, @client, @date, 3, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 16, @client, @date, 1, 'Refusée', @ord);

-- Reservation 081 : client test 031, statuts Vendue, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 31);
SET @date = DATE_SUB(NOW(), INTERVAL 245 DAY) - INTERVAL 15 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_081.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 3, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 18, @client, @date, 1, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 23, @client, @date, 2, 'Refusée', @ord);

-- Reservation 082 : client test 044, statuts Vendue, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 44);
SET @date = DATE_SUB(NOW(), INTERVAL 248 DAY) - INTERVAL 22 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_082.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 32, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 25, @client, @date, 2, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 5, @client, @date, 3, 'Refusée', @ord);

-- Reservation 083 : client test 057, statuts Vendue, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 57);
SET @date = DATE_SUB(NOW(), INTERVAL 251 DAY) - INTERVAL 5 HOUR;
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 7, @client, @date, 3, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 12, @client, @date, 1, 'Refusée', @ord);

-- Reservation 084 : client test 070, statuts Vendue, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 70);
SET @date = DATE_SUB(NOW(), INTERVAL 254 DAY) - INTERVAL 12 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_084.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 2, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 14, @client, @date, 1, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 19, @client, @date, 2, 'Refusée', @ord);

-- Reservation 085 : client test 083, statuts Vendue, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 83);
SET @date = DATE_SUB(NOW(), INTERVAL 257 DAY) - INTERVAL 19 HOUR;
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 21, @client, @date, 2, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 1, @client, @date, 3, 'Refusée', @ord);

-- Reservation 086 : client test 026, statuts Vendue, Vendue, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 26);
SET @date = DATE_SUB(NOW(), INTERVAL 260 DAY) - INTERVAL 2 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_086.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 32, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 3, @client, @date, 3, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 8, @client, @date, 1, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 13, @client, @date, 2, 'Refusée', @ord);

-- Reservation 087 : client test 039, statuts Vendue, Vendue, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 39);
SET @date = DATE_SUB(NOW(), INTERVAL 263 DAY) - INTERVAL 9 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_087.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 46, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 10, @client, @date, 1, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 15, @client, @date, 2, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 20, @client, @date, 3, 'Refusée', @ord);

-- Reservation 088 : client test 052, statuts Vendue, Vendue, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 52);
SET @date = DATE_SUB(NOW(), INTERVAL 266 DAY) - INTERVAL 16 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_088.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 2, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 17, @client, @date, 2, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 22, @client, @date, 3, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 2, @client, @date, 1, 'Refusée', @ord);

-- Reservation 089 : client test 065, statuts Vendue, Vendue, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 65);
SET @date = DATE_SUB(NOW(), INTERVAL 269 DAY) - INTERVAL 23 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_089.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 3, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 24, @client, @date, 3, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 4, @client, @date, 1, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 9, @client, @date, 2, 'Refusée', @ord);

-- Reservation 090 : client test 078, statuts Vendue, Vendue, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 78);
SET @date = DATE_SUB(NOW(), INTERVAL 272 DAY) - INTERVAL 6 HOUR;
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_090.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 32, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 6, @client, @date, 1, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 11, @client, @date, 2, 'Vendue', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 16, @client, @date, 3, 'Refusée', @ord);

-- Reservation 091 : client test 021, statuts Confirmée, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 21);
SET @date = DATE_SUB(NOW(), INTERVAL 162 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_091.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 46, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 13, @client, @date, 2, 'Confirmée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 18, @client, @date, 3, 'En attente', @ord);

-- Reservation 092 : client test 034, statuts Confirmée, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 34);
SET @date = DATE_SUB(NOW(), INTERVAL 9 MINUTE);
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 20, @client, @date, 3, 'Confirmée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 25, @client, @date, 1, 'En attente', @ord);

-- Reservation 093 : client test 047, statuts Confirmée, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 47);
SET @date = DATE_SUB(NOW(), INTERVAL 16 MINUTE);
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 2, @client, @date, 1, 'Confirmée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 7, @client, @date, 2, 'En attente', @ord);

-- Reservation 094 : client test 060, statuts Confirmée, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 60);
SET @date = DATE_SUB(NOW(), INTERVAL 23 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_094.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 32, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 9, @client, @date, 2, 'Confirmée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 14, @client, @date, 3, 'En attente', @ord);

-- Reservation 095 : client test 073, statuts Confirmée, En attente
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 73);
SET @date = DATE_SUB(NOW(), INTERVAL 30 MINUTE);
SET @ord = NULL;
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 16, @client, @date, 3, 'Confirmée', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 21, @client, @date, 1, 'En attente', @ord);

-- Reservation 096 : client test 086, statuts En attente, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 86);
SET @date = DATE_SUB(NOW(), INTERVAL 37 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_096.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 2, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 23, @client, @date, 1, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 3, @client, @date, 2, 'Refusée', @ord);

-- Reservation 097 : client test 029, statuts En attente, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 29);
SET @date = DATE_SUB(NOW(), INTERVAL 44 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_097.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'En attente', NULL, NULL);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 5, @client, @date, 2, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 10, @client, @date, 3, 'Refusée', @ord);

-- Reservation 098 : client test 042, statuts En attente, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 42);
SET @date = DATE_SUB(NOW(), INTERVAL 51 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_098.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Refusée', 32, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 12, @client, @date, 3, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 17, @client, @date, 1, 'Refusée', @ord);

-- Reservation 099 : client test 055, statuts En attente, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 55);
SET @date = DATE_SUB(NOW(), INTERVAL 58 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_099.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'Validée', 46, @date);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 19, @client, @date, 1, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 24, @client, @date, 2, 'Refusée', @ord);

-- Reservation 100 : client test 068, statuts En attente, Refusée
SET @client = (SELECT idcl FROM seed_client_map WHERE n = 68);
SET @date = DATE_SUB(NOW(), INTERVAL 65 MINUTE);
INSERT INTO ORDONNANCE (IDCL, NOMORIGINAL, TYPEMIME, TAILLE, CONTENU, DATEUPLOAD, STATUT, IDPHARMACIEN, DATECONTROLE)
VALUES (@client, 'ordonnance_test_100.pdf', 'application/pdf', 53, 0x255044462d312e340a25204f72646f6e6e616e63652064652074657374202d20536d61727420506861726d6163790a2525454f460a, @date, 'En attente', NULL, NULL);
SET @ord = LAST_INSERT_ID();
INSERT INTO LOTRESERVATION (IDCL, DATERES) VALUES (@client, @date);
SET @lot = LAST_INSERT_ID();
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 1, @client, @date, 2, 'En attente', @ord);
INSERT INTO RESERVATION (IDLOT, IDMED, IDCL, DATERES, QUANTITE, STATUT, IDORD)
VALUES (@lot, 6, @client, @date, 3, 'Refusée', @ord);

DROP TEMPORARY TABLE seed_client_map;

COMMIT;

-- ============================================================================
-- Vérifications rapides après insertion
-- ============================================================================
SELECT 'Clients de test' AS indicateur, COUNT(*) AS valeur FROM UTILISATEUR WHERE EMAIL LIKE 'test.client%@pharmacie.sn'
UNION ALL SELECT 'Ventes de test', COUNT(*) FROM VENTE v JOIN CLIENT c ON c.IDCL=v.IDCL JOIN UTILISATEUR u ON u.IDUTIL=c.IDUTIL WHERE u.EMAIL LIKE 'test.client%@pharmacie.sn'
UNION ALL SELECT 'Lots de reservation de test', COUNT(*) FROM LOTRESERVATION l JOIN CLIENT c ON c.IDCL=l.IDCL JOIN UTILISATEUR u ON u.IDUTIL=c.IDUTIL WHERE u.EMAIL LIKE 'test.client%@pharmacie.sn'
UNION ALL SELECT 'Lignes de reservation de test', COUNT(*) FROM RESERVATION r JOIN CLIENT c ON c.IDCL=r.IDCL JOIN UTILISATEUR u ON u.IDUTIL=c.IDUTIL WHERE u.EMAIL LIKE 'test.client%@pharmacie.sn'
UNION ALL SELECT 'Factures de test', COUNT(*) FROM FACTURE f JOIN VENTE v ON v.IDVENT=f.IDVENT JOIN CLIENT c ON c.IDCL=v.IDCL JOIN UTILISATEUR u ON u.IDUTIL=c.IDUTIL WHERE u.EMAIL LIKE 'test.client%@pharmacie.sn'
UNION ALL SELECT 'Ordonnances de test', COUNT(*) FROM ORDONNANCE WHERE NOMORIGINAL LIKE 'ordonnance_test_%'
UNION ALL SELECT 'Stocks negatifs', COUNT(*) FROM STOCK WHERE QUANTIEDISPONIBLE < 0;
