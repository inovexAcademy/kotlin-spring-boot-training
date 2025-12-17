-- Drop tables if they exist (for clean restart)
DROP TABLE IF EXISTS tasks;
DROP TABLE IF EXISTS task_groups;

-- Task Groups table
CREATE TABLE task_groups (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description VARCHAR(1000),
    color VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tasks table
CREATE TABLE tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description VARCHAR(2000),
    priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    status VARCHAR(20) NOT NULL DEFAULT 'TODO',
    tags VARCHAR(1000) DEFAULT '',
    group_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    due_date TIMESTAMP,
    FOREIGN KEY (group_id) REFERENCES task_groups(id) ON DELETE SET NULL
);

-- Create indexes for common queries
CREATE INDEX idx_tasks_group_id ON tasks(group_id);
CREATE INDEX idx_tasks_status ON tasks(status);
CREATE INDEX idx_tasks_priority ON tasks(priority);
CREATE INDEX idx_tasks_created_at ON tasks(created_at);

-- Insert sample data
INSERT INTO task_groups (name, description, color) VALUES
    ('Work', 'Work-related tasks', '#3B82F6'),
    ('Personal', 'Personal tasks and errands', '#10B981'),
    ('Shopping', 'Shopping lists', '#F59E0B');

INSERT INTO tasks (title, description, priority, status, tags, group_id) VALUES
    ('Complete project proposal', 'Finish the Q1 project proposal document', 'HIGH', 'IN_PROGRESS', 'work,urgent', 1),
    ('Review code PR', 'Review the pending pull requests', 'MEDIUM', 'TODO', 'work,development', 1),
    ('Buy groceries', 'Weekly grocery shopping', 'LOW', 'TODO', 'personal,shopping', 3),
    ('Gym session', 'Morning workout routine', 'MEDIUM', 'TODO', 'personal,health', 2);

