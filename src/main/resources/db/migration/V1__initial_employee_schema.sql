CREATE TABLE IF NOT EXISTS department (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS employee (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    department_id BIGINT NULL,
    email VARCHAR(255) NOT NULL,
    phone VARCHAR(255) NOT NULL,
    salary DECIMAL(19,2) NOT NULL,
    age INT NOT NULL,
    designation VARCHAR(255) NOT NULL,
    gender VARCHAR(255) NOT NULL,
    CONSTRAINT uk_employee_email UNIQUE (email),
    CONSTRAINT uk_employee_phone UNIQUE (phone),
    CONSTRAINT fk_employee_department FOREIGN KEY (department_id) REFERENCES department(id)
) ENGINE=InnoDB;
