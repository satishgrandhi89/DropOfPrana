-- Run as a MySQL administrator on MySQL 8+ with Tomcat stopped.
-- Back up first. Safe to rerun. This migration does not delete any donor/request records.
USE blood_donor_management;

DROP PROCEDURE IF EXISTS dropofprana_upgrade;
DELIMITER $$
CREATE PROCEDURE dropofprana_upgrade()
BEGIN
    DECLARE old_safe_updates INT DEFAULT @@SESSION.SQL_SAFE_UPDATES;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        SET SESSION SQL_SAFE_UPDATES=old_safe_updates;
        RESIGNAL;
    END;

    -- Abort before changing contacts if any existing donors share a normalized email or mobile.
    IF EXISTS (
        SELECT 1 FROM donors GROUP BY LOWER(TRIM(email)) HAVING COUNT(*) > 1
    ) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Duplicate donor emails exist. Run check_duplicate_donors.sql and resolve duplicates before upgrading.';
    END IF;
    IF EXISTS (
        SELECT 1 FROM (
            SELECT CASE
            WHEN CHAR_LENGTH(REGEXP_REPLACE(mobile,'[^0-9]',''))=14 AND LEFT(REGEXP_REPLACE(mobile,'[^0-9]',''),4)='0091' THEN RIGHT(REGEXP_REPLACE(mobile,'[^0-9]',''),10)
            WHEN CHAR_LENGTH(REGEXP_REPLACE(mobile,'[^0-9]',''))=12 AND LEFT(REGEXP_REPLACE(mobile,'[^0-9]',''),2)='91' THEN RIGHT(REGEXP_REPLACE(mobile,'[^0-9]',''),10)
            WHEN CHAR_LENGTH(REGEXP_REPLACE(mobile,'[^0-9]',''))=11 AND LEFT(REGEXP_REPLACE(mobile,'[^0-9]',''),1)='0' THEN RIGHT(REGEXP_REPLACE(mobile,'[^0-9]',''),10)
            ELSE REGEXP_REPLACE(mobile,'[^0-9]','')
        END AS normalized_mobile
            FROM donors
        ) AS normalized
        GROUP BY normalized_mobile HAVING COUNT(*) > 1
    ) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT='Duplicate donor mobiles exist. Run check_duplicate_donors.sql and resolve duplicates before upgrading.';
    END IF;

    -- Canonicalize old contacts to the same format used by DonorContact.java.
    SET SESSION SQL_SAFE_UPDATES=0;
    UPDATE donors SET email=LOWER(TRIM(email)), mobile=CASE
            WHEN CHAR_LENGTH(REGEXP_REPLACE(mobile,'[^0-9]',''))=14 AND LEFT(REGEXP_REPLACE(mobile,'[^0-9]',''),4)='0091' THEN RIGHT(REGEXP_REPLACE(mobile,'[^0-9]',''),10)
            WHEN CHAR_LENGTH(REGEXP_REPLACE(mobile,'[^0-9]',''))=12 AND LEFT(REGEXP_REPLACE(mobile,'[^0-9]',''),2)='91' THEN RIGHT(REGEXP_REPLACE(mobile,'[^0-9]',''),10)
            WHEN CHAR_LENGTH(REGEXP_REPLACE(mobile,'[^0-9]',''))=11 AND LEFT(REGEXP_REPLACE(mobile,'[^0-9]',''),1)='0' THEN RIGHT(REGEXP_REPLACE(mobile,'[^0-9]',''),10)
            ELSE REGEXP_REPLACE(mobile,'[^0-9]','')
        END;
    SET SESSION SQL_SAFE_UPDATES=old_safe_updates;

    -- Database-level protection, including simultaneous registrations.
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='donors' AND INDEX_NAME='uq_donor_email'
    ) THEN
        ALTER TABLE donors ADD UNIQUE KEY uq_donor_email (email);
    END IF;
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='donors' AND INDEX_NAME='uq_donor_mobile'
    ) THEN
        ALTER TABLE donors ADD UNIQUE KEY uq_donor_mobile (mobile);
    END IF;

    -- Login-first signup stores an account with registered=FALSE and empty donor fields.
    -- All previously existing donors are complete (DEFAULT TRUE) and retain their IDs,
    -- credentials, contact info, existing activation and references.
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='donors' AND COLUMN_NAME='registered'
    ) THEN
        ALTER TABLE donors
            MODIFY full_name VARCHAR(120) NULL,
            MODIFY dob DATE NULL,
            MODIFY gender VARCHAR(30) NULL,
            MODIFY blood_group ENUM('A+','A-','B+','B-','AB+','AB-','O+','O-') NULL,
            MODIFY address VARCHAR(250) NULL,
            MODIFY city VARCHAR(80) NULL,
            MODIFY district VARCHAR(80) NULL,
            MODIFY state VARCHAR(80) NULL,
            MODIFY pin VARCHAR(10) NULL,
            ADD COLUMN registered BOOLEAN NOT NULL DEFAULT TRUE;
    END IF;

    -- Preserve the previous public request consent upgrade for older databases.
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='blood_requests'
          AND COLUMN_NAME='public_contact_consent'
    ) THEN
        ALTER TABLE blood_requests ADD COLUMN public_contact_consent BOOLEAN NOT NULL DEFAULT FALSE;
    END IF;
END$$
DELIMITER ;
CALL dropofprana_upgrade();
DROP PROCEDURE dropofprana_upgrade;
-- The old verified column, if present, is intentionally left unused; no data is dropped.
SELECT 'DropOfPrana upgrade completed' AS message;
