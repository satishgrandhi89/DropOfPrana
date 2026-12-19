-- Read-only: run this if the migration reports duplicate donor contacts.
-- Review the donor IDs and correct genuine mistakes before trying the migration again.
USE blood_donor_management;

SELECT GROUP_CONCAT(id ORDER BY id) AS donor_ids, COUNT(*) AS duplicate_count
FROM donors
GROUP BY LOWER(TRIM(email))
HAVING COUNT(*) > 1;

SELECT GROUP_CONCAT(id ORDER BY id) AS donor_ids, COUNT(*) AS duplicate_count
FROM (
    SELECT id, CASE
            WHEN CHAR_LENGTH(REGEXP_REPLACE(mobile,'[^0-9]',''))=14 AND LEFT(REGEXP_REPLACE(mobile,'[^0-9]',''),4)='0091' THEN RIGHT(REGEXP_REPLACE(mobile,'[^0-9]',''),10)
            WHEN CHAR_LENGTH(REGEXP_REPLACE(mobile,'[^0-9]',''))=12 AND LEFT(REGEXP_REPLACE(mobile,'[^0-9]',''),2)='91' THEN RIGHT(REGEXP_REPLACE(mobile,'[^0-9]',''),10)
            WHEN CHAR_LENGTH(REGEXP_REPLACE(mobile,'[^0-9]',''))=11 AND LEFT(REGEXP_REPLACE(mobile,'[^0-9]',''),1)='0' THEN RIGHT(REGEXP_REPLACE(mobile,'[^0-9]',''),10)
            ELSE REGEXP_REPLACE(mobile,'[^0-9]','')
        END AS normalized_mobile
    FROM donors
) AS normalized
GROUP BY normalized_mobile
HAVING COUNT(*) > 1;
