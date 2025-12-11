CREATE TABLE IF NOT EXISTS users (
    id BINARY(16) PRIMARY KEY,
    username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    role VARCHAR(30) NOT NULL,
    enabled TINYINT(1) DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS work_logs (
    id BINARY(16) PRIMARY KEY,
    user_id BINARY(16) NOT NULL,
    work_date DATE NOT NULL,
    summary_status VARCHAR(40) DEFAULT 'OPEN',
    CONSTRAINT fk_work_logs_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT uk_user_date UNIQUE (user_id, work_date)
);

CREATE TABLE IF NOT EXISTS work_entries (
    id BINARY(16) PRIMARY KEY,
    work_log_id BINARY(16) NOT NULL,
    location_label VARCHAR(255),
    latitude DOUBLE,
    longitude DOUBLE,
    project_name VARCHAR(150),
    content TEXT,
    work_hours DECIMAL(5,2),
    progress_note TEXT,
    start_time TIME,
    end_time TIME,
    CONSTRAINT fk_work_entries_log FOREIGN KEY (work_log_id) REFERENCES work_logs(id)
);

CREATE TABLE IF NOT EXISTS tasks (
    id BINARY(16) PRIMARY KEY,
    assignee_id BINARY(16) NOT NULL,
    created_by BINARY(16) NOT NULL,
    title VARCHAR(150) NOT NULL,
    description TEXT,
    due_date DATE,
    priority VARCHAR(30),
    status VARCHAR(30) DEFAULT 'OPEN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_tasks_assignee FOREIGN KEY (assignee_id) REFERENCES users(id),
    CONSTRAINT fk_tasks_creator FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS notifications (
    id BINARY(16) PRIMARY KEY,
    recipient_id BINARY(16) NOT NULL,
    type VARCHAR(30) NOT NULL,
    payload TEXT,
    read_flag TINYINT(1) DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_recipient FOREIGN KEY (recipient_id) REFERENCES users(id)
);
