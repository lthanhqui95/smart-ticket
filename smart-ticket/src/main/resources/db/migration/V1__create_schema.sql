CREATE TABLE products (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(500),
    PRIMARY KEY (id),
    CONSTRAINT uk_products_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE departments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(500),
    PRIMARY KEY (id),
    CONSTRAINT uk_departments_name UNIQUE (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE tickets (
    id BIGINT NOT NULL AUTO_INCREMENT,
    product_id BIGINT NOT NULL,
    department_id BIGINT,
    title VARCHAR(150) NOT NULL,
    description VARCHAR(3000) NOT NULL,
    priority VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    updated_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_tickets_product FOREIGN KEY (product_id) REFERENCES products (id),
    CONSTRAINT fk_tickets_department FOREIGN KEY (department_id) REFERENCES departments (id),
    INDEX idx_tickets_product (product_id),
    INDEX idx_tickets_department (department_id),
    INDEX idx_tickets_status (status),
    INDEX idx_tickets_priority (priority),
    INDEX idx_tickets_created_at (created_at, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE ai_analyses (
    id BIGINT NOT NULL AUTO_INCREMENT,
    ticket_id BIGINT NOT NULL,
    category VARCHAR(32) NOT NULL,
    summary TEXT NOT NULL,
    suggested_priority VARCHAR(32) NOT NULL,
    suggested_department_id BIGINT NOT NULL,
    suggested_solution TEXT NOT NULL,
    created_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_ai_analyses_ticket FOREIGN KEY (ticket_id) REFERENCES tickets (id),
    CONSTRAINT fk_ai_analyses_department FOREIGN KEY (suggested_department_id) REFERENCES departments (id),
    INDEX idx_ai_analyses_ticket_created_at (ticket_id, created_at, id),
    INDEX idx_ai_analyses_suggested_department (suggested_department_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
