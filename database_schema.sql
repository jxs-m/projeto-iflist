-- =============================================================================
-- PROJETO IFLIST - SCRIPT DDL DE BANCO DE DADOS RELACIONAL
-- Autor: Murilo (Instituto Federal Farroupilha - IFFar)
-- Descrição: Modelagem de tabelas, chaves primárias/estrangeiras e índices para
--            gestão de grupos, listas colaborativas, rateio financeiro e chat.
-- =============================================================================

CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    avatar_url VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS `groups` (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    admin_id VARCHAR(36) NOT NULL,
    invite_code VARCHAR(20) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (admin_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS group_members (
    group_id VARCHAR(36) NOT NULL,
    user_id VARCHAR(36) NOT NULL,
    joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (group_id, user_id),
    FOREIGN KEY (group_id) REFERENCES `groups`(id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS shopping_lists (
    id VARCHAR(36) PRIMARY KEY,
    group_id VARCHAR(36) NOT NULL,
    title VARCHAR(150) NOT NULL,
    mode VARCHAR(30) NOT NULL CHECK (mode IN ('COMPRA_CENTRALIZADA', 'MESA_PARTILHADA')),
    event_date BIGINT, -- Timestamp em milissegundos
    is_closed BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (group_id) REFERENCES `groups`(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS list_items (
    id VARCHAR(36) PRIMARY KEY,
    list_id VARCHAR(36) NOT NULL,
    name VARCHAR(150) NOT NULL,
    quantity INT NOT NULL DEFAULT 1,
    price DECIMAL(10, 2) DEFAULT 0.00,
    assigned_user_id VARCHAR(36),
    is_purchased BOOLEAN DEFAULT FALSE,
    notes TEXT,
    last_modified_timestamp BIGINT NOT NULL,
    FOREIGN KEY (list_id) REFERENCES shopping_lists(id) ON DELETE CASCADE,
    FOREIGN KEY (assigned_user_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS chat_messages (
    id VARCHAR(36) PRIMARY KEY,
    list_id VARCHAR(36) NOT NULL,
    sender_id VARCHAR(36) NOT NULL,
    sender_name VARCHAR(100) NOT NULL,
    text TEXT NOT NULL,
    timestamp BIGINT NOT NULL,
    is_system_alert BOOLEAN DEFAULT FALSE,
    FOREIGN KEY (list_id) REFERENCES shopping_lists(id) ON DELETE CASCADE,
    FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS debt_splits (
    id VARCHAR(36) PRIMARY KEY,
    list_id VARCHAR(36) NOT NULL,
    debtor_id VARCHAR(36) NOT NULL,
    debtor_name VARCHAR(100) NOT NULL,
    creditor_id VARCHAR(36) NOT NULL,
    creditor_name VARCHAR(100) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    pix_payload TEXT,
    FOREIGN KEY (list_id) REFERENCES shopping_lists(id) ON DELETE CASCADE,
    FOREIGN KEY (debtor_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (creditor_id) REFERENCES users(id) ON DELETE CASCADE
);

-- ÍNDICES DE PERFORMANCE PARA ACESSO RÁPIDO
CREATE INDEX idx_list_items_list_id ON list_items(list_id);
CREATE INDEX idx_list_items_assigned ON list_items(assigned_user_id);
CREATE INDEX idx_chat_messages_list_id ON chat_messages(list_id);
CREATE INDEX idx_shopping_lists_group ON shopping_lists(group_id);
