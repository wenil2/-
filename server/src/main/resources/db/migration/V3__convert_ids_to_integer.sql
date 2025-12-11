-- V3: 将所有主键和外键从 UUID (BINARY(16)) 改为 INT AUTO_INCREMENT
-- 警告：此脚本会清空所有表数据！建议在开发环境使用

-- 1. 删除所有外键约束
ALTER TABLE work_entries DROP FOREIGN KEY fk_work_entries_log;
ALTER TABLE work_logs DROP FOREIGN KEY fk_work_logs_user;
ALTER TABLE tasks DROP FOREIGN KEY fk_tasks_assignee;
ALTER TABLE tasks DROP FOREIGN KEY fk_tasks_creator;
ALTER TABLE notifications DROP FOREIGN KEY fk_notifications_recipient;

-- 2. 清空所有表（因为 UUID 无法直接转换为 INT）
TRUNCATE TABLE work_entries;
TRUNCATE TABLE work_logs;
TRUNCATE TABLE tasks;
TRUNCATE TABLE notifications;
TRUNCATE TABLE users;

-- 3. 修改 users 表主键为 INT AUTO_INCREMENT
ALTER TABLE users DROP PRIMARY KEY;
ALTER TABLE users MODIFY COLUMN id INT AUTO_INCREMENT PRIMARY KEY;

-- 4. 修改 work_logs 表
ALTER TABLE work_logs DROP PRIMARY KEY;
ALTER TABLE work_logs MODIFY COLUMN id INT AUTO_INCREMENT PRIMARY KEY;
ALTER TABLE work_logs MODIFY COLUMN user_id INT NOT NULL;

-- 5. 修改 work_entries 表
ALTER TABLE work_entries DROP PRIMARY KEY;
ALTER TABLE work_entries MODIFY COLUMN id INT AUTO_INCREMENT PRIMARY KEY;
ALTER TABLE work_entries MODIFY COLUMN work_log_id INT NOT NULL;

-- 6. 修改 tasks 表
ALTER TABLE tasks DROP PRIMARY KEY;
ALTER TABLE tasks MODIFY COLUMN id INT AUTO_INCREMENT PRIMARY KEY;
ALTER TABLE tasks MODIFY COLUMN assignee_id INT NOT NULL;
ALTER TABLE tasks MODIFY COLUMN created_by INT NOT NULL;

-- 7. 修改 notifications 表
ALTER TABLE notifications DROP PRIMARY KEY;
ALTER TABLE notifications MODIFY COLUMN id INT AUTO_INCREMENT PRIMARY KEY;
ALTER TABLE notifications MODIFY COLUMN recipient_id INT NOT NULL;

-- 8. 重新添加外键约束
ALTER TABLE work_logs ADD CONSTRAINT fk_work_logs_user 
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;

ALTER TABLE work_entries ADD CONSTRAINT fk_work_entries_log 
    FOREIGN KEY (work_log_id) REFERENCES work_logs(id) ON DELETE CASCADE;

ALTER TABLE tasks ADD CONSTRAINT fk_tasks_assignee 
    FOREIGN KEY (assignee_id) REFERENCES users(id) ON DELETE CASCADE;

ALTER TABLE tasks ADD CONSTRAINT fk_tasks_creator 
    FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE CASCADE;

ALTER TABLE notifications ADD CONSTRAINT fk_notifications_recipient 
    FOREIGN KEY (recipient_id) REFERENCES users(id) ON DELETE CASCADE;
