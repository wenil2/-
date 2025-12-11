-- V4: 添加地点和项目表

-- 创建地点表
CREATE TABLE IF NOT EXISTS locations (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    parent_id INT NULL,
    level VARCHAR(20) NULL,
    latitude DOUBLE NULL,
    longitude DOUBLE NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    display_order INT NOT NULL DEFAULT 0,
    INDEX idx_parent_id (parent_id),
    INDEX idx_level (level),
    INDEX idx_active (active),
    INDEX idx_display_order (display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 插入江门市层级数据
INSERT INTO locations (name, parent_id, level, display_order) VALUES 
('江门市', NULL, 'CITY', 1);

SET @jiangmen_id = LAST_INSERT_ID();

INSERT INTO locations (name, parent_id, level, display_order) VALUES
('蓬江区', @jiangmen_id, 'DISTRICT', 1),
('江海区', @jiangmen_id, 'DISTRICT', 2),
('新会区', @jiangmen_id, 'DISTRICT', 3),
('台山市', @jiangmen_id, 'DISTRICT', 4),
('开平市', @jiangmen_id, 'DISTRICT', 5),
('鹤山市', @jiangmen_id, 'DISTRICT', 6),
('恩平市', @jiangmen_id, 'DISTRICT', 7);

-- 创建项目表
CREATE TABLE IF NOT EXISTS projects (
    id INT AUTO_INCREMENT PRIMARY KEY,
    project_code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(200) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED',
    description TEXT NULL,
    manager_id INT NULL,
    created_by INT NULL,
    client_name VARCHAR(200) NULL,
    priority VARCHAR(20) DEFAULT 'MEDIUM',
    start_date DATE NULL,
    expected_end_date DATE NULL,
    actual_end_date DATE NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    INDEX idx_project_code (project_code),
    INDEX idx_status (status),
    INDEX idx_manager_id (manager_id),
    INDEX idx_created_by (created_by),
    INDEX idx_active (active),
    FOREIGN KEY (manager_id) REFERENCES users(id),
    FOREIGN KEY (created_by) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
