-- The current application may already have added some columns with Hibernate.
-- Metadata checks keep this migration safe for both older and partially upgraded schemas.
SET @schema_name = DATABASE();
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=@schema_name AND table_name='employee' AND column_name='employee_code')=0,
  'ALTER TABLE employee ADD COLUMN employee_code VARCHAR(24) NULL', 'SELECT 1'); PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=@schema_name AND table_name='employee' AND column_name='date_of_birth')=0,
  'ALTER TABLE employee ADD COLUMN date_of_birth DATE NULL', 'SELECT 1'); PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=@schema_name AND table_name='employee' AND column_name='address')=0,
  'ALTER TABLE employee ADD COLUMN address VARCHAR(1000) NULL', 'SELECT 1'); PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=@schema_name AND table_name='employee' AND column_name='emergency_contact')=0,
  'ALTER TABLE employee ADD COLUMN emergency_contact VARCHAR(50) NULL', 'SELECT 1'); PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=@schema_name AND table_name='employee' AND column_name='employment_type')=0,
  'ALTER TABLE employee ADD COLUMN employment_type VARCHAR(32) NULL', 'SELECT 1'); PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=@schema_name AND table_name='employee' AND column_name='employment_status')=0,
  'ALTER TABLE employee ADD COLUMN employment_status VARCHAR(32) NULL', 'SELECT 1'); PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=@schema_name AND table_name='employee' AND column_name='joining_date')=0,
  'ALTER TABLE employee ADD COLUMN joining_date DATE NULL', 'SELECT 1'); PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=@schema_name AND table_name='employee' AND column_name='probation_end_date')=0,
  'ALTER TABLE employee ADD COLUMN probation_end_date DATE NULL', 'SELECT 1'); PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=@schema_name AND table_name='employee' AND column_name='exit_date')=0,
  'ALTER TABLE employee ADD COLUMN exit_date DATE NULL', 'SELECT 1'); PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=@schema_name AND table_name='employee' AND column_name='profile_photo_url')=0,
  'ALTER TABLE employee ADD COLUMN profile_photo_url VARCHAR(255) NULL', 'SELECT 1'); PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=@schema_name AND table_name='employee' AND column_name='profile_photo_public_id')=0,
  'ALTER TABLE employee ADD COLUMN profile_photo_public_id VARCHAR(255) NULL', 'SELECT 1'); PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=@schema_name AND table_name='employee' AND column_name='manager_id')=0,
  'ALTER TABLE employee ADD COLUMN manager_id BIGINT NULL', 'SELECT 1'); PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE employee SET employee_code = CONCAT('EMP-', LPAD(id, 4, '0')) WHERE employee_code IS NULL OR employee_code = '';
UPDATE employee SET joining_date = CURRENT_DATE WHERE joining_date IS NULL;
UPDATE employee SET probation_end_date = DATE_ADD(joining_date, INTERVAL 3 MONTH) WHERE probation_end_date IS NULL;
UPDATE employee SET employment_type = 'FULL_TIME' WHERE employment_type IS NULL;
UPDATE employee SET employment_status = 'ACTIVE' WHERE employment_status IS NULL;
ALTER TABLE employee MODIFY COLUMN employee_code VARCHAR(24) NOT NULL;
ALTER TABLE employee MODIFY COLUMN employment_status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE';
ALTER TABLE employee MODIFY COLUMN salary DECIMAL(19,2) NOT NULL;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema=@schema_name AND table_name='employee' AND index_name='uk_employee_code')=0,
  'CREATE UNIQUE INDEX uk_employee_code ON employee(employee_code)', 'SELECT 1'); PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema=@schema_name AND table_name='employee' AND index_name='idx_employee_status')=0,
  'CREATE INDEX idx_employee_status ON employee(employment_status)', 'SELECT 1'); PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema=@schema_name AND table_name='employee' AND index_name='idx_employee_joining_date')=0,
  'CREATE INDEX idx_employee_joining_date ON employee(joining_date)', 'SELECT 1'); PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema=@schema_name AND table_name='employee' AND index_name='idx_employee_manager')=0,
  'CREATE INDEX idx_employee_manager ON employee(manager_id)', 'SELECT 1'); PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.referential_constraints WHERE constraint_schema=@schema_name AND table_name='employee' AND constraint_name='fk_employee_manager')=0,
  'ALTER TABLE employee ADD CONSTRAINT fk_employee_manager FOREIGN KEY (manager_id) REFERENCES employee(id) ON DELETE SET NULL', 'SELECT 1'); PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS employee_code_sequence (
    sequence_name VARCHAR(32) NOT NULL PRIMARY KEY,
    next_value BIGINT NOT NULL
) ENGINE=InnoDB;
INSERT INTO employee_code_sequence(sequence_name, next_value)
SELECT 'employee', COALESCE(MAX(id), 0) + 1 FROM employee
ON DUPLICATE KEY UPDATE next_value = GREATEST(next_value, VALUES(next_value));

CREATE TABLE IF NOT EXISTS employee_history (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    field_name VARCHAR(80) NOT NULL,
    old_value TEXT NULL,
    new_value TEXT NULL,
    changed_by VARCHAR(120) NOT NULL,
    changed_at DATETIME(6) NOT NULL,
    CONSTRAINT fk_employee_history_employee FOREIGN KEY (employee_id) REFERENCES employee(id) ON DELETE CASCADE,
    INDEX idx_employee_history_employee_time (employee_id, changed_at)
) ENGINE=InnoDB;
