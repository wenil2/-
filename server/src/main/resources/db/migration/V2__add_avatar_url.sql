SET @column_exists := (
		SELECT COUNT(*)
		FROM INFORMATION_SCHEMA.COLUMNS
		WHERE TABLE_SCHEMA = DATABASE()
			AND TABLE_NAME = 'users'
			AND COLUMN_NAME = 'avatar_url'
);

SET @ddl := IF(@column_exists = 0,
		'ALTER TABLE users ADD COLUMN avatar_url VARCHAR(255)',
		'SELECT 1'
);

PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
