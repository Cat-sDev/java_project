-- ============================================================================
-- Migration : suspension des comptes clients
-- Permet à l'administrateur de suspendre un client sans supprimer son compte.
-- À exécuter sur la base de production après déploiement.
-- ============================================================================
USE smart_pharmacy_management;

SET @colonne_existe := (
    SELECT COUNT(*)
    FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'CLIENT'
      AND COLUMN_NAME = 'SUSPENDU'
);

SET @requete := IF(
    @colonne_existe = 0,
    'ALTER TABLE CLIENT ADD COLUMN SUSPENDU TINYINT(1) NOT NULL DEFAULT 0 AFTER ADRESSE',
    'SELECT 1'
);

PREPARE instruction FROM @requete;
EXECUTE instruction;
DEALLOCATE PREPARE instruction;
